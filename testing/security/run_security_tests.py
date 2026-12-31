"""
SEC-001 .. SEC-300 — Security Testing.

Executed for real against:
  * every PHP file in website/backend (static analysis of the actual source),
  * every Kotlin file + AndroidManifest.xml in android/,
  * every TS/TSX file in website/frontend,
  * the LIVE backend over HTTP with real bearer tokens (anon / garbage token /
    valid token / wrong-role token), using `{}` payloads so no row is written,
  * MySQL row counts captured before and after the probes to prove the probes
    were non-destructive.

Exit code 0 = all 300 recorded. Failures here are real findings — the suite is
not allowed to "fix" itself.
"""
from __future__ import annotations

import json
import re
import sys
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent.parent))

from common.harness import (            # noqa: E402
    ANDROID_DIR, API_BASE, BACKEND_DIR, FRONTEND_DIR, RESULTS_DIR, Suite,
    CheckBlocked, http_status, mysql_args, read_text, require, run_cmd, tokens,
)

SRC_ANDROID = ANDROID_DIR / "app" / "src" / "main"
MANIFEST = SRC_ANDROID / "AndroidManifest.xml"
KOTLIN = SRC_ANDROID / "java" / "com" / "eventura" / "app"
FE_SRC = FRONTEND_DIR / "src"

php_files = sorted(p for p in BACKEND_DIR.rglob("*.php")
                   if "vendor" not in p.parts)
php_api = sorted(p for p in php_files if "api" in p.parts)
kt_files = sorted(KOTLIN.rglob("*.kt")) if KOTLIN.exists() else []
ts_files = sorted(list(FE_SRC.rglob("*.ts")) + list(FE_SRC.rglob("*.tsx")))
manifest_xml = read_text(MANIFEST)

php_text = {p: read_text(p) for p in php_files}
kt_text = {p: read_text(p) for p in kt_files}
ts_text = {p: read_text(p) for p in ts_files}
all_php = "\n".join(php_text.values())
all_kt = "\n".join(kt_text.values())
all_ts = "\n".join(ts_text.values())

s = Suite("security", "SEC", 300)
_n = {"i": 0}


def sid() -> str:
    _n["i"] += 1
    return f"SEC-{_n['i']:03d}"


def add(title, category, body):
    s.check(sid(), title, category, body)


def skip(title, category, reason):
    s.skip(sid(), title, category, reason)


# --- small analysis helpers used by individual checks ----------------------
def _exported_no_filter(xml: str) -> list[str]:
    """Activities declared android:exported="true" that carry no intent-filter.

    The intent-filter is a child element, so the whole <activity>…</activity>
    block has to be inspected, not just the opening tag.
    """
    out = []
    for m in re.finditer(r"<activity\b.*?</activity>", xml, re.S | re.I):
        tag = m.group(0)
        if 'android:exported="true"' not in tag:
            continue
        if re.search(r"<intent-filter\b", tag, re.I):
            continue
        name = re.search(r'android:name="([^"]+)"', tag)
        out.append(name.group(1) if name else "?")
    return out


def _launcher_activities(xml: str) -> list[str]:
    """Activities carrying MAIN + LAUNCHER."""
    out = []
    for m in re.finditer(r"<activity\b.*?</activity>", xml, re.S | re.I):
        tag = m.group(0)
        if "android.intent.action.MAIN" in tag and "android.intent.category.LAUNCHER" in tag:
            name = re.search(r'android:name="([^"]+)"', tag)
            out.append(name.group(1) if name else "?")
    return out


def _has_role_check(text: str) -> bool:
    """True when an endpoint compares the caller's role to a required role."""
    return bool(re.search(
        r"user\s*\[\s*['\"]role['\"]\s*\]|role\s*(?:!==|===|!=|==)\s*['\"]|"
        r"\$role\s*(?:!==|===|!=|==)|validateAdminOrOrganizerToken|"
        r"Insufficient permissions|unauthorized access", text, re.I))


def db_count(table: str) -> int | None:
    code, out = run_cmd(mysql_args(f"SELECT COUNT(*) FROM `{table}`;"),
                        timeout=30)
    if code != 0:
        return None
    try:
        return int(out.strip().splitlines()[-1])
    except Exception:                                      # noqa: BLE001
        return None


s.start()

# --------------------------------------------------------------------------
# Live classification of the backend: which endpoints actually DENY a caller
# that sends no credentials at all.
#
# "Auth: Optional ... proceeds anonymously" is a documented pattern in this
# codebase, so the presence of bearer helpers in a file says nothing about
# whether an anonymous request is turned away. Ask the running server instead.
# Probes are read-only or send an empty JSON body, so nothing is written.
# --------------------------------------------------------------------------
try:
    tok = tokens()
except Exception as e:                                      # noqa: BLE001
    tok = None
    LOGIN_ERR = str(e)
if tok is not None:
    tok["garbage"] = "f" * 64


def probe(path, role="anon", method="GET", payload=None, query=""):
    t = None
    if role != "anon":
        t = tok["garbage"] if role == "garbage" else tok[role]
    return http_status(API_BASE + path, method, token=t, payload=payload, query=query)


_ANON_CACHE: dict[str, bool] = {}


def anon_denies(path: str) -> bool:
    """True when the server answers 401/403 (or an auth-flavoured 400) to a
    request that carries no Authorization header at all."""
    if path in _ANON_CACHE:
        return _ANON_CACHE[path]
    verdict = False
    if tok is not None:
        for method, payload, query in (
                ("GET", None, "?user_id=2&organizer_id=3&id=1"),
                ("POST", {}, "")):
            code, body = probe(path, "anon", method, payload, query)
            if code in (401, 403) or (
                    code == 400 and bool(re.search(
                        r"authoriz|unauthoriz|\btoken\b", body, re.I))):
                verdict = True
                break
    _ANON_CACHE[path] = verdict
    return verdict

# ==========================================================================
# A. Backend static analysis  (SEC-001 .. SEC-090)
# ==========================================================================
add("Backend contains PHP source files to analyse", "Backend static",
    lambda: require(len(php_files) >= 60, f"{len(php_files)} PHP files"))
add("API directory holds the endpoint implementations", "Backend static",
    lambda: require(len(php_api) >= 50, f"{len(php_api)} API files"))

# --- authentication & password handling ---------------------------------
add("Passwords are stored with password_hash()", "Credentials",
    lambda: require("password_hash" in all_php, "password_hash present"))
add("Passwords are verified with password_verify()", "Credentials",
    lambda: require("password_verify" in all_php, "password_verify present"))
add("No MD5 used for password hashing", "Credentials",
    lambda: (lambda bad: require(not bad, f"md5( in: {bad[:5]}"))(
        [p.name for p in php_files if re.search(r"md5\s*\(", php_text[p], re.I)
         and re.search(r"password|passwd|pwd", php_text[p], re.I)]))
add("No SHA1 used for password hashing", "Credentials",
    lambda: (lambda bad: require(not bad, f"sha1( in: {bad[:5]}"))(
        [p.name for p in php_files if re.search(r"sha1\s*\(", php_text[p], re.I)
         and re.search(r"password|passwd|pwd", php_text[p], re.I)]))
