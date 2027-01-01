"""Authorization regression tests using a local HTTP server and a fake directory."""

import hashlib
import http.client
from http.server import ThreadingHTTPServer
import importlib.util
import json
from pathlib import Path
from threading import Thread
import unittest
from urllib.parse import urlencode

from adlyzis_auth import DirectoryUnavailable, GROUP_REFRESH_SECONDS, Sessions


spec = importlib.util.spec_from_file_location("feed", Path(__file__).with_name("serve-wazuh-alerts.py"))
feed = importlib.util.module_from_spec(spec)
spec.loader.exec_module(feed)


class Directory:
    def __init__(self):
        self.groups = frozenset({"view-ws01"})
        self.unavailable = False
        self.binds = 0
        self.password = "test-password"

    def authenticate(self, username, password):
        self.binds += 1
        if (username, password) == ("analyst@lab.local", self.password):
            return b"stable-id", self.groups
        return None

    def refresh(self, identity):
        if self.unavailable:
            raise DirectoryUnavailable
        if identity != b"stable-id":
            raise AssertionError("Expected the directory object's stable ID")
        return self.groups


class Inventory:
    def refresh(self):
        return {"001": ("WS01", ("view-ws01",)), "002": ("DC01", ("view-dc01",))}


class Indexer:
    def request(self, path, authorization, payload):
        return {"hits": {"hits": []}}

    basic = "unused"


class AuthTest(unittest.TestCase):
    def setUp(self):
        self.now = 0
        self.directory = Directory()
        self.sessions = Sessions(self.directory, lambda: self.now)
        self.start_server(self.sessions, None)

    def start_server(self, sessions, access):
        handler = feed.make_handler(Inventory(), Indexer(), "fixture", access, sessions)
        server = ThreadingHTTPServer(("127.0.0.1", 0), handler)
        thread = Thread(target=server.serve_forever, daemon=True)
        thread.start()
        self.addCleanup(thread.join)
        self.addCleanup(server.server_close)
        self.addCleanup(server.shutdown)
        self.port = server.server_port

    def request(self, method, path, content=None, token=None):
        headers = {"Content-Type": "application/json"} if content is not None else {}
        if token:
            headers["Authorization"] = "Bearer " + token
        connection = http.client.HTTPConnection("127.0.0.1", self.port, timeout=4)
        try:
            connection.request(method, path, json.dumps(content) if content is not None else None, headers)
            response = connection.getresponse()
            return response.status, response.read()
        finally:
            connection.close()

    def sign_in(self, password="test-password"):
        return self.request("POST", feed.SIGN_IN, {"username": "LAB\\Analyst", "password": password})

    def session(self):
        status, body = self.sign_in()
        self.assertEqual(status, 200)
        session = json.loads(body)
        self.assertEqual(session["username"], "analyst@lab.local")
        return session

    def test_scope_and_group_revocation(self):
        token = self.session()["token"]
        status, body = self.request("GET", feed.ROUTE, token=token)
        self.assertEqual(status, 200)
        self.assertIn(b"WS01", body)
        self.assertNotIn(b"DC01", body)
        self.assertEqual(self.request("GET", feed.ROUTE + "?agent=002", token=token)[0], 403)
        self.directory.groups = frozenset()
        self.now += GROUP_REFRESH_SECONDS
        self.assertEqual(self.request("GET", feed.ROUTE, token=token)[0], 401)

    def test_empty_password_and_wrong_password(self):
        self.assertEqual(self.sign_in("")[0], 400)
        self.assertEqual(self.directory.binds, 0)
        self.assertEqual(self.sign_in("incorrect")[0], 401)

    def test_desktop_form_and_session_response(self):
        self.directory.password = "p+a&s=sé"
        fields = urlencode({"username": "LAB\\Analyst", "password": self.directory.password})
        connection = http.client.HTTPConnection("127.0.0.1", self.port, timeout=4)
        try:
            headers = {"Content-Type": "application/x-www-form-urlencoded; charset=utf-8",
                       "Accept": "text/tab-separated-values"}
            connection.request("POST", feed.SIGN_IN, fields, headers)
            response = connection.getresponse()
            self.assertEqual(response.status, 200)
            self.assertEqual(response.getheader("Cache-Control"), "no-store")
            username, token, duration = response.read().decode().strip().split("\t")
            self.assertEqual(username, "analyst@lab.local")
            self.assertEqual(len(token), 43)
            self.assertEqual(int(duration), 8 * 60 * 60)
        finally:
            connection.close()

    def test_outage_sign_out_and_expiration(self):
        token = self.session()["token"]
        self.now += GROUP_REFRESH_SECONDS
        self.directory.unavailable = True
        self.assertEqual(self.request("GET", feed.ROUTE, token=token)[0], 503)
        self.assertEqual(self.request("POST", feed.SIGN_OUT, token=token)[0], 204)
        self.assertEqual(self.request("GET", feed.ROUTE, token=token)[0], 401)
        session = self.session()
        self.now += session["expires_in"]
        self.assertEqual(self.request("GET", feed.ROUTE, token=session["token"])[0], 401)

    def test_legacy_mode_still_accepts_existing_tokens(self):
        token = "existing-test-token"
        digest = hashlib.sha256(token.encode()).hexdigest()
        self.start_server(None, {digest: frozenset({"view-ws01"})})
        self.assertEqual(self.request("GET", feed.ROUTE, token=token)[0], 200)
        self.assertEqual(self.sign_in()[0], 404)
