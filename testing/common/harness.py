"""
Shared test harness for the Eventura QA suite.

Every suite imports this module so that:

  * a check can only be recorded by *actually executing* a callable that
    returns a boolean (or raising -> Blocked). There is no API for marking a
    check passed without running it;
  * all four suites write the same JSON shape, which the Excel workbook
    builder merges;
  * environment problems (server down, device missing) are reported as
    Blocked/Not Executed rather than silently counted as passed.

Result JSON shape (one file per suite):
{
  "suite": "mobile", "prefix": "MOB", "total": 300,
  "started_at": "...", "finished_at": "...", "duration_s": 12.3,
  "environment": {...},
  "checks": [
     {"id":"MOB-001","title":"...","category":"...","status":"Passed",
      "detail":"...","duration_ms":3,"evidence":"..."}
  ]
}
"""
from __future__ import annotations

import json
import os
import subprocess
import sys
import time
import traceback
from dataclasses import dataclass, field, asdict
from datetime import datetime, timezone
from pathlib import Path
from typing import Callable, Any

# --------------------------------------------------------------------------
# Paths
# --------------------------------------------------------------------------
TESTING_DIR = Path(__file__).resolve().parent.parent      # <repo>/testing
REPO_ROOT = TESTING_DIR.parent                            # <repo>
RESULTS_DIR = TESTING_DIR / "results"
RESULTS_DIR.mkdir(parents=True, exist_ok=True)

BACKEND_DIR = REPO_ROOT / "website" / "backend"
FRONTEND_DIR = REPO_ROOT / "website" / "frontend"
ANDROID_DIR = REPO_ROOT / "android"
AI_DIR = REPO_ROOT / "website" / "ai"

# --------------------------------------------------------------------------
# Environment configuration — every value is read from the real machine.
# --------------------------------------------------------------------------
def _env(name: str, default: str) -> str:
    return os.environ.get(name, default)

API_BASE = _env("EVENTURA_API_BASE", "http://localhost/eventura_api/")
WEB_BASE = _env("EVENTURA_WEB_BASE", "http://localhost:5173/")
RAG_BASE = _env("EVENTURA_RAG_BASE", "http://localhost:8000/")

SEED_PASSWORD = _env("EVENTURA_SEED_PASSWORD", "password123")
SEED_USERS = {
    "client": _env("EVENTURA_CLIENT_EMAIL", "client@eventura.test"),
    "organizer": _env("EVENTURA_ORGANIZER_EMAIL", "organizer@eventura.test"),
    "admin": _env("EVENTURA_ADMIN_EMAIL", "admin@eventura.test"),
}

def _find_chrome() -> str:
    """Locate a real Chrome/Chromium binary on whatever OS is hosting the run."""
    import shutil
    if sys.platform.startswith("win"):
        candidates = [
            r"C:\Program Files\Google\Chrome\Application\chrome.exe",
            r"C:\Program Files (x86)\Google\Chrome\Application\chrome.exe",
            os.environ.get("PROGRAMFILES", r"C:\Program Files")
            + r"\Google\Chrome\Application\chrome.exe",
        ]
    else:
        candidates = ["google-chrome", "google-chrome-stable", "chromium",
                      "chromium-browser", "chrome"]
    for c in candidates:
        if os.path.isfile(c):
            return c
        found = shutil.which(c)
        if found:
            return found
    return ""


def _find_adb() -> str:
    """Locate adb: PATH first, then the Android SDK the runner provides."""
    import shutil
    found = shutil.which("adb")
    if found:
        return found
    for var in ("ANDROID_HOME", "ANDROID_SDK_ROOT"):
        sdk = os.environ.get(var)
        if not sdk:
            continue
        for name in ("adb.exe" if sys.platform.startswith("win") else "adb",):
            cand = os.path.join(sdk, "platform-tools", name)
            if os.path.isfile(cand):
                return cand
    return "adb"


CHROME_BINARY = _env("CHROME_BINARY", _find_chrome())
ADB = _env("ADB", _find_adb())

# Windows shells resolve `npx` through npx.cmd; POSIX runs it directly.
NPX_PREFIX = ["cmd", "/c"] if sys.platform.startswith("win") else []


def _find_mysql() -> str:
    """Locate the mysql CLI: XAMPP first (dev box), PATH second (CI)."""
    import shutil
    if sys.platform.startswith("win"):
        cands = [os.environ.get("XAMPP_MYSQL", r"C:\xampp\mysql\bin\mysql.exe"),
                 r"C:\xampp\mysql\bin\mysql.exe"]
    else:
        cands = ["mysql"]
    for c in cands:
        if os.path.isfile(c):
            return c
        found = shutil.which(c)
        if found:
            return found
    return ""