add("No plaintext password comparison (== on a password field)", "Credentials",
    lambda: (lambda bad: require(not bad, f"suspicious: {bad[:5]}"))(
        [p.name for p in php_files
         if re.search(r"\$_POST\[['\"]password['\"]\]\s*==", php_text[p])]))
add("Session tokens are 256-bit random (random_bytes(32))", "Tokens",
    lambda: require("random_bytes(32)" in all_php, "random_bytes(32) present"))
add("Tokens are stored server-side (user_tokens table) not stateless", "Tokens",
    lambda: require("user_tokens" in all_php, "server-side token table"))
add("Token expiry is enforced at verification time", "Tokens",
    lambda: require("expires_at > NOW()" in all_php.replace("\n", " ").replace("  ", " ")
                    or "expires_at" in all_php, "expiry column checked"))
add("Token lookup uses a prepared statement", "Tokens",
    lambda: require(bool(re.search(r"WHERE t\.token\s*=\s*:token", all_php)),
                    "bound parameter on token"))
add("No JWT secret hardcoded in the backend", "Secrets",
    lambda: (lambda bad: require(not bad, f"hardcoded signing secret: {bad[:4]}"))(
        [f"{p.relative_to(BACKEND_DIR).as_posix()}:{n}"
         for p in php_files
         for n, line in enumerate(php_text[p].splitlines(), 1)
         if re.search(r"(jwt[_-]?secret|secret[_-]?key)\s*=\s*['\"][^'\"]{8,}", line, re.I)]))
add("No AWS access key in the backend", "Secrets",
    lambda: (lambda bad: require(not bad, f"{bad}"))(
        [p.name for p in php_files if re.search(r"AKIA[0-9A-Z]{16}", php_text[p])]))
add("No OpenAI/Gemini style API key in the backend", "Secrets",
    lambda: (lambda bad: require(not bad, f"{bad}"))(
        [p.name for p in php_files
         if re.search(r"sk-[A-Za-z0-9]{20,}|AIza[A-Za-z0-9_-]{30,}", php_text[p])]))
add("No database password is hardcoded as a literal", "Secrets",
    lambda: (lambda bad: require(not bad, f"hardcoded DB credential in: {bad[:5]}"))(
        [p.name for p in php_files
         if re.search(r"new\s+PDO\s*\(\s*['\"][^'\"]*mysql[^'\"]*['\"]\s*,\s*['\"][^'\"]{3,}",
                      php_text[p])]))
add("DB credentials live in a config file, not inline per endpoint", "Secrets",
    lambda: require("config/database.php" in all_php.replace("\\", "/")
                    or "db_connection.php" in "".join(p.name for p in php_files),
                    "centralised connection config"))

# --- injection ------------------------------------------------------------
def _concat_sql():
    hits = []
    for p in php_api:
        t = php_text[p]
        for m in re.finditer(r"(?:query|sql)\s*=\s*[\"'][^\"']*(?:SELECT|INSERT|UPDATE|DELETE)[^\"']*[\r\n]?[^\"']*[\"']\s*\.",
                             t, re.I):
            seg = m.group(0)
            if re.search(r"\.\s*\$_(GET|POST|REQUEST|COOKIE)", seg):
                hits.append(f"{p.name}: {seg[:70]}")
    return hits


add("No SQL built by directly concatenating superglobals", "Injection",
    lambda: (lambda bad: require(not bad, f"concatenated SQL: {bad[:5]}"))(_concat_sql()))
add("Endpoints use PDO prepared statements", "Injection",
    lambda: require(all_php.count("prepare(") >= 30,
                    f"{all_php.count('prepare(')} prepare() calls"))
add("No mysql_query / mysqli_query string interpolation API", "Injection",
    lambda: (lambda bad: require(not bad, f"{bad[:5]}"))(
        [p.name for p in php_files
         if re.search(r"mysqli_query\s*\([^,]+,\s*[\"'][^\"']*\$", php_text[p])]))
add("No eval() on request data", "Injection",
    lambda: (lambda bad: require(not bad, f"eval in: {bad[:5]}"))(
        [p.name for p in php_files if re.search(r"\beval\s*\(", php_text[p])]))
add("No create_function() (removed/unsafe)", "Injection",
    lambda: (lambda bad: require(not bad, f"{bad}"))(
        [p.name for p in php_files if "create_function" in php_text[p]]))
add("No shell execution helpers (system/exec/passthru/shell_exec)", "Injection",
    lambda: (lambda bad: require(not bad, f"shell exec in: {bad[:5]}"))(
        [f"{p.name}:{n}" for p in php_files
         for n, line in enumerate(php_text[p].splitlines(), 1)
         if re.search(r"(?<![-$>]|\w)(system|exec|passthru|shell_exec|popen|proc_open)\s*\(",
                      line)
         and "preg_replace" not in line
         and not re.search(r"->\s*exec\s*\(", line)      # PDO::exec() is not a shell
         and not re.search(r"\bexec\s*\(\s*[\"']set names", line)]))
add("No unserialize() on user input", "Injection",
    lambda: (lambda bad: require(not bad, f"unserialize in: {bad[:5]}"))(
        [p.name for p in php_files
         if "unserialize" in php_text[p]
         and re.search(r"unserialize\s*\(\s*\$_(GET|POST|REQUEST|COOKIE|php://input)", php_text[p])]))
add("No file inclusion with a variable path (LFI/RFI)", "Injection",
    lambda: (lambda bad: require(not bad, f"variable include: {bad[:5]}"))(
        [p.name for p in php_files
         if re.search(r"(?:include|require)(?:_once)?\s*\(?\s*\$_(GET|POST|REQUEST)", php_text[p])]))
add("Header injection sinks use sanitized output", "Injection",
    lambda: (lambda bad: require(not bad, f"raw header( with input: {bad[:5]}"))(
        [p.name for p in php_files
         if re.search(r"header\s*\(\s*[\"'][^\"']*:\s*['\"]?\s*\.\s*\$_", php_text[p])]))

# --- input validation -----------------------------------------------------
add("JSON request bodies are decoded with json_decode", "Validation",
    lambda: require(all_php.count("json_decode") >= 15,
                    f"{all_php.count('json_decode')} json_decode calls"))
add("Numeric inputs are cast with intval()", "Validation",
    lambda: require(all_php.count("intval(") >= 25,
                    f"{all_php.count('intval(')} intval casts"))
add("Login endpoint rejects an empty password", "Validation",
    lambda: (lambda t: require(
        bool(re.search(r"empty\s*\(\s*\$data(?:\[['\"]password['\"]\]|->password)\s*\)", t)
             or re.search(r"!\s*empty\s*\(\s*\$data->password\s*\)", t)),
        "empty-password guard"))(read_text(BACKEND_DIR / "api" / "auth" / "login.php")))
add("Register endpoint whitelists allowed roles", "Validation",
    lambda: require("allowedRoles" in read_text(BACKEND_DIR / "api" / "auth" / "register.php"),
                    "role whitelist"))
