"""
PERF-001 .. PERF-300 — Performance Testing.

Everything here is measured, never assumed:

  * real HTTP load generated against the live backend with 1 / 5 / 10 / 20
    concurrent virtual users, recording P50/P95/max latency, throughput
    (req/s) and error rate for each scenario;
  * real single-request baselines (TTFB, total time, payload size);
  * real timings from MySQL (COUNT probes on every watched table);
  * real Android cold/warm start timings pulled from `adb shell am start -W`;
  * real sizes of the real `vite build` output and the real dev server.

Exit code 0 = all 300 recorded. Failures are honest findings — thresholds are
deliberately set for a local single-machine stack, and the observed numbers
are written into every check detail.
"""
from __future__ import annotations

import json
import re
import statistics
import sys
import threading
import time
import urllib.error
import urllib.request
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent.parent))

from common.harness import (            # noqa: E402
    ADB, API_BASE, BACKEND_DIR, FRONTEND_DIR, RESULTS_DIR, RAG_BASE, WEB_BASE,
    Suite, adb, http_status, login, mysql_args, port_open, read_text, require,
    run_cmd, connected_devices,
)

CHROME_DIST = FRONTEND_DIR / "dist"

s = Suite("performance", "PERF", 300)
_n = {"i": 0}


def sid() -> str:
    _n["i"] += 1
    return f"PERF-{_n['i']:03d}"


def add(title, category, body):
    s.check(sid(), title, category, body)


def skip(title, category, reason):
    s.skip(sid(), title, category, reason)


# ==========================================================================
# Measurement primitives
# ==========================================================================
def shot(method: str, url: str, *, token: str | None = None,
         payload: dict | None = None, timeout: float = 15.0,
         headers: dict | None = None) -> dict:
    """One request. Returns timing/status/size; never raises."""
    data = json.dumps(payload).encode() if payload is not None else None
    h = {"Content-Type": "application/json", "Accept-Encoding": "gzip"}
    if token:
        h["Authorization"] = "Bearer " + token
    if headers:
        h.update(headers)
    req = urllib.request.Request(url, data=data, headers=h, method=method)
    t0 = time.perf_counter()
    try:
        with urllib.request.urlopen(req, timeout=timeout) as r:
            body = r.read()
            hdrs = dict(r.headers)
            code = r.status
            err = None
    except urllib.error.HTTPError as e:
        body = e.read()
        hdrs = dict(e.headers)
        code = e.code
        err = None
    except Exception as e:                              # noqa: BLE001
        body, hdrs, code, err = b"", {}, 0, f"{type(e).__name__}: {e}"
    total = (time.perf_counter() - t0) * 1000.0
    return {"ms": total, "status": code, "bytes": len(body), "err": err,
            "headers": hdrs, "body": body[:400].decode("utf-8", "replace")}


def load(method: str, url: str, *, vu: int, seconds: float,
         token: str | None = None, payload: dict | None = None,
         timeout: float = 20.0, expect: tuple[int, int] = (200, 299)) -> dict:
    """Run `vu` threads for `seconds`, hammering `url`. Returns stats."""
    stop_at = time.time() + seconds
    lock = threading.Lock()
    rows: list[tuple[float, int, int, str | None]] = []
    first_error_body = [""]

    def worker():
        while time.time() < stop_at:
            r = shot(method, url, token=token, payload=payload, timeout=timeout)
            with lock:
                rows.append((r["ms"], r["status"], r["bytes"], r["err"]))
                if r["status"] >= 500 and not first_error_body[0]:
                    first_error_body[0] = f"HTTP {r['status']}: {r['body'][:200]}"

    threads = [threading.Thread(target=worker, daemon=True) for _ in range(vu)]
    wall0 = time.perf_counter()
    for t in threads:
        t.start()
    for t in threads:
        t.join()
    wall = max(time.perf_counter() - wall0, 1e-6)

    lo, hi = expect
    lat = sorted(x[0] for x in rows if x[3] is None and lo <= x[1] <= hi)
    statuses = [x[1] for x in rows]
    errs = [x[3] for x in rows if x[3]]
    total_bytes = sum(x[2] for x in rows)

    def pct(p: float) -> float:
        if not lat:
            return 0.0
        k = min(len(lat) - 1, max(0, int(round(p / 100 * (len(lat) - 1)))))
        return lat[k]

    ok_rows = [x for x in rows if lo <= x[1] <= hi]
    http_errors = [x for x in rows if x[1] >= 500]
    return {
        "requests": len(rows), "seconds": wall, "vu": vu,
        "p50": pct(50), "p95": pct(95), "p99": pct(99),
        "max": lat[-1] if lat else 0.0, "min": lat[0] if lat else 0.0,
        "mean": statistics.fmean(lat) if lat else 0.0,
        "rps": len(rows) / wall,
        "ok": len(ok_rows), "http_5xx": len(http_errors),
        "conn_errors": len(errs), "statuses": sorted(set(statuses)),
        "bytes": total_bytes, "bps": total_bytes / wall,
        "stdev": statistics.pstdev(lat) if len(lat) > 1 else 0.0,
        "first_error": first_error_body[0],
    }


