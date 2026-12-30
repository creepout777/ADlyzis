"""Active Directory authentication and short-lived feed authorization."""

from contextlib import contextmanager, suppress
from dataclasses import dataclass
import os
from pathlib import Path
import re
import secrets
import ssl
from threading import Lock
from time import monotonic


GROUP_REFRESH_SECONDS = 300
SESSION_SECONDS = 8 * 60 * 60
MAX_SESSIONS = 1000
ACCOUNT = re.compile(r"[a-zA-Z0-9_.-]{1,64}")


class DirectoryUnavailable(Exception):
    pass


def lab_account(username):
    name = username.strip().lower()
    if name.startswith("lab\\"):
        name = name[4:]
    elif name.endswith("@lab.local"):
        name = name[:-10]
    return name + "@lab.local" if ACCOUNT.fullmatch(name) else None


class ActiveDirectory:
    def __init__(self):
        from ldap3 import Connection, NONE, Server, Tls
        from ldap3.core.exceptions import LDAPException, LDAPInvalidCredentialsResult
        from ldap3.utils.conv import escape_bytes, escape_filter_chars

        host = os.environ["ADLYZIS_AD_HOST"]
        if not re.fullmatch(r"[a-zA-Z0-9.-]+", host):
            raise ValueError("ADLYZIS_AD_HOST must be a certificate hostname")
        self.groups = {
            os.environ["ADLYZIS_AD_WS01_GROUP_DN"].casefold(): "view-ws01",
            os.environ["ADLYZIS_AD_DC01_GROUP_DN"].casefold(): "view-dc01",
        }
        self.reader = os.environ["ADLYZIS_AD_READER"]
        credentials = os.environ.get("CREDENTIALS_DIRECTORY")
        if credentials:
            self.password = (Path(credentials) / "ad-reader.password").read_bytes().decode("utf-8")
        else:
            self.password = os.environ["ADLYZIS_AD_READER_PASSWORD"]
        if len(self.groups) != 2 or not all(self.groups) or not self.reader or not self.password:
            raise ValueError("Configure distinct AD group DNs and a nonempty reader credential")
        self.base = os.environ.get("ADLYZIS_AD_BASE_DN", "DC=lab,DC=local")
        self.server = Server(host, port=636, use_ssl=True, get_info=NONE, connect_timeout=4,
                             tls=Tls(validate=ssl.CERT_REQUIRED, ca_certs_file=os.environ["ADLYZIS_AD_CA"]))
        self.connection = Connection
        self.ldap_error = LDAPException
        self.invalid_credentials = LDAPInvalidCredentialsResult
        self.escape = escape_filter_chars
        self.escape_bytes = escape_bytes

    @contextmanager
    def connect(self, username, password):
        connection = self.connection(self.server, user=username, password=password, auto_referrals=False,
                                     read_only=True, raise_exceptions=True, receive_timeout=5)
        try:
            if not connection.bind(read_server_info=False):
                raise DirectoryUnavailable
            yield connection
        finally:
            with suppress(self.ldap_error, OSError):
                connection.unbind()

    def authenticate(self, username, password):
        try:
            with self.connect(username, password):
                pass
        except self.invalid_credentials:
            return None
        except (self.ldap_error, OSError) as error:
            raise DirectoryUnavailable from error
        return self.lookup(f"(userPrincipalName={self.escape(username)})")

    def refresh(self, identity):
        entry = self.lookup(f"(objectGUID={self.escape_bytes(identity)})")
        return entry[1] if entry else frozenset()

    def lookup(self, selector):
        active_user = ("(&(objectClass=user)(objectCategory=person)"
                       "(!(userAccountControl:1.2.840.113556.1.4.803:=2))" + selector + ")")
        try:
            with self.connect(self.reader, self.password) as reader:
                reader.search(self.base, active_user, attributes=["objectGUID", "memberOf"],
                              size_limit=2, time_limit=4)
                entries = reader.entries
                if len(entries) != 1:
                    return None
                entry = entries[0]
                identity = entry["objectGUID"].raw_values[0]
                memberships = entry["memberOf"].values
                return identity, frozenset(self.groups[dn.casefold()] for dn in memberships
                                           if dn.casefold() in self.groups)
        except (self.ldap_error, OSError, IndexError) as error:
            raise DirectoryUnavailable from error


@dataclass
class Session:
    identity: bytes
    groups: frozenset
    refresh_at: float
    expires_at: float


class Sessions:
    def __init__(self, directory, clock=monotonic):
        self.directory = directory
        self.clock = clock
        self.sessions = {}
        self.lock = Lock()

    def sign_in(self, username, password):
        username = lab_account(username)
        if not username or not password or "\x00" in password:
            return None
        entry = self.directory.authenticate(username, password)
        if not entry or not entry[1]:
            return None
        identity, groups = entry
        now = self.clock()
        with self.lock:
            self.sessions = {token: session for token, session in self.sessions.items()
                             if session.expires_at > now}
            if len(self.sessions) >= MAX_SESSIONS:
                raise DirectoryUnavailable
            token = secrets.token_urlsafe(32)
            self.sessions[token] = Session(identity, groups, now + GROUP_REFRESH_SECONDS, now + SESSION_SECONDS)
        return {"username": username, "token": token, "expires_in": SESSION_SECONDS}

    def sign_out(self, token):
        with self.lock:
            self.sessions.pop(token, None)

    def groups_for(self, token):
        with self.lock:
            session = self.sessions.get(token)
            now = self.clock()
            if session is None:
                return None
            if session.expires_at <= now:
                del self.sessions[token]
                return None
            if now < session.refresh_at:
                return session.groups

        groups = self.directory.refresh(session.identity)
        with self.lock:
            now = self.clock()
            if self.sessions.get(token) is not session:
                return None
            if not groups or session.expires_at <= now:
                del self.sessions[token]
                return None
            if now >= session.refresh_at:
                session.groups = groups
                session.refresh_at = now + GROUP_REFRESH_SECONDS
            return session.groups