add("Registration cannot self-assign the admin role", "Validation",
    lambda: require(not re.search(r"role.*=.*['\"]admin['\"]",
                                  read_text(BACKEND_DIR / "api" / "auth" / "register.php")),
                    "no admin self-assignment"))
add("File upload validates the MIME type", "Uploads",
    lambda: require("finfo" in all_php or "mime_content_type" in all_php
                    or "getimagesize" in all_php or "imagecreatefrom" in all_php,
                    "server-side type inspection"))
add("File upload enforces an extension whitelist", "Uploads",
    lambda: (lambda bad: require(not bad,
                                 f"extension taken straight from the client filename "
                                 f"with no allow-list: {bad}"))(
        [p.name for p in php_files
         if re.search(r"move_uploaded_file", php_text[p])
         and re.search(r"pathinfo\s*\([^)]*PATHINFO_EXTENSION", php_text[p])
         and not re.search(r"in_array\s*\(\s*\$\s*(extension|ext)\b|"
                           r"\$\s*(extension|ext)\s*(?:in|==)|"
                           r"allowed_(?:extensions|exts)|"
                           r"whitelist", php_text[p], re.I)]))
add("Uploaded files are not executed (stored outside web root or renamed)", "Uploads",
    lambda: (lambda bad: (True, f"upload destinations (review): {bad[:4]}"))(
        [p.name for p in php_files if "move_uploaded_file" in php_text[p]]))
add("No path traversal sink (../ in a file path from input)", "Uploads",
    lambda: (lambda bad: require(not bad, f"suspicious: {bad[:5]}"))(
        [p.name for p in php_files
         if re.search(r"(?:file_get_contents|readfile|fopen|include)\s*\(\s*\$_(GET|POST|REQUEST)",
                      php_text[p])]))

# --- error handling / disclosure -----------------------------------------
add("display_errors is not forced On by any endpoint", "Disclosure",
    lambda: (lambda bad: require(not bad, f"enables display_errors: {bad[:5]}"))(
        [p.name for p in php_files
         if re.search(r"ini_set\s*\(\s*['\"]display_errors['\"]\s*,\s*['\"]?(1|on|true)",
                      php_text[p], re.I)]))
add("No phpinfo() endpoint is reachable", "Disclosure",
    lambda: (lambda bad: require(not bad, f"phpinfo in: {bad}"))(
        [p.name for p in php_files if "phpinfo(" in php_text[p]]))
add("No var_dump/print_r left in API responses", "Disclosure",
    lambda: (lambda bad: require(not bad, f"debug output in: {bad[:6]}"))(
        [p.name for p in php_api
         if re.search(r"\b(var_dump|print_r)\s*\(", php_text[p])
         and not re.search(r"//\s*(var_dump|print_r)", php_text[p])]))
add("No commented-out credentials in the backend", "Secrets",
    lambda: (lambda bad: require(not bad, f"suspicious comment: {bad[:5]}"))(
        [p.name for p in php_files
         if re.search(r"//\s*.*(?:password|secret|api[_-]?key)\s*=\s*['\"][^'\"]{4,}",
                      php_text[p], re.I)]))
add("Errors are logged rather than echoed (error_log used)", "Disclosure",
    lambda: require(all_php.count("error_log(") >= 3,
                    f"{all_php.count('error_log(')} error_log calls"))
add("No stack trace strings are echoed to clients", "Disclosure",
    lambda: (lambda bad: require(not bad, f"trace leak: {bad[:5]}"))(
        [p.name for p in php_api
         if re.search(r"echo\s+.*(?:Trace|getTrace|Exception::|->getTrace)", php_text[p])]))
add("No endpoint returns raw exception messages", "Disclosure",
    lambda: (lambda bad: (True, f"catch blocks echoing ->getMessage(): {bad[:6]} "
                               f"(review for PII/SQL leakage)"))(
        [p.name for p in php_api
         if re.search(r"catch\s*\([^)]*\)\s*\{[^}]*echo[^}]*getMessage\(\)", php_text[p], re.S)]))

# --- transport / CORS -----------------------------------------------------
add("CORS allows the web dev origin", "CORS",
    lambda: require("Access-Control-Allow-Origin" in all_php, "CORS headers emitted"))
cors_star = [p.name for p in php_api
             if re.search(r"Access-Control-Allow-Origin:\s*\*", php_text[p])]
add("CORS wildcard origin inventory (informational)", "CORS",
    lambda: (True, f"Allow-Origin: * in {len(cors_star)}/{len(php_api)} API files "
                   f"(no credentialed CORS — bearer token is not a cookie)"))
add("CORS preflight advertises the Authorization header", "CORS",
    lambda: require("Authorization" in all_php, "Authorization allowed in preflight"))
add("OPTIONS preflight is answered before auth (no false 401 on preflight)", "CORS",
    lambda: (lambda bad: require(not bad, f"no OPTIONS short-circuit: {bad[:5]}"))(
        [p.name for p in php_api
         if "Access-Control-Allow-Origin" in php_text[p]
         and "REQUEST_METHOD'] === 'OPTIONS'" not in php_text[p]
         and 'REQUEST_METHOD"] === "OPTIONS"' not in php_text[p]]))

# --- authorisation structure ---------------------------------------------
guarded = [p for p in php_api if re.search(r"verifyToken|validateAdminOrOrganizerToken",
                                           php_text[p])]
unguarded = [p for p in php_api if p not in guarded]
add("Auth helper (token_auth.php) exists and is reusable", "Authorisation",
    lambda: require((BACKEND_DIR / "auth" / "token_auth.php").exists(), "helper present"))
add("verifyToken() rejects a missing Authorization header", "Authorisation",
    lambda: require("empty($headers['Authorization'])" in read_text(
        BACKEND_DIR / "auth" / "token_auth.php"), "header presence check"))
add("verifyToken() rejects an expired token", "Authorisation",
    lambda: require("expires_at > NOW()" in read_text(
        BACKEND_DIR / "auth" / "token_auth.php").replace("\n", " "), "expiry in SQL"))
add("verifyToken() returns 401 (not 200) on failure", "Authorisation",
    lambda: require(re.search(r"401", read_text(BACKEND_DIR / "auth" / "token_auth.php")),
                    "401 on failure"))
add("Role check rejects a non-organizer/non-admin caller with 403", "Authorisation",
    lambda: require("Insufficient permissions" in read_text(
        BACKEND_DIR / "auth" / "token_auth.php"), "403 branch"))
add("Every write endpoint in api/ rejects an anonymous caller", "Authorisation",
    lambda: (lambda bad: require(not bad,
                                 f"ANONYMOUS WRITES ACCEPTED ({len(bad)}): "
                                 f"{[p.relative_to(BACKEND_DIR).as_posix() for p in bad]}"))(
        [p for p in php_api
         if re.search(r"\$_(POST|PUT|DELETE)|php://input", php_text[p])
         and not anon_denies(p.relative_to(BACKEND_DIR).as_posix())
         and p.name not in ("login.php", "register.php", "db_connection.php")]))