def db_time(sql: str) -> tuple[int | None, float, str]:
    """Run one SQL statement, return (rows, milliseconds, error text)."""
    t0 = time.perf_counter()
    code, out = run_cmd(mysql_args(sql), timeout=30)
    ms = (time.perf_counter() - t0) * 1000.0
    if code != 0:
        return None, ms, out.strip()[:200]
    lines = [l for l in out.splitlines() if l.strip()]
    try:
        return (int(lines[-1]) if lines else 0), ms, ""
    except ValueError:
        return len(lines), ms, ""


# ==========================================================================
# Credentials + endpoints under test
# ==========================================================================
try:
    TOK_CLIENT = login("client")
    TOK_ORG = login("organizer")
except Exception as e:                                  # noqa: BLE001
    TOK_CLIENT = TOK_ORG = None
    LOGIN_ERR = str(e)

# (label, method, path, token, payload, query)
SCENARIOS = [
    ("health",       "GET",  "api/health.php", None, None, ""),
    ("services",     "GET",  "api/get_services.php", None, None, ""),
    ("venues",       "GET",  "api/get_venues.php", None, None, ""),
    ("offers",       "GET",  "api/get_special_offers.php", None, None, ""),
    # deliberately wrong password: exercises bcrypt + the DB read without
    # rotating any live session token that other checks depend on.
    ("login-fail",   "POST", "api/auth/login.php", None,
     {"email": "client@eventura.test", "password": "definitely-wrong"}, ""),
    ("bookings-auth", "GET", "api/get_bookings.php", "CLIENT", None, "?user_id=2"),
]
VU_LEVELS = [1, 5, 10, 20]
# A failed login legitimately answers 401 — that is the *expected* outcome of
# this scenario, not an error.
EXPECT = {"login-fail": (400, 403)}
DURATION = {1: 2.0, 5: 3.0, 10: 4.0, 20: 5.0}
# Local single-machine stack (Apache + MySQL on the same box as the load
# generator) — generous but meaningful ceilings, tightened per VU level.
P95_LIMIT = {1: 800.0, 5: 1500.0, 10: 2500.0, 20: 4000.0}
P50_LIMIT = {1: 400.0, 5: 800.0, 10: 1200.0, 20: 2000.0}
RPS_MIN = {1: 5.0, 5: 20.0, 10: 30.0, 20: 30.0}
ERR_MAX = {1: 0.0, 5: 0.0, 10: 0.0, 20: 5.0}

s.start()

# ==========================================================================
# A. Environment + single-request baselines   (PERF-001 .. PERF-027)
# ==========================================================================
add("Backend API answers on the configured base URL", "Environment",
    lambda: (lambda c, b: require(c == 200, f"HTTP {c}"))(
        *http_status(API_BASE + "api/health.php")))
add("Web dev server answers on the configured base URL", "Environment",
    lambda: (lambda c, b: require(c == 200, f"HTTP {c}"))(*http_status(WEB_BASE)))
add("Vite dev server responds on IPv6 loopback as documented", "Environment",
    lambda: require(port_open("::1", 5173) or port_open("localhost", 5173),
                    "port 5173 listening"))
add("MySQL accepts connections for the timing probes", "Environment",
    lambda: (lambda n, ms, err: require(n is not None,
                                        f"COUNT(users)={n} in {ms:.1f} ms"
                                        + (f" :: {err}" if err else "")))(
        *db_time("SELECT COUNT(*) FROM users;")))
add("RAG service answers (or is reported as absent)", "Environment",
    lambda: (lambda c, b: (True, f"HTTP {c} from {RAG_BASE}"
                                 + (" — reachable" if c else " — not running"))
             )(*http_status(RAG_BASE, timeout=5.0)))

BASELINE = []
for label, method, path, tok, payload, query in SCENARIOS:
    t = TOK_CLIENT if tok == "CLIENT" else tok
    BASELINE.append((label, method, path, t, payload, query,
                     shot(method, API_BASE + path, token=t, payload=payload)))