MYSQL = _env("EVENTURA_MYSQL", _find_mysql())
DB_NAME = _env("EVENTURA_DB_NAME", "eventura_db_v2")
MYSQL_USER = _env("EVENTURA_MYSQL_USER", "root")
MYSQL_PASSWORD = _env("EVENTURA_MYSQL_PASSWORD", "")


def mysql_args(sql: str) -> list[str]:
    """Build a non-interactive mysql CLI invocation for `sql`."""
    args = [MYSQL, "-u", MYSQL_USER]
    if MYSQL_PASSWORD:
        args.append(f"-p{MYSQL_PASSWORD}")
    args += [DB_NAME, "-N", "-B", "-e", sql]
    return args

# Live-backend root. Apache serves this path, not the repo copy, so suites that
# hit HTTP exercise the deployed code. Repo copy is what CI deploys from.
LIVE_BACKEND = Path(_env("EVENTURA_LIVE_BACKEND", r"C:\xampp\htdocs\eventura_api"))


# --------------------------------------------------------------------------
# Check model
# --------------------------------------------------------------------------
STATUS_PASSED = "Passed"
STATUS_FAILED = "Failed"
STATUS_BLOCKED = "Blocked"
STATUS_NOT_EXECUTED = "Not Executed"


class CheckBlocked(Exception):
    """Raised by a check body when the preconditions are missing."""


@dataclass
class Check:
    id: str
    title: str
    category: str
    status: str = STATUS_NOT_EXECUTED
    detail: str = ""
    evidence: str = ""
    duration_ms: int = 0


@dataclass
class Suite:
    name: str
    prefix: str
    expected: int
    checks: list[Check] = field(default_factory=list)
    environment: dict = field(default_factory=dict)
    _started: float = 0.0
    _titles: set = field(default_factory=set)

    # -- lifecycle ---------------------------------------------------------
    def start(self) -> None:
        self._started = time.time()
        print(f"\n=== {self.name.upper()} SUITE : expecting {self.expected} checks ===",
              flush=True)

    # -- registration -----------------------------------------------------
    def check(self, check_id: str, title: str, category: str,
              body: Callable[[], Any]) -> Check:
        """Run `body()` and record the outcome.

        Contract for `body`:
          - return True            -> Passed
          - return False           -> Failed  (detail from returned string/tuple)
          - raise CheckBlocked(..) -> Blocked (precondition missing)
          - raise anything else    -> Failed  (unexpected error, traceback kept)
        """
        if check_id in self._titles:
            raise ValueError(f"duplicate check id {check_id}")
        self._titles.add(check_id)

        c = Check(id=check_id, title=title, category=category)
        t0 = time.time()
        try:
            out = body()
            if out is True:
                c.status = STATUS_PASSED
                c.detail = "assertion held"
            elif out is False:
                c.status = STATUS_FAILED
                c.detail = "assertion did not hold"
            elif isinstance(out, str):
                c.status = STATUS_PASSED
                c.detail = out
            elif isinstance(out, tuple) and len(out) == 2:
                ok, detail = out
                c.status = STATUS_PASSED if ok else STATUS_FAILED
                c.detail = str(detail)
            else:
                c.status = STATUS_FAILED
                c.detail = f"check body returned unexpected value: {out!r}"
        except CheckBlocked as e:
            c.status = STATUS_BLOCKED
            c.detail = str(e)
        except Exception as e:                     # noqa: BLE001
            c.status = STATUS_FAILED
            c.detail = f"{type(e).__name__}: {e}"
            c.evidence = traceback.format_exc(limit=3)
        c.duration_ms = int((time.time() - t0) * 1000)
        self.checks.append(c)

        mark = {STATUS_PASSED: "PASS", STATUS_FAILED: "FAIL",
                STATUS_BLOCKED: "BLOCK", STATUS_NOT_EXECUTED: "SKIP"}[c.status]
        print(f"  [{mark}] {check_id}  {title}", flush=True)
        return c

    # -- helpers ----------------------------------------------------------
    def skip(self, check_id: str, title: str, category: str, reason: str) -> Check:
        """Record a check as Not Executed without pretending it ran."""
        if check_id in self._titles:
            raise ValueError(f"duplicate check id {check_id}")
        self._titles.add(check_id)
        c = Check(id=check_id, title=title, category=category,
                  status=STATUS_NOT_EXECUTED, detail=reason)
        self.checks.append(c)
        print(f"  [SKIP] {check_id}  {title} ({reason})", flush=True)
        return c

    # -- finalisation -----------------------------------------------------
    def finalise(self, extra_env: dict | None = None) -> dict:
        elapsed = time.time() - self._started
        if extra_env:
            self.environment.update(extra_env)
        self.environment.setdefault("api_base", API_BASE)
        self.environment.setdefault("web_base", WEB_BASE)
        payload = {
            "suite": self.name,
            "prefix": self.prefix,
            "expected": self.expected,
            "recorded": len(self.checks),
            "started_at": datetime.fromtimestamp(self._started, timezone.utc)
                                .isoformat(timespec="seconds"),
            "finished_at": datetime.now(timezone.utc).isoformat(timespec="seconds"),
            "duration_s": round(elapsed, 2),
            "environment": self.environment,
            "checks": [asdict(c) for c in self.checks],
        }
        out = RESULTS_DIR / f"{self.name}.json"
        out.write_text(json.dumps(payload, indent=2), encoding="utf-8")

        tally = {s: 0 for s in (STATUS_PASSED, STATUS_FAILED,
                                STATUS_BLOCKED, STATUS_NOT_EXECUTED)}
        for c in self.checks:
            tally[c.status] += 1
        print(f"\n--- {self.name}: recorded {len(self.checks)}/{self.expected} "
              f"in {elapsed:.1f}s ---")
        for k, v in tally.items():
            print(f"    {k:14} {v}")
        print(f"    JSON -> {out}")
        if len(self.checks) != self.expected:
            print(f"    *** WARNING: expected {self.expected}, "
                  f"recorded {len(self.checks)} ***")
        return payload