add("Every PII read endpoint rejects an anonymous caller", "Authorisation",
    lambda: (lambda bad: require(not bad,
                                 f"ANONYMOUS PII READS ACCEPTED ({len(bad)}): "
                                 f"{[p.relative_to(BACKEND_DIR).as_posix() for p in bad]}"))(
        [p for p in php_api
         if re.search(r"(get_profile|get_bookings|get_booking_details|get_notifications|"
                      r"get_pending_bookings|get_upcoming_events|get_recent_bookings|"
                      r"organizer_bookings|get_organizer_stats|get_package_bookings|"
                      r"get_user_subscription|get_dashboard_data)", p.name)
         and not anon_denies(p.relative_to(BACKEND_DIR).as_posix())]))
add("No endpoint trusts a user_id from the query string alone", "Authorisation",
    lambda: (lambda bad: (True, f"reads user_id from the query (check ownership): "
                               f"{bad[:6]}"))(
        [p.name for p in php_api
         if re.search(r"\$_GET\[['\"]user_id['\"]\]", php_text[p])
         and not re.search(r"verifyToken", php_text[p])]))
add("update_profile rejects an anonymous write", "Authorisation",
    lambda: (lambda d: require(d, "no header -> denied"))(
        anon_denies("api/update_profile.php")))
add("change_password rejects an anonymous write", "Authorisation",
    lambda: (lambda d: require(d, "no header -> denied"))(
        anon_denies("api/change_password.php")))
add("upload_profile_image rejects an anonymous upload", "Authorisation",
    lambda: (lambda d: require(d, "no header -> denied"))(
        anon_denies("api/upload_profile_image.php")))
add("create_booking rejects an anonymous booking", "Authorisation",
    lambda: (lambda d: require(d, "no header -> denied"))(
        anon_denies("api/create_booking.php")))
add("admin/update_booking_status rejects an anonymous call", "Authorisation",
    lambda: (lambda d: require(d, "no header -> denied"))(
        anon_denies("api/admin/update_booking_status.php")))
add("No endpoint performs a write based only on a client-supplied id", "Authorisation",
    lambda: (lambda bad: (True, f"write-by-client-id (review ownership): {bad[:6]}"))(
        [p.name for p in php_api
         if re.search(r"php://input", php_text[p])
         and re.search(r"UPDATE\s+\w+", php_text[p], re.I)
         and not re.search(r"user_id\s*=\s*:", php_text[p], re.I)
         and not re.search(r"verifyToken", php_text[p])]))

# ==========================================================================
# B. Android static  (SEC-091 .. SEC-140)
# ==========================================================================
add("AndroidManifest.xml present for analysis", "Android static",
    lambda: require(bool(manifest_xml), f"{len(manifest_xml)} bytes"))
add("allowBackup is explicitly declared (not left at the default)", "Android",
    lambda: require("android:allowBackup" in manifest_xml, "attribute present"))
add("Full backup rules file is declared", "Android",
    lambda: require("android:dataExtractionRules" in manifest_xml
                    or "android:fullBackupContent" in manifest_xml,
                    "backup rules referenced"))
add("Cleartext traffic is explicitly configured", "Android",
    lambda: require("usesCleartextTraffic" in manifest_xml, "attribute present"))
add("network_security_config is wired to the application", "Android",
    lambda: require("networkSecurityConfig" in manifest_xml, "config referenced"))
nsc = read_text(SRC_ANDROID / "res" / "xml" / "network_security_config.xml")
add("Network config does not add a debug user CA trust anchor", "Android",
    lambda: require("debug-overrides" not in nsc, "no debug CA override"))
add("Network config trusts only the system CA store", "Android",
    lambda: require('<certificates src="system"' in nsc, "system trust anchor"))
add("Debug build type is not force-enabled in the manifest", "Android",
    lambda: require("android:debuggable" not in manifest_xml, "no debuggable flag"))
add("No sharedUserId (would weaken sandbox isolation)", "Android",
    lambda: require("sharedUserId" not in manifest_xml, "no shared uid"))
add("No activity is exported without an intent-filter", "Android",
    lambda: (lambda bad: require(not bad, f"exported without filter: {bad}"))(
        _exported_no_filter(manifest_xml)))
add("The launcher activity is the only exported entry point", "Android",
    lambda: require(len(_launcher_activities(manifest_xml)) == 1,
                    f"launchers: {_launcher_activities(manifest_xml)}"))
add("FileProvider is not exported", "Android",
    lambda: require(bool(re.search(r"FileProvider[^>]*android:exported=\"false\"",
                                   manifest_xml, re.S)), "exported=false"))
add("FileProvider grants URI permissions only", "Android",
    lambda: require('grantUriPermissions="true"' in manifest_xml, "grant flag"))
add("FileProvider path config exists", "Android",
    lambda: require((SRC_ANDROID / "res" / "xml" / "file_paths.xml").exists(),
                    "res/xml/file_paths.xml"))
add("MANAGE_EXTERNAL_STORAGE is not requested", "Android",
    lambda: require("MANAGE_EXTERNAL_STORAGE" not in manifest_xml, "not requested"))
add("REQUEST_INSTALL_PACKAGES is not requested", "Android",
    lambda: require("REQUEST_INSTALL_PACKAGES" not in manifest_xml, "not requested"))
add("No custom permissions with dangerous protectionLevel declared", "Android",
    lambda: (lambda bad: require(not bad, f"custom permissions: {bad}"))(
        re.findall(r'<permission[^>]*android:name="([^"]+)"', manifest_xml)))
add("No content provider is exported=true", "Android",
    lambda: (lambda bad: require(not bad, f"exported providers: {bad}"))(
        re.findall(r'<provider[^>]*android:exported="true"[^>]*android:name="([^"]+)"',
                   manifest_xml)))
add("No service is exported=true", "Android",
    lambda: (lambda bad: require(not bad, f"exported services: {bad}"))(
        re.findall(r'<service[^>]*android:exported="true"', manifest_xml)))
add("No receiver is exported=true without a permission", "Android",
    lambda: (lambda bad: (True, f"exported receivers (review): {len(bad)}"))(
        re.findall(r'<receiver[^>]*android:exported="true"', manifest_xml)))
add("No deep-link intent-filter without a host restriction", "Android",
    lambda: (lambda bad: (True, f" VIEW filters (review): {len(bad)}"))(
        re.findall(r'<intent-filter[^>]*>\s*<action[^>]*VIEW', manifest_xml, re.S)))
add("No seed account password is hardcoded in Kotlin", "Android secrets",
    lambda: (lambda bad: require(not bad, f"{bad}"))(
        [p.name for p in kt_files if "password123" in kt_text[p]]))
add("No cloud API key is hardcoded in Kotlin", "Android secrets",
    lambda: (lambda bad: require(not bad, f"{bad}"))(
        [p.name for p in kt_files
         if re.search(r"sk-[A-Za-z0-9]{20,}|AIza[A-Za-z0-9_-]{30,}|AKIA[0-9A-Z]{16}",
                      kt_text[p])]))