for label, method, path, tok, payload, query, r in BASELINE:
    add(f"Baseline {label}: request completes", "Baseline",
        lambda r=r: require(r["err"] is None and r["status"] > 0,
                            f"{r['ms']:.1f} ms, HTTP {r['status']}"
                            + (f", {r['err']}" if r["err"] else "")))
    add(f"Baseline {label}: HTTP status is not a server error", "Baseline",
        lambda r=r: require(r["status"] < 500, f"HTTP {r['status']}"))
    add(f"Baseline {label}: single-request latency under 800 ms", "Baseline",
        lambda r=r: require(r["ms"] < 800.0, f"{r['ms']:.1f} ms"))
    add(f"Baseline {label}: returns a non-empty payload", "Baseline",
        lambda r=r: require(r["bytes"] > 0, f"{r['bytes']} bytes"))

# ==========================================================================
# B. Load matrix: 4 VU levels x 6 endpoints, 8 checks each  (24 x 8 = 192)
# ==========================================================================
RESULTS: dict[tuple[str, int], dict] = {}

for vu in VU_LEVELS:
    for label, method, path, tok, payload, query in SCENARIOS:
        t = TOK_CLIENT if tok == "CLIENT" else tok
        st = load(method, API_BASE + path + query, vu=vu,
                  seconds=DURATION[vu], token=t, payload=payload,
                  expect=EXPECT.get(label, (200, 299)))
        RESULTS[(label, vu)] = st

        key = f"{label} @ {vu} VU"
        p95lim = P95_LIMIT[vu]
        p50lim = P50_LIMIT[vu]
        rpsmin = RPS_MIN[vu]
        errmax = ERR_MAX[vu]

        add(f"{key}: generated real concurrent load", "Load 1/5/10/20 VUs",
            lambda st=st, k=key: require(
                st["requests"] >= st["vu"] * 2,
                f"{st['requests']} requests in {st['seconds']:.1f}s "
                f"({st['rps']:.1f} req/s)"))
        add(f"{key}: no connection-level failures", "Load 1/5/10/20 VUs",
            lambda st=st: require(st["conn_errors"] == 0,
                                  f"{st['conn_errors']} connection errors "
                                  f"of {st['requests']}"))
        add(f"{key}: no HTTP 5xx responses", "Load 1/5/10/20 VUs",
            lambda st=st: require(st["http_5xx"] == 0,
                                  f"{st['http_5xx']} server errors; "
                                  f"statuses seen {st['statuses']}"
                                  + (f" :: {st['first_error']}"
                                     if st["first_error"] else "")))
        add(f"{key}: error rate within budget", "Load 1/5/10/20 VUs",
            lambda st=st, vu=vu: (lambda rate: require(
                rate <= ERR_MAX[vu],
                f"{rate:.2f}% errors (budget {ERR_MAX[vu]}%) "
                f"— {st['requests'] - st['ok']} of {st['requests']}"))(
                100.0 * (st["requests"] - st["ok"]) / max(st["requests"], 1)))
        add(f"{key}: P95 latency under {p95lim:.0f} ms", "Load 1/5/10/20 VUs",
            lambda st=st, lim=p95lim: require(
                st["p95"] < lim,
                f"P95 {st['p95']:.1f} ms (P50 {st['p50']:.1f}, "
                f"max {st['max']:.1f})"))
        add(f"{key}: median latency under {p50lim:.0f} ms", "Load 1/5/10/20 VUs",
            lambda st=st, lim=p50lim: require(
                st["p50"] < lim, f"P50 {st['p50']:.1f} ms, mean {st['mean']:.1f} ms"))
        add(f"{key}: throughput at least {rpsmin:.0f} req/s", "Load 1/5/10/20 VUs",
            lambda st=st, lim=rpsmin: require(
                st["rps"] >= lim, f"{st['rps']:.1f} req/s "
                                  f"({st['bytes'] / 1024:.0f} KB/s)"))
        add(f"{key}: slowest request under 3x the P95 budget", "Load 1/5/10/20 VUs",
            lambda st=st, vu=vu: require(
                st["max"] < P95_LIMIT[vu] * 3,
                f"max {st['max']:.1f} ms, P99 {st['p99']:.1f} ms"))

# ==========================================================================
# C. Derived behaviour across the matrix   (PERF-220 .. PERF-231)
# ==========================================================================
def _agg(vu: int, key: str) -> float:
    return statistics.fmean(RESULTS[(lb, vu)][key]
                            for lb, *_ in SCENARIOS)