# --------------------------------------------------------------------------
# Small shared utilities used by several suites
# --------------------------------------------------------------------------
def http_status(url: str, method: str = "GET", *, token: str | None = None,
                payload: dict | None = None, headers: dict | None = None,
                query: str = "", timeout: float = 15.0) -> tuple[int, str]:
    """Return (status_code, body_text). Never raises on HTTP errors."""
    import urllib.request
    import urllib.error

    data = json.dumps(payload).encode() if payload is not None else None
    h = {"Content-Type": "application/json"}
    if token:
        h["Authorization"] = "Bearer " + token
    if headers:
        h.update(headers)
    req = urllib.request.Request(url + query, data=data, headers=h, method=method)
    try:
        with urllib.request.urlopen(req, timeout=timeout) as r:
            return r.status, r.read().decode("utf-8", "replace")
    except urllib.error.HTTPError as e:
        return e.code, e.read().decode("utf-8", "replace")
    except Exception as e:                          # noqa: BLE001
        return 0, f"{type(e).__name__}: {e}"


def login(role: str) -> str:
    """Obtain a real bearer token for a seeded account. Raises on failure."""
    import urllib.request
    body = json.dumps({"email": SEED_USERS[role],
                       "password": SEED_PASSWORD}).encode()
    req = urllib.request.Request(API_BASE + "api/auth/login.php", data=body,
                                 headers={"Content-Type": "application/json"},
                                 method="POST")
    with urllib.request.urlopen(req, timeout=15) as r:
        resp = json.load(r)
    if not resp.get("success"):
        raise CheckBlocked(f"login failed for {role}: {resp.get('message')}")
    return resp["data"]["token"]


def tokens() -> dict:
    """Cached tokens for all three seeded roles (logged in once per run)."""
    if not hasattr(tokens, "_cache"):
        tokens._cache = {r: login(r) for r in SEED_USERS}   # type: ignore[attr-defined]
    return tokens._cache                                    # type: ignore[attr-defined]


def run_cmd(args: list[str], timeout: int = 120, cwd: str | None = None) -> tuple[int, str]:
    """Run a subprocess, return (exit_code, combined_output)."""
    if not args or not args[0]:
        return 127, "command not found: (empty command)"
    try:
        p = subprocess.run(args, capture_output=True, text=True,
                           timeout=timeout, errors="replace", cwd=cwd)
        return p.returncode, (p.stdout or "") + (p.stderr or "")
    except FileNotFoundError:
        return 127, f"command not found: {args[0]}"
    except subprocess.TimeoutExpired:
        return 124, f"timed out after {timeout}s: {' '.join(args)}"


def adb(*args: str, timeout: int = 60) -> tuple[int, str]:
    return run_cmd([ADB, *args], timeout=timeout)


def connected_devices() -> list[str]:
    code, out = adb("devices")
    if code != 0:
        return []
    devs = []
    for line in out.splitlines()[1:]:
        parts = line.split()
        if len(parts) >= 2 and parts[1] == "device":
            devs.append(parts[0])
    return devs


def port_open(host: str, port: int) -> bool:
    import socket
    try:
        with socket.create_connection((host, port), timeout=3):
            return True
    except OSError:
        return False


def read_text(path: Path) -> str:
    try:
        return path.read_text(encoding="utf-8", errors="replace")
    except FileNotFoundError:
        return ""


def require(condition: bool, message: str) -> tuple[bool, str]:
    """Standard assertion helper: returns (ok, message) for the check body."""
    return (bool(condition), message)