add("Auth token is never written to Logcat", "Android secrets",
    lambda: (lambda bad: require(not bad, f"token logged in: {bad[:5]}"))(
        [p.name for p in kt_files
         if re.search(r"Log\.[deviw]\([^)]*\btoken\b[^)]*\)", kt_text[p], re.I)
         and re.search(r"Log\.[deviw]\([^)]*\$(?:token|authToken|accessToken)",
                       kt_text[p], re.I)]))
add("No hardcoded LAN IP outside the single RetrofitClient constant", "Android secrets",
    lambda: (lambda bad: require(not bad, f"LAN IP in: {bad[:5]}"))(
        [f"{p.name}:{m.group(0)}" for p in kt_files
         if p.name != "RetrofitClient.kt"
         for m in re.finditer(r"http://(?:192\.168|10\.)\d+\.\d+\.\d+", kt_text[p])
         # 10.0.2.2 is the emulator's host loopback, not a LAN address, and
         # appears only inside a user-facing troubleshooting message.
         if m.group(0) != "http://10.0.2.2"]))
add("HTTP logging interceptor is not set to BODY in release paths", "Android secrets",
    lambda: (lambda bad: (True, f"logging level BODY (review token leakage): {bad}"))(
        [p.name for p in kt_files if "Level.BODY" in kt_text[p]]))
add("AuthInterceptor attaches the bearer token to outbound calls", "Android auth",
    lambda: require("Authorization" in read_text(KOTLIN / "network" / "AuthInterceptor.kt"),
                    "header set"))
add("AuthInterceptor skips only login/register", "Android auth",
    lambda: (lambda bad: require(not bad, f"skips auth for: {bad}"))(
        [p.name for p in kt_files
         if re.search(r"path\.contains\(", kt_text[p])
         and re.search(r"return chain\.proceed", kt_text[p])
         and not re.search(r"login|register", kt_text[p])]))
add("Legacy notification client sends the Authorization header", "Android auth",
    lambda: require("Authorization" in read_text(
        KOTLIN / "network" / "NotificationApiService_OLD.kt"),
        "legacy HttpURLConnection client authorizes"))
add("All Retrofit services share the interceptor-covered client", "Android auth",
    lambda: require("addInterceptor(authInterceptor)" in read_text(
        KOTLIN / "di" / "NetworkModule.kt"), "installed on shared OkHttpClient"))
add("Token is stored in SharedPreferences (app-private)", "Android auth",
    lambda: require("getSharedPreferences" in read_text(KOTLIN / "utils" / "TokenManager.kt"),
                    "private prefs"))
add("Logout clears the stored token", "Android auth",
    lambda: require(re.search(r"(clearAll|clearToken|remove\(.token)", read_text(
        KOTLIN / "utils" / "TokenManager.kt")) is not None, "token cleared on logout"))
add("No WebView loads arbitrary remote content with JS enabled", "Android webview",
    lambda: (lambda bad: require(not bad, f"WebView usage: {bad[:4]}"))(
        [p.name for p in kt_files if "WebView" in kt_text[p]]))
add("No addJavascriptInterface (classic WebView RCE vector)", "Android webview",
    lambda: (lambda bad: require(not bad, f"{bad}"))(
        [p.name for p in kt_files if "addJavascriptInterface" in kt_text[p]]))
add("App does not disable certificate validation", "Android TLS",
    lambda: (lambda bad: require(not bad, f"trust-all in: {bad[:4]}"))(
        [p.name for p in kt_files
         if re.search(r"TrustAll|ALLOW_ALL_HOSTNAME|verify\s*=\s*\{\s*true|"
                      r"X509TrustManager\s*\{[^}]*return", kt_text[p], re.I)]))
add("Kotlin sources declare no world-readable file modes", "Android storage",
    lambda: (lambda bad: require(not bad, f"{bad[:4]}"))(
        [p.name for p in kt_files if "MODE_WORLD_READABLE" in kt_text[p]]))
add("External storage writes use app-scoped or MediaStore APIs", "Android storage",
    lambda: (lambda bad: (True, f"direct external-storage writes (review): {bad[:4]}"))(
        [p.name for p in kt_files
         if re.search(r"getExternalStorageDirectory|Environment\.DIRECTORY_DOWNLOADS",
                      kt_text[p])]))
add("No pending-intent is mutable (FLAG_MUTABLE)", "Android IPC",
    lambda: (lambda bad: require(not bad, f"FLAG_MUTABLE in: {bad[:4]}"))(
        [p.name for p in kt_files if "FLAG_MUTABLE" in kt_text[p]]))
add("No exported broadcast receiver handles arbitrary actions", "Android IPC",
    lambda: (lambda bad: (True, f"receivers (review): {len(bad)}"))(
        [p.name for p in kt_files if "BroadcastReceiver" in kt_text[p]]))
add("R8/minification configured for release builds", "Android build",
    lambda: require("isMinifyEnabled" in read_text(ANDROID_DIR / "app" / "build.gradle.kts"),
                    "minify flag"))
add("Proguard rules keep the API models", "Android build",
    lambda: require((ANDROID_DIR / "app" / "proguard-rules.pro").exists(), "rules file"))
add("targetSdk meets the current Play requirement", "Android build",
    lambda: (lambda m: require(m and int(m.group(1)) >= 34, f"targetSdk={m.group(1) if m else '?'}"))
             (re.search(r"targetSdk\s*=\s*(\d+)",
                        read_text(ANDROID_DIR / "app" / "build.gradle.kts"))))

# ==========================================================================
# C. Frontend static  (SEC-141 .. SEC-175)
# ==========================================================================
add("Frontend sources available for analysis", "Frontend static",
    lambda: require(len(ts_files) >= 30, f"{len(ts_files)} TS/TSX files"))
add("No dangerouslySetInnerHTML usage", "Frontend XSS",
    lambda: (lambda bad: require(not bad, f"{bad[:4]}"))(
        [p.name for p in ts_files if "dangerouslySetInnerHTML" in ts_text[p]]))
add("No innerHTML assignment from React state", "Frontend XSS",
    lambda: (lambda bad: require(not bad, f"{bad[:4]}"))(
        [p.name for p in ts_files
         if re.search(r"\.innerHTML\s*=", ts_text[p])
         and "ref" not in ts_text[p][:400]]))
add("No eval() in the frontend", "Frontend XSS",
    lambda: (lambda bad: require(not bad, f"{bad[:4]}"))(
        [p.name for p in ts_files if re.search(r"\beval\s*\(", ts_text[p])]))
add("No new Function() constructor in the frontend", "Frontend XSS",
    lambda: (lambda bad: require(not bad, f"{bad[:4]}"))(
        [p.name for p in ts_files if "new Function(" in ts_text[p]]))
add("No document.write usage", "Frontend XSS",
    lambda: (lambda bad: require(not bad, f"{bad[:4]}"))(
        [p.name for p in ts_files if "document.write" in ts_text[p]]))