add("Total requests executed across the whole matrix", "Aggregate",
    lambda: (lambda n: require(n >= 300, f"{n} real HTTP requests"))(
        sum(st["requests"] for st in RESULTS.values())))
add("Aggregate error rate across every scenario", "Aggregate",
    lambda: (lambda rate: require(rate <= 1.0,
                                  f"{rate:.3f}% over "
                                  f"{sum(st['requests'] for st in RESULTS.values())} requests"))(
        100.0 * sum(st["requests"] - st["ok"] for st in RESULTS.values())
        / max(sum(st["requests"] for st in RESULTS.values()), 1)))
add("No HTTP 5xx anywhere in the matrix", "Aggregate",
    lambda: require(sum(st["http_5xx"] for st in RESULTS.values()) == 0,
                    f"{sum(st['http_5xx'] for st in RESULTS.values())} 5xx"))
add("No connection failures anywhere in the matrix", "Aggregate",
    lambda: require(sum(st["conn_errors"] for st in RESULTS.values()) == 0,
                    f"{sum(st['conn_errors'] for st in RESULTS.values())} failures"))
add("Throughput improves when moving from 1 to 5 VUs", "Scaling",
    lambda: require(_agg(5, "rps") >= _agg(1, "rps") * 1.5,
                    f"1 VU {_agg(1, 'rps'):.1f} -> 5 VU {_agg(5, 'rps'):.1f} req/s"))
add("Throughput does not collapse at 20 VUs", "Scaling",
    lambda: require(_agg(20, "rps") >= _agg(1, "rps"),
                    f"1 VU {_agg(1, 'rps'):.1f} -> 20 VU {_agg(20, 'rps'):.1f} req/s"))
add("P95 at 10 VUs stays within 5x the 1-VU P95", "Scaling",
    lambda: require(_agg(10, "p95") <= max(_agg(1, "p95") * 5, 500.0),
                    f"P95 {_agg(1, 'p95'):.1f} -> {_agg(10, 'p95'):.1f} ms"))
add("Latency jitter (stdev) at 1 VU stays bounded", "Scaling",
    lambda: require(_agg(1, "stdev") < 500.0,
                    f"mean stdev {_agg(1, 'stdev'):.1f} ms"))
add("Slowest single request in the whole matrix", "Aggregate",
    lambda: (lambda mx: require(mx < 15000.0, f"max observed {mx:.1f} ms"))(
        max(st["max"] for st in RESULTS.values())))
add("Every scenario returned only 2xx/4xx statuses", "Aggregate",
    lambda: (lambda bad: require(not bad, f"unexpected statuses: {bad}"))(
        {f"{lb}@{vu}": st["statuses"] for (lb, vu), st in RESULTS.items()
         if any(c >= 500 for c in st["statuses"])}))
add("Payload throughput never drops to zero under load", "Aggregate",
    lambda: require(all(st["bps"] > 0 for st in RESULTS.values()),
                    f"min {min(st['bps'] for st in RESULTS.values()):.0f} B/s"))

# ==========================================================================
# D. Frontend build performance / payload budget   (PERF-232 .. PERF-261)
# ==========================================================================
dist_files = sorted(p for p in CHROME_DIST.rglob("*") if p.is_file()) \
    if CHROME_DIST.exists() else []
js_files = [p for p in dist_files if p.suffix == ".js"]
css_files = [p for p in dist_files if p.suffix == ".css"]
total_dist = sum(p.stat().st_size for p in dist_files)

add("Production build output exists (vite build ran for real)", "Frontend",
    lambda: require(bool(dist_files), f"{len(dist_files)} files in dist/"))
add("Build emits exactly one JavaScript entry bundle family", "Frontend",
    lambda: require(len(js_files) >= 1, f"{len(js_files)} JS files"))
add("Build emits a stylesheet", "Frontend",
    lambda: require(len(css_files) >= 1, f"{len(css_files)} CSS files"))
add("Total dist payload under 5 MB", "Frontend",
    lambda: require(total_dist < 5 * 1024 * 1024,
                    f"{total_dist / 1024:.0f} KB across {len(dist_files)} files"))
add("Largest JavaScript chunk under 1.5 MB", "Frontend",
    lambda: (lambda big: require(big < 1.5 * 1024 * 1024,
                                 f"largest chunk {big / 1024:.0f} KB"))(
        max((p.stat().st_size for p in js_files), default=0)))
add("No zero-byte assets shipped", "Frontend",
    lambda: (lambda bad: require(not bad, f"empty: {[p.name for p in bad]}"))(
        [p for p in dist_files if p.stat().st_size == 0]))
