"""Serve authorized Windows Security alerts from Wazuh to ADlyzis."""

import argparse
import base64
from datetime import datetime, timezone
import hashlib
from http.server import BaseHTTPRequestHandler, ThreadingHTTPServer
import json
import os
from pathlib import Path
import re
import ssl
from threading import Lock
from time import monotonic
from urllib.error import HTTPError
from urllib.parse import parse_qs, urlencode, urlsplit
from urllib.request import HTTPRedirectHandler, HTTPSHandler, Request, build_opener

from adlyzis_auth import ActiveDirectory, DirectoryUnavailable, Sessions

ROUTE = "/api/wazuh/alerts"
SIGN_IN = "/api/auth/sign-in"
SIGN_OUT = "/api/auth/sign-out"
AGENT_ID = re.compile(r"[0-9]{3,12}")
GROUP = re.compile(r"[a-zA-Z0-9_.-]{1,128}")


class NoRedirect(HTTPRedirectHandler):
    def redirect_request(self, req, fp, code, msg, headers, newurl):
        return None


class WazuhApi:
    def __init__(self, prefix):
        self.origin = os.environ[prefix + "_URL"].rstrip("/")
        parsed = urlsplit(self.origin)
        if (parsed.scheme != "https" or not parsed.hostname or parsed.username
                or parsed.path or parsed.query or parsed.fragment):
            raise ValueError(f"{prefix}_URL must be an HTTPS origin")
        context = ssl.create_default_context(cafile=os.environ.get(prefix + "_CA"))
        self.opener = build_opener(NoRedirect(), HTTPSHandler(context=context))
        credentials = os.environ[prefix + "_USER"] + ":" + os.environ[prefix + "_PASSWORD"]
        self.basic = "Basic " + base64.b64encode(credentials.encode()).decode()

    def request(self, path, authorization, payload=None):
        headers = {"Authorization": authorization, "Accept": "application/json"}
        if payload is not None:
            headers["Content-Type"] = "application/json"
        req = Request(self.origin + path, data=payload, headers=headers)
        with self.opener.open(req, timeout=4) as response:
            return json.load(response)


class AgentInventory:
    def __init__(self, manager):
        self.manager = manager
        self.token = None
        self.refresh_at = 0
        self.agents = {}
        self.lock = Lock()

    def refresh(self):
        with self.lock:
            return self.load()

    def load(self):
        if monotonic() < self.refresh_at:
            return self.agents
        agents = {}
        for offset in range(0, 10000, 500):
            params = urlencode({"select": "id,name,group", "sort": "+id", "offset": offset, "limit": 500})
            path = "/agents?" + params
            if self.token is None:
                self.authenticate()
            try:
                result = self.manager.request(path, "Bearer " + self.token)
            except HTTPError as error:
                if error.code != 401:
                    raise
                self.authenticate()
                result = self.manager.request(path, "Bearer " + self.token)
            if result["error"] != 0:
                raise ValueError("Incomplete Wazuh inventory")
            data = result["data"]
            for agent in data["affected_items"]:
                agent_id, name = agent["id"], agent["name"]
                groups = tuple(group for group in (agent.get("group") or []) if GROUP.fullmatch(group))
                if agent_id != "000" and AGENT_ID.fullmatch(agent_id) and groups:
                    agents[agent_id] = (name, groups)
            if offset + 500 >= data["total_affected_items"]:
                self.agents = agents
                self.refresh_at = monotonic() + 30
                return agents
        raise ValueError("Wazuh inventory exceeds 10000 agents")

    def authenticate(self):
        response = self.manager.request("/security/user/authenticate", self.manager.basic, b"")
        self.token = response["data"]["token"]


def alerts(indexer, index, agent_ids):
    if not agent_ids:
        return []
    query = {
        "size": 50,
        "track_total_hits": False,
        "sort": [{"timestamp": "desc"}],
        "_source": ["timestamp", "rule.level", "rule.id", "agent.id"],
        "query": {"bool": {"filter": [
            {"terms": {"agent.id": sorted(agent_ids)}},
            {"term": {"data.win.system.eventID": "4625"}},
        ]}},
    }
    result = indexer.request(f"/{index}/_search?allow_partial_search_results=false",
                             indexer.basic, json.dumps(query).encode())
    if result.get("timed_out") or result.get("_shards", {}).get("failed"):
        raise ValueError("Incomplete Indexer search")
    rows = []
    for hit in result["hits"]["hits"]:
        source = hit["_source"]
        agent_id = source["agent"]["id"]
        stamp = datetime.fromisoformat(source["timestamp"])
        level, rule_id = int(source["rule"]["level"]), int(source["rule"]["id"])
        if agent_id not in agent_ids or stamp.tzinfo is None or not 0 <= level <= 99 or rule_id < 0:
            raise ValueError("Invalid Indexer document")
        rows.append((stamp.astimezone(timezone.utc).isoformat().replace("+00:00", "Z"),
                     str(level), str(rule_id), agent_id))
    return rows


def permitted_agents(inventory, groups):
    return {
        agent_id: (name, allowed)
        for agent_id, (name, assigned) in inventory.items()
        if (allowed := sorted(groups.intersection(assigned)))
    }


def render_snapshot(agents, rows):
    stamp = datetime.now(timezone.utc).isoformat().replace("+00:00", "Z")
    lines = ["adlyzis-wazuh-v2\t" + stamp]
    for agent_id, (name, groups) in sorted(agents.items()):
        name = "".join(char for char in name[:255] if char.isprintable())
        lines.append("\t".join(("agent", agent_id, name, ",".join(groups))))
    lines.extend("\t".join(("alert", *row)) for row in rows)
    return ("\n".join(lines) + "\n").encode()