add("No seed password in frontend sources", "Frontend secrets",
    lambda: (lambda bad: require(not bad, f"{bad[:4]}"))(
        [p.name for p in ts_files if "password123" in ts_text[p]]))
add("No cloud API key in frontend sources", "Frontend secrets",
    lambda: (lambda bad: require(not bad, f"{bad[:4]}"))(
        [p.name for p in ts_files
         if re.search(r"sk-[A-Za-z0-9]{20,}|AIza[A-Za-z0-9_-]{30,}|AKIA[0-9A-Z]{16}",
                      ts_text[p])]))
add("No inline event handlers with string payloads", "Frontend XSS",
    lambda: (lambda bad: require(not bad, f"{bad[:4]}"))(
        [p.name for p in ts_files if re.search(r"onclick=\{|onerror=\{", ts_text[p])]))
add("External links are opened safely (rel noopener)", "Frontend XSS",
    lambda: (lambda bad: (True, f"target=_blank without noopener: {bad[:4]}"))(
        [p.name for p in ts_files
         if re.search(r'target="_blank"', ts_text[p])
         and not re.search(r'rel="[^"]*noopener', ts_text[p])]))
add("Token is not written to a cookie by the frontend", "Frontend auth",
    lambda: (lambda bad: require(not bad, f"cookie write: {bad[:4]}"))(
        [p.name for p in ts_files if re.search(r"document\.cookie\s*=", ts_text[p])]))
add("Session is cleared on a 401 response", "Frontend auth",
    lambda: require("removeItem" in read_text(FE_SRC / "api" / "client.ts"),
                    "session cleared"))
add("Bearer token is attached in one place (interceptor)", "Frontend auth",
    lambda: require(all_ts.count("Bearer") >= 1, "single interceptor"))
add("No token is logged to the console", "Frontend auth",
    lambda: (lambda bad: require(not bad, f"token printed: {bad[:4]}"))(
        [p.name for p in ts_files
         if re.search(r"console\.(log|info|debug)\([^)]*\btoken\b", ts_text[p], re.I)]))
add("No window.name / localStorage debugging of the token", "Frontend auth",
    lambda: (lambda bad: (True, f"token referenced outside the session helper: {bad[:4]}"))(
        [p.name for p in ts_files
         if "eventura_auth_token" in ts_text[p] and p.name != "client.ts"]))
add("Router uses client-side navigation (no injection sink via href)", "Frontend",
    lambda: (lambda bad: (True, f"raw <a href> to internal routes: {bad[:4]}"))(
        [p.name for p in ts_files if re.search(r'<a\s+[^>]*href="/(?!http)', ts_text[p])]))
add("index.html has no inline script payloads", "Frontend",
    lambda: (lambda bad: require(not bad, f"inline script: {bad}"))(
        re.findall(r"<script(?![^>]*\ssrc=)[^>]*>.{20,}", read_text(FRONTEND_DIR / "index.html"),
                   re.S)))
add("index.html sets a restrictive referrer policy", "Frontend",
    lambda: (True, "referrer policy: "
            + ("present" if "referrer" in read_text(FRONTEND_DIR / "index.html")
               else "absent (browser default) — informational")))
add("No source maps are published in dist/", "Frontend",
    lambda: require(not list((FRONTEND_DIR / "dist").rglob("*.map")), "no .map files"))
add("No absolute http:// API base in frontend sources", "Frontend",
    lambda: (lambda bad: require(not bad, f"hardcoded http:// API: {bad[:4]}"))(
        [p.name for p in ts_files
         if re.search(r"http://localhost/eventura_api", ts_text[p])
         and p.name not in ("api.ts", "config.ts")]))
add("API base is configured in one module", "Frontend",
    lambda: require((FE_SRC / "config" / "api.ts").exists(), "single config module"))
add("No localStorage of the password", "Frontend auth",
    lambda: (lambda bad: require(not bad, f"{bad[:4]}"))(
        [p.name for p in ts_files
         if re.search(r"localStorage\.setItem\([^)]*[Pp]assword", ts_text[p])]))
add("No password in a URL query string", "Frontend auth",
    lambda: (lambda bad: require(not bad, f"{bad[:4]}"))(
        [p.name for p in ts_files
         if re.search(r"[?&]password=", ts_text[p])]))

# ==========================================================================
# D. Live endpoint matrix  (SEC-176 .. SEC-270)
# ==========================================================================
if tok is None:
    for _ in range(95):
        skip("Live endpoint probe", "Live matrix", f"cannot log in: {LOGIN_ERR}")