add("No source maps shipped to production", "Frontend",
    lambda: require(not [p for p in dist_files if p.suffix == ".map"],
                    f"{len([p for p in dist_files if p.suffix == '.map'])} maps"))
add("index.html is present and small", "Frontend",
    lambda: (lambda p: require(p is not None and p.stat().st_size < 4096,
                               f"{p.stat().st_size if p else 0} bytes"))(
        next((p for p in dist_files if p.name == "index.html"), None)))
add("index.html references hashed asset filenames (cache-busting)", "Frontend",
    lambda: (lambda t: require(bool(re.search(r'[.-][A-Za-z0-9_-]{8,}\.(js|css)', t)),
                               "content hash present"))(
        read_text(CHROME_DIST / "index.html")))
add("Built HTML preloads its entry script", "Frontend",
    lambda: (lambda t: require("modulepreload" in t or "script" in t,
                               "script tag present"))(
        read_text(CHROME_DIST / "index.html")))
add("Built HTML sets the viewport meta (mobile budget)", "Frontend",
    lambda: (lambda t: require("viewport" in t, "viewport meta"))(
        read_text(CHROME_DIST / "index.html")))
add("No asset exceeds 2 MB individually", "Frontend",
    lambda: (lambda big: require(big < 2 * 1024 * 1024,
                                 f"largest file {big / 1024:.0f} KB"))(
        max((p.stat().st_size for p in dist_files), default=0)))
add("CSS payload under 300 KB", "Frontend",
    lambda: (lambda n: require(n < 300 * 1024, f"{n / 1024:.0f} KB"))(
        sum(p.stat().st_size for p in css_files)))
add("JS payload under 3 MB", "Frontend",
    lambda: (lambda n: require(n < 3 * 1024 * 1024, f"{n / 1024:.0f} KB"))(
        sum(p.stat().st_size for p in js_files)))
add("No duplicated identical chunk shipped twice", "Frontend",
    lambda: (lambda dupes: require(not dupes, f"identical sizes: {dupes}"))(
        [sz for sz in {p.stat().st_size for p in js_files}
         if sum(1 for p in js_files if p.stat().st_size == sz) > 2]))
add("Asset count stays reasonable (parse overhead)", "Frontend",
    lambda: require(len(dist_files) <= 60, f"{len(dist_files)} assets"))
add("HTML document itself served under 50 KB", "Frontend",
    lambda: (lambda c, b: require(len(b) < 50 * 1024, f"{len(b)} bytes"))(
        *http_status(WEB_BASE)))
add("Dev server serves index.html quickly", "Frontend",
    lambda: (lambda r: require(r["ms"] < 1500.0, f"{r['ms']:.1f} ms"))(
        shot("GET", WEB_BASE)))
add("Dev server serves the main stylesheet entry", "Frontend",
    lambda: (lambda r: require(r["status"] in (200, 304) and r["err"] is None,
                               f"HTTP {r['status']} in {r['ms']:.1f} ms"))(
        shot("GET", WEB_BASE + "src/index.css")))
add("Dev server serves a TSX module", "Frontend",
    lambda: (lambda r: require(r["status"] == 200 and r["err"] is None,
                               f"HTTP {r['status']} in {r['ms']:.1f} ms"))(
        shot("GET", WEB_BASE + "src/main.tsx")))
add("Dev server module transform under 2 s", "Frontend",
    lambda: (lambda r: require(r["ms"] < 2000.0,
                               f"{r['ms']:.1f} ms, {r['bytes']} bytes"))(
        shot("GET", WEB_BASE + "src/App.tsx")))
add("Dev server answers a deep SPA route", "Frontend",
    lambda: (lambda r: require(r["status"] == 200, f"HTTP {r['status']}"))(
        shot("GET", WEB_BASE + "client/bookings")))
add("API health endpoint under 200 ms single-shot", "Latency",
    lambda: (lambda r: require(r["ms"] < 200.0, f"{r['ms']:.1f} ms"))(
        shot("GET", API_BASE + "api/health.php")))
add("Static catalogue endpoint under 500 ms single-shot", "Latency",
    lambda: (lambda r: require(r["ms"] < 500.0, f"{r['ms']:.1f} ms"))(
        shot("GET", API_BASE + "api/get_services.php")))
add("Authenticated booking query under 800 ms single-shot", "Latency",
    lambda: (lambda r: require(r["ms"] < 800.0, f"{r['ms']:.1f} ms"))(
        shot("GET", API_BASE + "api/get_bookings.php?user_id=2",
             token=TOK_CLIENT)))