def load_access(path):
    access = json.loads(Path(path).read_text(encoding="utf-8"))
    keys = {}
    for account, entry in access.items():
        digest = entry["token_sha256"]
        groups = entry["groups"]
        if (not re.fullmatch(r"[a-f0-9]{64}", digest) or digest in keys
                or not isinstance(groups, list) or not groups
                or not all(isinstance(group, str) and GROUP.fullmatch(group) for group in groups)):
            raise ValueError(f"Invalid feed access assignment for {account}")
        keys[digest] = frozenset(groups)
    return keys


def make_handler(inventory, indexer, index, access, sessions):
    class Handler(BaseHTTPRequestHandler):
        def bearer(self):
            scheme, _, token = self.headers.get("Authorization", "").partition(" ")
            return token if scheme.lower() == "bearer" and 0 < len(token) <= 512 else ""

        def respond(self, status, body=b"", content_type="application/json; charset=utf-8"):
            self.send_response(status)
            if body:
                self.send_header("Content-Type", content_type)
            self.send_header("Content-Length", str(len(body)))
            self.send_header("Cache-Control", "no-store")
            self.end_headers()
            if body:
                self.wfile.write(body)

        def do_POST(self):
            if sessions is None or self.path not in (SIGN_IN, SIGN_OUT):
                self.respond(404)
                return
            if self.path == SIGN_OUT:
                sessions.sign_out(self.bearer())
                self.respond(204)
                return
            try:
                size = int(self.headers.get("Content-Length", "0"))
                content_type = self.headers.get_content_type()
                if not 0 < size <= 4096:
                    raise ValueError("Invalid sign-in request")
                body = self.rfile.read(size)
                if content_type == "application/x-www-form-urlencoded":
                    fields = parse_qs(body.decode("ascii"), keep_blank_values=True,
                                      strict_parsing=True, errors="strict", max_num_fields=2)
                    username, password = fields["username"][0], fields["password"][0]
                elif content_type == "application/json":
                    credentials = json.loads(body)
                    if not isinstance(credentials, dict):
                        raise ValueError("Invalid sign-in request")
                    username, password = credentials.get("username"), credentials.get("password")
                else:
                    raise ValueError("Invalid sign-in content type")
                if not isinstance(username, str) or not isinstance(password, str):
                    raise ValueError("Invalid sign-in request")
                if not username.strip() or not password:
                    raise ValueError("Empty credentials")
                password.encode("utf-8")
            except (ValueError, KeyError, RecursionError):
                self.respond(400)
                return
            try:
                session = sessions.sign_in(username, password)
            except DirectoryUnavailable:
                self.respond(503)
                return
            if session is None:
                self.respond(401)
                return
            if self.headers.get("Accept") == "text/tab-separated-values":
                row = f"{session['username']}\t{session['token']}\t{session['expires_in']}\n"
                self.respond(200, row.encode(), "text/tab-separated-values; charset=utf-8")
            else:
                self.respond(200, json.dumps(session).encode())

        def do_GET(self):
            request = urlsplit(self.path)
            if request.path != ROUTE:
                self.send_error(404)
                return
            token = self.bearer()
            try:
                if sessions is not None:
                    groups = sessions.groups_for(token)
                else:
                    groups = access.get(hashlib.sha256(token.encode()).hexdigest()) if token else None
            except DirectoryUnavailable:
                self.respond(503)
                return
            if groups is None:
                self.respond(401)
                return
            try:
                params = parse_qs(request.query, keep_blank_values=True, max_num_fields=1)
                if not params:
                    group = agent = None
                elif "group" in params and GROUP.fullmatch(params["group"][0]):
                    group, agent = params["group"][0], None
                elif "agent" in params and AGENT_ID.fullmatch(params["agent"][0]):
                    agent, group = params["agent"][0], None
                else:
                    raise ValueError("Unsupported filter")
            except ValueError:
                self.send_error(400)
                return
            try:
                agents = permitted_agents(inventory.refresh(), groups)
                if (agent and agent not in agents) or (group and group not in groups):
                    self.send_error(403)
                    return
                selected = {agent_id for agent_id, (_, assigned) in agents.items()
                            if (not agent or agent == agent_id) and (not group or group in assigned)}
                body = render_snapshot(agents, alerts(indexer, index, selected))
            except (OSError, ValueError, KeyError, TypeError) as error:
                self.log_error("Wazuh request failed (%s)", getattr(error, "code", type(error).__name__))
                self.send_error(502, "Wazuh unavailable")
                return
            self.respond(200, body, "text/tab-separated-values; charset=utf-8")

    return Handler


def main():
    parser = argparse.ArgumentParser()
    mode = parser.add_mutually_exclusive_group(required=True)
    mode.add_argument("--access-file")
    mode.add_argument("--ad-auth", action="store_true")
    parser.add_argument("--port", type=int, default=8766)
    options = parser.parse_args()
    indexer = WazuhApi("WAZUH_INDEXER")
    inventory = AgentInventory(WazuhApi("WAZUH_MANAGER"))
    index = os.environ.get("WAZUH_ALERT_INDEX", "wazuh-alerts-4.x-*")
    if not re.fullmatch(r"wazuh-alerts-[a-z0-9.*_-]+", index):
        raise ValueError("Expected one Wazuh alerts index pattern")
    access = load_access(options.access_file) if options.access_file else None
    sessions = Sessions(ActiveDirectory()) if options.ad_auth else None
    handler = make_handler(inventory, indexer, index, access, sessions)

    with ThreadingHTTPServer(("127.0.0.1", options.port), handler) as server:
        server.serve_forever()


if __name__ == "__main__":
    main()