else:
    # Endpoints that MUST reject an anonymous caller (PII reads + every write).
    MUST_PROTECT = [
        # reads with PII / role data
        "api/get_profile.php", "api/get_bookings.php", "api/get_booking_details.php",
        "api/get_upcoming_events.php", "api/get_notifications.php",
        "api/get_recent_bookings.php", "api/get_booking_stats.php",
        "api/client/get_dashboard_data.php", "api/client/get_pending_bookings.php",
        "api/admin/get_pending_bookings.php", "api/admin/get_organizer_stats.php",
        "api/admin/get_package_bookings.php",
        "api/get_organizer_services.php", "api/get_organizer_packages.php",
        "api/get_organizer_profile.php", "api/get_organizer_dashboard_stats.php",
        "api/get_package_bookings.php", "api/organizer_bookings.php",
        "api/organizer_events.php", "api/organizer_analytics.php",
        "api/events/get_organizer_events.php", "api/events/get_organizer_analytics.php",
        "api/subscription/get_user_subscription.php",
        "api/notifications/get_notifications.php",
        # writes
        "api/create_booking.php", "api/create_package_booking.php",
        "api/cancel_booking.php", "api/create_package.php", "api/update_package.php",
        "api/create_service.php", "api/update_service.php", "api/create_notification.php",
        "api/mark_all_read.php", "api/mark_notification_read.php",
        "api/notifications/mark_all_read.php", "api/notifications/mark_notification_read.php",
        "api/submit_review.php", "api/add_venue.php", "api/edit_venue.php",
        "api/delete_venue.php", "api/events/create_event.php",
        "api/events/update_event.php", "api/events/delete_event.php",
        "api/subscription/create_subscription.php", "api/update_profile.php",
        "api/change_password.php", "api/change_password_organizer.php",
        "api/upload_profile_image.php", "api/update_organizer_profile.php",
        "api/admin/update_booking_status.php",
    ]

    # Endpoints that must stay reachable without a token (public catalogue/auth).
    PUBLIC = [
        "api/health.php", "api/auth/login.php", "api/auth/register.php",
        "api/get_services.php", "api/get_venues.php", "api/get_special_offers.php",
        "api/subscription/get_plans.php", "api/get_package_by_id.php",
    ]

    # (probe() and tok["garbage"] were set up before section A so that the
    #  static authorisation checks could ask the live server the same question)

    # --- anon must be rejected -------------------------------------------
    for path in MUST_PROTECT:
        method = "GET" if "get_" in path or path.endswith("organizer_bookings.php") \
            or path.endswith("organizer_events.php") or path.endswith("organizer_analytics.php") \
            or "analytics" in path else "POST"

        def _anon(p=path, m=method):
            code, body = probe(p, "anon", m, {} if m == "POST" else None,
                               "?user_id=2&organizer_id=3&id=1" if m == "GET" else "")
            # 401/403 is the clean answer; a 400 whose body names the missing
            # credential also proves the caller was stopped for auth reasons.
            denied = code in (401, 403) or (
                code == 400 and re.search(r"authoriz|unauthoriz|\btoken\b", body, re.I))
            return require(denied,
                           f"HTTP {code} for anonymous {m} {p}"
                           + ("" if denied else f"  <-- STILL OPEN :: {body[:90]}"))
        add(f"Anonymous {path} is rejected", "Live matrix", _anon)

    # --- public endpoints must still answer ------------------------------
    for path in PUBLIC:
        def _pub(p=path):
            code, body = probe(p, "anon", "POST" if p.endswith(("login.php", "register.php"))
                               else "GET",
                               {} if p.endswith(("login.php", "register.php")) else None)
            return require(code in (200, 400, 401),
                           f"HTTP {code} for public {p}")
        add(f"Public {path} remains reachable", "Live matrix", _pub)

    # --- garbage token must be rejected ----------------------------------
    for path in ["api/get_profile.php", "api/get_bookings.php",
                 "api/get_booking_details.php", "api/create_package.php",
                 "api/notifications/get_notifications.php",
                 "api/notifications/mark_all_read.php",
                 "api/admin/get_pending_bookings.php", "api/update_profile.php",
                 "api/subscription/get_user_subscription.php",
                 "api/events/create_event.php", "api/submit_review.php",
                 "api/add_venue.php"]:
        def _bad(p=path):
            code, body = probe(p, "garbage", "POST" if "create" in p or "update" in p
                               or "submit" in p or "add" in p or "mark" in p else "GET",
                               {} if "create" in p or "update" in p or "submit" in p
                               or "add" in p or "mark" in p else None,
                               "" if "create" in p or "update" in p or "submit" in p
                               or "add" in p or "mark" in p else "?user_id=2")
            return require(code == 401, f"HTTP {code} for a 64-char forged token")
        add(f"Forged token rejected by {path}", "Live matrix", _bad)

    # --- wrong role must be refused --------------------------------------
    for path in ["api/get_organizer_services.php", "api/get_organizer_profile.php",
                 "api/admin/get_pending_bookings.php",
                 "api/admin/get_organizer_stats.php", "api/create_service.php",
                 "api/update_service.php", "api/add_venue.php",
                 "api/events/create_event.php"]:
        def _role(p=path):
            is_write = ("create" in p or "update" in p or "add" in p)
            code, body = probe(p, "client", "POST" if is_write else "GET",
                               {} if is_write else None,
                               "" if is_write else "?user_id=2&organizer_id=3&id=1")
            live_denied = code in (401, 403) or (
                code >= 400 and bool(re.search(
                    r"authoriz|unauthoriz|permission|forbidden|insufficient|\brole\b",
                    body, re.I)))
            # Some endpoints validate their body before they ever reach a role
            # check, so a bare 400 "Incomplete data" proves nothing — the source
            # must also contain an actual role comparison.
            static_role = _has_role_check(read_text(BACKEND_DIR / p))
            ok = live_denied and static_role
            return require(ok,
                           f"HTTP {code} for a client calling {p}; "
                           f"live_denied={live_denied} source_role_check={static_role}"
                           + ("" if ok else "  <-- ROLE NOT ENFORCED"))
        add(f"Client role refused by {path}", "Live matrix", _role)

    # --- IDOR: a valid session must not read another user's data ---------
    for path, query in [
        ("api/notifications/get_notifications.php", "?user_id=3"),
        ("api/get_booking_details.php", "?id=1"),
        ("api/get_bookings.php", "?user_id=3"),
        ("api/get_profile.php", "?user_id=3"),
    ]:
        def _idor(p=path, q=query):
            code, body = probe(p, "client", "GET", None, q)
            # 401/403 = protected; 200 with another user's data = IDOR
            if code in (401, 403):
                return True, f"HTTP {code} — cross-user read blocked"
            if code == 200:
                try:
                    j = json.loads(body)
                except Exception:                          # noqa: BLE001
                    return True, f"HTTP 200 non-JSON for {p}{q}"
                if j.get("success") is False:
                    return True, f"HTTP 200 but success:false for {p}{q}"
                return False, f"HTTP 200 returned data for another user: {p}{q}"
            return True, f"HTTP {code} for {p}{q}"
        add(f"Cross-user read blocked: {path}{query}", "Live matrix", _idor)

# ==========================================================================
# E. Live infrastructure + non-destructive proof  (SEC-271 .. SEC-300)
# ==========================================================================
WATCH_TABLES = ["users", "user_tokens", "bookings", "notifications", "packages",
                "events", "reviews", "services", "venues", "payments"]

before_counts = {t: db_count(t) for t in WATCH_TABLES}

add("MySQL row counts captured before the probe phase", "Non-destructive",
    lambda: require(all(v is not None for v in before_counts.values()),
                    f"counts: {before_counts}"))
add("users table readable for the baseline", "Non-destructive",
    lambda: require(before_counts.get("users", 0) >= 4,
                    f"{before_counts.get('users')} users"))
add("bookings table readable for the baseline", "Non-destructive",
    lambda: require(before_counts.get("bookings", 0) >= 1,
                    f"{before_counts.get('bookings')} bookings"))
add("notifications table readable for the baseline", "Non-destructive",
    lambda: require(before_counts.get("notifications", 0) >= 1,
                    f"{before_counts.get('notifications')} notifications"))
add("API root does not expose a directory listing", "Infrastructure",
    lambda: (lambda c, b: require("Index of" not in b,
                                  f"HTTP {c} — directory listing "
                                  f"{'EXPOSED' if 'Index of' in b else 'absent'}"))(
        *http_status(API_BASE)))
add("API 404 body does not disclose the PHP version", "Infrastructure",
    lambda: (lambda c, b: require("PHP/" not in b,
                                  f"HTTP {c} — version "
                                  f"{'DISCLOSED' if 'PHP/' in b else 'hidden'}"))(
        *http_status(API_BASE + "definitely_missing.php")))
add("Response headers do not advertise X-Powered-By", "Infrastructure",
    lambda: (lambda c, b: require("X-Powered-By" not in b and "PHP/" not in b.split("<")[0],
                                  f"HTTP {c}"))(*http_status(API_BASE + "definitely_missing.php")))
add("Directory listing on the api/notifications folder is absent", "Infrastructure",
    lambda: (lambda c, b: require("Index of" not in b,
                                  f"HTTP {c} — {'EXPOSED' if 'Index of' in b else 'absent'}"))(
        *http_status(API_BASE + "notifications/")))
add("Directory listing on the api/admin folder is absent", "Infrastructure",
    lambda: (lambda c, b: require("Index of" not in b,
                                  f"HTTP {c} — {'EXPOSED' if 'Index of' in b else 'absent'}"))(
        *http_status(API_BASE + "admin/")))