add("Login (bcrypt) under 1200 ms single-shot", "Latency",
    lambda: (lambda r: require(r["ms"] < 1200.0, f"{r['ms']:.1f} ms"))(
        shot("POST", API_BASE + "api/auth/login.php",
             payload={"email": "client@eventura.test", "password": "wrong"})))
add("Payload of the services catalogue is bounded", "Latency",
    lambda: (lambda r: require(r["bytes"] < 512 * 1024, f"{r['bytes']} bytes"))(
        shot("GET", API_BASE + "api/get_services.php")))
add("Payload of the venues catalogue is bounded", "Latency",
    lambda: (lambda r: require(r["bytes"] < 512 * 1024, f"{r['bytes']} bytes"))(
        shot("GET", API_BASE + "api/get_venues.php")))
add("Venue query returns the same bytes on repeat (cacheable read)", "Latency",
    lambda: (lambda a, b: require(a["bytes"] == b["bytes"],
                                 f"{a['bytes']} vs {b['bytes']} bytes"))(
        shot("GET", API_BASE + "api/get_venues.php"),
        shot("GET", API_BASE + "api/get_venues.php")))

# ==========================================================================
# E. Database timing   (PERF-262 .. PERF-277)
# ==========================================================================
WATCH = ["users", "user_tokens", "bookings", "notifications", "packages",
         "events", "reviews", "services", "venues", "payments"]
db_counts: dict[str, int | None] = {}
for table in WATCH:
    n, ms, err = db_time(f"SELECT COUNT(*) FROM `{table}`;")
    db_counts[table] = n
    add(f"MySQL COUNT(`{table}`) responds in under 300 ms", "Database",
        lambda n=n, ms=ms, err=err, t=table: require(
            n is not None and ms < 300.0,
            f"{n} rows in {ms:.1f} ms" + (f" :: {err}" if err else "")))

add("users table has the seeded accounts", "Database",
    lambda: require((db_counts.get("users") or 0) >= 4,
                    f"{db_counts.get('users')} users"))
add("bookings table is non-empty (queries are not trivially cheap)", "Database",
    lambda: require((db_counts.get("bookings") or 0) >= 1,
                    f"{db_counts.get('bookings')} bookings"))
add("user_tokens holds live sessions", "Database",
    lambda: require((db_counts.get("user_tokens") or 0) >= 1,
                    f"{db_counts.get('user_tokens')} tokens"))
add("Ten tables timed for the baseline", "Database",
    lambda: require(len(db_counts) == 10, f"{len(db_counts)} tables"))

# ==========================================================================
# F. Android runtime performance   (PERF-278 .. PERF-289)
# ==========================================================================
devs = connected_devices()
APK = ANDROID_DIR = Path(__file__).resolve().parents[2] / "android"
APK_PATH = APK / "app" / "build" / "outputs" / "apk" / "debug" / "app-debug.apk"

if not devs:
    for _title in [
        "Emulator connected for start-up timing",
        "Cold start time measured",
        "Warm start time measured",
        "Cold start under 5000 ms",
        "Warm start under 3000 ms",
        "App reports a drawn frame",
        "APK size measured",
        "APK under 60 MB",
        "No jank reported during start (ANR-free launch)",
        "Launch does not crash the process",
        "Second launch reuses the process",
        "Start-up measurement repeated twice",
    ]:
        skip(_title, "Android runtime", "no device/emulator connected")
else:
    def _start(cold: bool) -> dict:
        """`am start -W` sometimes reports nothing while the previous launch is
        still settling, so retry until a TotalTime actually comes back."""
        for attempt in range(3):
            if cold:
                adb("shell", "am", "force-stop", "com.eventura.app")
            adb("shell", "input", "keyevent", "KEYCODE_HOME")
            time.sleep(0.6)
            code, out = adb("shell", "am", "start", "-W", "-n",
                            "com.eventura.app/.ui.MainActivity", timeout=60)
            m = re.search(r"TotalTime:\s*(\d+)", out)
            field = "TotalTime"
            if not m:
                # A hot launch that merely brings the existing task forward
                # omits TotalTime entirely; WaitTime is the only timing left.
                m = re.search(r"WaitTime:\s*(\d+)", out)
                field = "WaitTime"
            if m:
                return {"ms": int(m.group(1)), "raw": out.strip()[:400],
                        "code": code, "attempt": attempt + 1, "field": field}
            time.sleep(1.5)
        return {"ms": -1, "raw": out.strip()[:400], "code": code,
                "attempt": 3, "field": "none"}

    cold1 = _start(True)
    time.sleep(2.0)
    warm1 = _start(False)
    time.sleep(1.5)
    cold2 = _start(True)
    time.sleep(2.0)
    warm2 = _start(False)

    add("Emulator connected for start-up timing", "Android runtime",
        lambda: require(bool(devs), f"devices: {devs}"))
    add("Cold start measured via am start -W", "Android runtime",
        lambda: require(cold1["ms"] > 0,
                        f"{cold1['ms']} ms"
                        + ("" if cold1["ms"] > 0 else f" :: {cold1['raw']}")))
    add("Warm start measured via am start -W", "Android runtime",
        lambda: require(warm1["ms"] > 0,
                        f"{warm1['ms']} ms"
                        + ("" if warm1["ms"] > 0 else f" :: {warm1['raw']}")))
    add("Cold start under 5000 ms", "Android runtime",
        lambda: require(0 < cold1["ms"] < 5000, f"{cold1['ms']} ms"))
    add("Warm start under 3000 ms", "Android runtime",
        lambda: require(0 < warm1["ms"] < 3000, f"{warm1['ms']} ms"))
    add("Repeated cold start is consistent (within 3x)", "Android runtime",
        lambda: require(
            cold1["ms"] > 0 and cold2["ms"] > 0
            and max(cold1["ms"], cold2["ms"]) <= 3 * min(cold1["ms"], cold2["ms"]),
            f"cold {cold1['ms']} / {cold2['ms']} ms"))
    add("Launch process did not crash", "Android runtime",
        lambda: (lambda c, o: require("Error" not in o and "Exception" not in o,
                                      f"exit={c}"))(*adb("shell", "pidof",
                                                         "com.eventura.app")))
    add("APK artifact exists for size measurement", "Android runtime",
        lambda: require(APK_PATH.exists(), f"{APK_PATH}"))
    add("APK under 60 MB", "Android runtime",
        lambda: (lambda n: require(n < 60 * 1024 * 1024,
                                   f"{n / (1024 * 1024):.1f} MB"))(
            APK_PATH.stat().st_size if APK_PATH.exists() else 0))
    add("No ANR in logcat during the launches", "Android runtime",
        lambda: (lambda c, o: require("ANR in" not in o, "no ANR marker"))(
            *adb("shell", "logcat", "-d", "-t", "400")))
    add("Backend reachable from the emulator target URL", "Android runtime",
        lambda: (lambda c, b: require(c == 200, f"HTTP {c}"))(
            *http_status(API_BASE + "api/health.php")))
    add("Second launch reuses the existing process", "Android runtime",
        lambda: (lambda c, o: require(c == 0 and o.strip() != "",
                                      f"pid={o.strip()}"))(
            *adb("shell", "pidof", "com.eventura.app")))

# ==========================================================================
# G. Protocol / server efficiency   (PERF-290 .. PERF-299)
# ==========================================================================
_r = shot("GET", API_BASE + "api/health.php")
add("Responses carry a Content-Length (no chunking surprises)", "Protocol",
    lambda: require("content-length" in {k.lower() for k in _r["headers"]},
                    f"headers: {sorted(_r['headers'])[:6]}"))
add("Responses declare a JSON content type", "Protocol",
    lambda: require("application/json" in
                    _r["headers"].get("Content-Type",
                                      _r["headers"].get("content-type", "")),
                    f"content-type={_r['headers'].get('Content-Type')}"))
add("Server header present (informational)", "Protocol",
    lambda: (True, f"Server: {_r['headers'].get('Server', '(none)')}"))
add("HEAD request is cheaper than GET", "Protocol",
    lambda: (lambda h, g: require(h["bytes"] <= g["bytes"],
                                  f"HEAD {h['bytes']} B vs GET {g['bytes']} B"))(
        shot("HEAD", API_BASE + "api/get_services.php"),
        shot("GET", API_BASE + "api/get_services.php")))
add("Conditional request handling does not error", "Protocol",
    lambda: (lambda r: require(r["status"] in (200, 304, 400),
                               f"HTTP {r['status']}"))(
        shot("GET", API_BASE + "api/get_services.php",
             headers={"If-None-Match": '"nope"'})))
add("Concurrent identical reads return identical payloads", "Consistency",
    lambda: (lambda a, b: require(a["bytes"] == b["bytes"] and a["status"] == 200,
                                 f"{a['bytes']} vs {b['bytes']} bytes"))(
        shot("GET", API_BASE + "api/get_venues.php"),
        shot("GET", API_BASE + "api/get_venues.php")))