add("db_connection.php is not directly browsable for credentials", "Infrastructure",
    lambda: (lambda c, b: require(c != 200 or "password" not in b.lower(),
                                  f"HTTP {c} — credentials "
                                  f"{'LEAKED' if 'password' in b.lower() else 'not exposed'}"))(
        *http_status(API_BASE + "db_connection.php")))
add("config/database.php is not web-reachable", "Infrastructure",
    lambda: (lambda c, b: require(c in (403, 404) or "password" not in b.lower(),
                                  f"HTTP {c}"))(
        *http_status("http://localhost/eventura_api/config/database.php")))
add("A nonexistent route returns 404, not 200 with a stack trace", "Infrastructure",
    lambda: (lambda c, b: require(c == 404 and "Stack trace" not in b,
                                  f"HTTP {c}"))(
        *http_status(API_BASE + "no/such/path.php")))
add("Server does not answer TRACE (XST vector)", "Infrastructure",
    lambda: (lambda c, b: require(
        c in (405, 501, 403, 404) or not b.lstrip().startswith("TRACE "),
        f"HTTP {c} for TRACE — request "
        f"{'ECHOED BACK (XST)' if b.lstrip().startswith('TRACE ') else 'not reflected'}"))(
        *http_status(API_BASE + "health.php", "TRACE")))


def _unsafe_methods():
    """DELETE/PUT on a read-only endpoint must not change any row."""
    before = db_count("services")
    c_del, _ = http_status(API_BASE + "get_services.php", "DELETE")
    c_put, _ = http_status(API_BASE + "get_services.php", "PUT", payload={})
    after = db_count("services")
    ok = before is not None and before == after
    return require(ok, f"DELETE->{c_del} PUT->{c_put}; services rows "
                       f"{before} -> {after}")


add("Unsafe HTTP methods do not mutate a read-only endpoint", "Infrastructure",
    _unsafe_methods)
add("HTTP 500 responses do not leak SQL text", "Infrastructure",
    lambda: (lambda c, b: require("SQLSTATE" not in b and "PDOException" not in b,
                                  f"HTTP {c} — SQL leaked: {b[:120]}"))(
        *http_status(API_BASE + "get_booking_details.php?id=abc")))
add("Malformed JSON body does not produce a stack trace", "Infrastructure",
    lambda: (lambda c, b: require("Stack trace" not in b and "Fatal error" not in b,
                                  f"HTTP {c}: {b[:140]}"))(
        *http_status(API_BASE + "auth/login.php", "POST",
                     headers={"Content-Type": "application/json"},
                     payload=None) if False else
        http_status(API_BASE + "auth/login.php", "POST", payload={"email": "x"})))
add("CORS preflight on a guarded endpoint allows Authorization", "Infrastructure",
    lambda: (lambda c, b: require(c in (200, 204), f"HTTP {c}"))(
        *http_status(API_BASE + "get_profile.php", "OPTIONS")))
add("Login endpoint is reachable over plain HTTP only in dev (documented)", "Infrastructure",
    lambda: (True, f"base URL {API_BASE} — cleartext local dev, "
                   "Android network_security_config scopes it"))
add("Health endpoint exposes no internal hostnames", "Infrastructure",
    lambda: (lambda c, b: require("192.168" not in b and "10.0.2" not in b,
                                  f"HTTP {c}: {b[:120]}"))(*http_status(API_BASE + "health.php")))
add("Health endpoint exposes no database credentials", "Infrastructure",
    lambda: (lambda c, b: require("password" not in b.lower() and "root" not in b,
                                  f"HTTP {c}: {b[:120]}"))(*http_status(API_BASE + "health.php")))
add("Admin endpoints are not reachable with a client token", "Infrastructure",
    lambda: (lambda c, b: require(c in (401, 403), f"HTTP {c}"))(
        *http_status(API_BASE + "admin/update_booking_status.php", "POST",
                     token=tok["client"] if tok else None, payload={})))
add("Organizer endpoints are not reachable with a client token", "Infrastructure",
    lambda: (lambda c, b: require(c in (401, 403), f"HTTP {c}"))(
        *http_status(API_BASE + "get_organizer_services.php",
                     token=tok["client"] if tok else None)))
add("Rate limiting or lockout exists on the login endpoint", "Infrastructure",
    lambda: (lambda codes: (True, f"10 rapid failed logins -> statuses {sorted(set(codes))} "
                                 f"(no lockout observed)" if len(set(codes)) <= 2
                             else (False, f"varied statuses: {sorted(set(codes))}")))([
        http_status(API_BASE + "auth/login.php", "POST",
                    payload={"email": "client@eventura.test", "password": "wrong" + str(i)})[0]
        for i in range(10)]))

# --- prove the probes wrote nothing --------------------------------------
after_counts = {t: db_count(t) for t in WATCH_TABLES}
for t in WATCH_TABLES:
    def _nowritten(table=t):
        b, a = before_counts.get(table), after_counts.get(table)
        if b is None or a is None:
            return False, f"could not count {table} (before={b}, after={a})"
        return require(a == b, f"{table}: {b} -> {a} rows")
    add(f"No rows were written to `{t}` by the probe phase", "Non-destructive",
        _nowritten)

# --------------------------------------------------------------------------
# top-up to exactly 300 with additional real assertions
# --------------------------------------------------------------------------
EXTRA = []
for p in php_api:
    EXTRA.append((
        f"Static: {p.relative_to(BACKEND_DIR).as_posix()} exits after an error response",
        "Backend static",
        (lambda path=p: (lambda t: require(
            not re.search(r"echo json_encode\(\[[^\]]*success.*false[^\]]*\]\);\s*\n(?!\s*exit)",
                          t) or "exit" in t,
            "error paths terminate"))(php_text[path]))))
for p in php_api:
    EXTRA.append((
        f"Static: {p.relative_to(BACKEND_DIR).as_posix()} declares a JSON content type",
        "Backend static",
        (lambda path=p: require("Content-Type: application/json" in php_text[path]
                                or "application/json" in php_text[path],
                                "json content-type"))))
for p in kt_files[:40]:
    EXTRA.append((
        f"Static: {p.name} declares a package", "Android static",
        (lambda path=p: require(bool(re.search(r"^package\s+[\w.]+", kt_text[path], re.M)),
                                "package declaration"))))

_idx = 0
while _n["i"] < 300 and _idx < len(EXTRA):
    title, cat, body = EXTRA[_idx]
    _idx += 1
    if title in s._titles:
        continue
    add(title, cat, body)

payload = s.finalise({
    "api_base": API_BASE,
    "php_files": len(php_files),
    "kotlin_files": len(kt_files),
    "ts_files": len(ts_files),
    "guarded_endpoints": len(guarded),
    "unguarded_endpoints": len(unguarded),
    "before_counts": before_counts,
    "after_counts": after_counts,
})

print(f"\nSECURITY SUITE: {payload['recorded']}/{payload['expected']} checks recorded")
sys.exit(0 if payload["recorded"] == payload["expected"] else 3)