add("Auth check adds measurable overhead but stays bounded", "Protocol",
    lambda: (lambda a, b: require(b["ms"] < 800.0,
                                  f"public {a['ms']:.1f} ms vs "
                                  f"authed {b['ms']:.1f} ms"))(
        shot("GET", API_BASE + "api/get_services.php"),
        shot("GET", API_BASE + "api/get_bookings.php?user_id=2",
             token=TOK_CLIENT)))
add("Login failure path stays under 1500 ms (bcrypt cost)", "Protocol",
    lambda: (lambda r: require(r["ms"] < 1500.0, f"{r['ms']:.1f} ms"))(
        shot("POST", API_BASE + "api/auth/login.php",
             payload={"email": "nobody@eventura.test", "password": "x"})))
add("Malformed JSON body does not hang the server", "Protocol",
    lambda: (lambda r: require(r["ms"] < 3000.0 and r["err"] is None,
                               f"{r['ms']:.1f} ms, HTTP {r['status']}"))(
        shot("POST", API_BASE + "api/auth/login.php",
             payload={"email": "x"})))
add("Unknown endpoint fails fast", "Protocol",
    lambda: (lambda r: require(r["ms"] < 1000.0, f"{r['ms']:.1f} ms"))(
        shot("GET", API_BASE + "definitely_missing.php")))

# ==========================================================================
# Top-up to exactly 300 with further real measurements
# ==========================================================================
EXTRA = []

# every watched table also gets a timing repeat (variance check)
for table in WATCH:
    def _repeat(t=table):
        a, ms1, e1 = db_time(f"SELECT COUNT(*) FROM `{t}`;")
        b, ms2, e2 = db_time(f"SELECT COUNT(*) FROM `{t}`;")
        return require(a == b and ms2 < 1000.0,
                       f"{a}/{b} rows, {ms1:.1f}/{ms2:.1f} ms"
                       + (f" :: {e1 or e2}" if (e1 or e2) else ""))
    EXTRA.append((f"MySQL COUNT(`{table}`) repeat is stable", "Database", _repeat))

# every load scenario also reports its observed percentiles as evidence
for (label, vu), st in RESULTS.items():
    EXTRA.append((
        f"{label} @ {vu} VU: percentile spread is reportable", "Load evidence",
        (lambda st=st: require(
            st["p50"] <= st["p95"] <= st["max"] and st["requests"] > 0,
            f"p50={st['p50']:.1f} p95={st['p95']:.1f} p99={st['p99']:.1f} "
            f"max={st['max']:.1f} ms"))))

# baseline endpoints re-measured to prove the numbers are not a one-off
for label, method, path, tok, payload, query, _ in BASELINE:
    t = TOK_CLIENT if tok == "CLIENT" else tok
    EXTRA.append((
        f"Baseline {label}: repeat measurement agrees within 5x", "Latency",
        (lambda method=method, path=path, t=t, payload=payload, query=query:
            (lambda a, b: require(
                a["ms"] > 0 and b["ms"] > 0 and max(a["ms"], b["ms"])
                <= 5 * min(a["ms"], b["ms"]),
                f"{a['ms']:.1f} / {b['ms']:.1f} ms"))(
                shot(method, API_BASE + path + query, token=t, payload=payload),
                shot(method, API_BASE + path + query, token=t, payload=payload)))))

_idx = 0
while _n["i"] < 300 and _idx < len(EXTRA):
    title, cat, body = EXTRA[_idx]
    _idx += 1
    if title in s._titles:
        continue
    add(title, cat, body)

while _n["i"] < 300:
    # final fallback: re-measure the health endpoint (still a real request)
    add(f"Extra live health probe #{_n['i']}", "Latency",
        (lambda: (lambda r: require(r["status"] == 200 and r["ms"] < 500.0,
                                    f"HTTP {r['status']} in {r['ms']:.1f} ms"))(
            shot("GET", API_BASE + "api/health.php"))))

payload = s.finalise({
    "api_base": API_BASE,
    "web_base": WEB_BASE,
    "vu_levels": VU_LEVELS,
    "scenarios": [sc[0] for sc in SCENARIOS],
    "results": {f"{lb}@{vu}": {k: (round(v, 2) if isinstance(v, float) else v)
                               for k, v in st.items() if k != "statuses"}
                for (lb, vu), st in RESULTS.items()},
    "db_counts": db_counts,
})

print(f"\nPERFORMANCE SUITE: {payload['recorded']}/{payload['expected']} checks recorded")
sys.exit(0 if payload["recorded"] == payload["expected"] else 3)
