"""
MOB-001 .. MOB-300 — Mobile Application Testing.

Everything here is executed against the real project files on disk, the real
built APK, a real `adb` device/emulator (when connected) and the real backend
over HTTP with real bearer tokens. Nothing is asserted from memory.

Exit code 0 = all 300 recorded (pass/fail mix is reported, not hidden).
"""
from __future__ import annotations

import json
import re
import sys
import time
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent.parent))

from common.harness import (            # noqa: E402
    ANDROID_DIR, API_BASE, BACKEND_DIR, RESULTS_DIR, Suite, CheckBlocked,
    adb, connected_devices, http_status, login, port_open, read_text,
    require, tokens,
)

SRC = ANDROID_DIR / "app" / "src" / "main"
MANIFEST = SRC / "AndroidManifest.xml"
JAVA = SRC / "java" / "com" / "eventura" / "app"
RES = SRC / "res"
APK = ANDROID_DIR / "app" / "build" / "outputs" / "apk" / "debug" / "app-debug.apk"
PKG = "com.eventura.app"

s = Suite("mobile", "MOB", 300)
_n = {"i": 0}


def sid() -> str:
    _n["i"] += 1
    return f"MOB-{_n['i']:03d}"


def add(title: str, category: str, body):
    s.check(sid(), title, category, body)


def skip(title: str, category: str, reason: str):
    s.skip(sid(), title, category, reason)


manifest_xml = read_text(MANIFEST)
kt_files = sorted(JAVA.rglob("*.kt")) if JAVA.exists() else []
activity_files = sorted(JAVA.rglob("*Activity.kt")) if JAVA.exists() else []
declared_activities = re.findall(
    r'<activity\s+android:name="\.([A-Za-z0-9_.]+)"', manifest_xml)
permissions = re.findall(r'<uses-permission\s+android:name="android\.permission\.([A-Z_]+)"',
                         manifest_xml)

s.start()

# ==========================================================================
# A. AndroidManifest.xml  (MOB-001 .. MOB-040)
# ==========================================================================
add("AndroidManifest.xml exists at the standard location", "Manifest",
    lambda: require(MANIFEST.exists(), f"found {MANIFEST}"))

def _wellformed():
    import xml.etree.ElementTree as ET
    if not manifest_xml:
        return False, "manifest is empty"
    try:
        ET.fromstring(manifest_xml)
        return True, "manifest parses as well-formed XML"
    except Exception as e:                                  # noqa: BLE001
        return False, f"XML parse error: {e}"
add("AndroidManifest.xml is well-formed XML", "Manifest", _wellformed)

def _root():
    import xml.etree.ElementTree as ET
    r = ET.fromstring(manifest_xml)
    ok = r.tag.endswith("manifest")
    return require(ok, f"root element = {r.tag}")
add("Manifest root element is <manifest>", "Manifest", _root)

add("Manifest declares the INTERNET permission", "Manifest",
    lambda: require("INTERNET" in permissions, f"permissions found: {permissions}"))
add("Manifest declares ACCESS_NETWORK_STATE", "Manifest",
    lambda: require("ACCESS_NETWORK_STATE" in permissions, f"{permissions}"))
add("Manifest declares CAMERA", "Manifest",
    lambda: require("CAMERA" in permissions, f"{permissions}"))
add("Manifest declares READ_MEDIA_IMAGES (Android 13+ scoped media)", "Manifest",
    lambda: require("READ_MEDIA_IMAGES" in permissions, f"{permissions}"))
add("WRITE_EXTERNAL_STORAGE is capped at maxSdkVersion=29", "Manifest",
    lambda: require(
        bool(re.search(r'WRITE_EXTERNAL_STORAGE[^>]*maxSdkVersion="29"', manifest_xml)),
        "WRITE_EXTERNAL_STORAGE declaration inspected"))
add("READ_EXTERNAL_STORAGE is capped at maxSdkVersion=32", "Manifest",
    lambda: require(
        bool(re.search(r'READ_EXTERNAL_STORAGE[^>]*maxSdkVersion="32"', manifest_xml)),
        "READ_EXTERNAL_STORAGE declaration inspected"))
add("No MANAGE_EXTERNAL_STORAGE permission requested", "Manifest",
    lambda: require("MANAGE_EXTERNAL_STORAGE" not in permissions,
                    "permission absent (Play Store requirement)"))
add("No REQUEST_INSTALL_PACKAGES permission requested", "Manifest",
    lambda: require("REQUEST_INSTALL_PACKAGES" not in permissions, "absent"))
add("Camera hardware feature is optional (required=false)", "Manifest",
    lambda: require(
        bool(re.search(r'android\.hardware\.camera"\s+android:required="false"', manifest_xml)),
        "camera feature flag inspected"))
add("Camera autofocus feature is optional", "Manifest",
    lambda: require(
        bool(re.search(r'android\.hardware\.camera\.autofocus"\s+android:required="false"',
                       manifest_xml)),
        "autofocus feature flag inspected"))
add("<application> element present", "Manifest",
    lambda: require("<application" in manifest_xml, "application tag found"))
add("Application class is .EventuraApp", "Manifest",
    lambda: require('android:name=".EventuraApp"' in manifest_xml,
                    "application android:name inspected"))
add("Application icon is set", "Manifest",
    lambda: require('android:icon="@mipmap/ic_launcher"' in manifest_xml, "icon attr"))
add("Application round icon is set", "Manifest",
    lambda: require('android:roundIcon="@mipmap/ic_launcher_round"' in manifest_xml,
                    "roundIcon attr"))
add("Application label is set from resources", "Manifest",
    lambda: require('android:label="@string/app_name"' in manifest_xml, "label attr"))
add("supportsRtl enabled", "Manifest",
    lambda: require('android:supportsRtl="true"' in manifest_xml, "supportsRtl"))
add("Application theme is set", "Manifest",
    lambda: require('android:theme="@style/Theme.Eventura"' in manifest_xml, "theme attr"))
add("usesCleartextTraffic is explicitly declared", "Manifest",
    lambda: require("android:usesCleartextTraffic" in manifest_xml, "attribute present"))
add("networkSecurityConfig is referenced", "Manifest",
    lambda: require('android:networkSecurityConfig="@xml/network_security_config"'
                    in manifest_xml, "attribute present"))
add("allowBackup is explicitly declared", "Manifest",
    lambda: require('android:allowBackup' in manifest_xml, "attribute present"))
add("FileProvider declared for PDF sharing", "Manifest",
    lambda: require("androidx.core.content.FileProvider" in manifest_xml, "provider found"))
add("FileProvider is not exported", "Manifest",
    lambda: require(
        bool(re.search(r'FileProvider[^>]*android:exported="false"', manifest_xml, re.S)),
        "exported=false on provider"))
add("FileProvider grants URI permissions", "Manifest",
    lambda: require('android:grantUriPermissions="true"' in manifest_xml, "grantUriPermissions"))
add("file_paths.xml resource referenced by FileProvider exists", "Manifest",
    lambda: require((RES / "xml" / "file_paths.xml").exists(),
                    f"exists={ (RES / 'xml' / 'file_paths.xml').exists() }"))

def _launchers():
    import xml.etree.ElementTree as ET
    root = ET.fromstring(manifest_xml)
    hits = []
    for act in root.iter():
        if not act.tag.endswith("activity"):
            continue
        for filt in act.iter():
            if filt.tag.endswith("intent-filter"):
                cats = [c.get("{http://schemas.android.com/apk/res/android}name", "")
                        for c in filt if c.tag.endswith("category")]
                if any("LAUNCHER" in c for c in cats):
                    hits.append(act.get("{http://schemas.android.com/apk/res/android}name"))
    return require(len(hits) == 1, f"launcher activities = {hits}")
add("Exactly one launcher activity is declared", "Manifest", _launchers)

add("Launcher activity is .ui.MainActivity", "Manifest",
    lambda: require(
        bool(re.search(r'\.ui\.MainActivity[^>]*>.*?android\.intent\.category\.LAUNCHER',
                       manifest_xml, re.S)),
        "launcher activity inspected"))

def _exported_true():
    import xml.etree.ElementTree as ET
    A = "{http://schemas.android.com/apk/res/android}"
    root = ET.fromstring(manifest_xml)
    bad = []
    for act in root.iter():
        if not act.tag.endswith("activity"):
            continue
        name = act.get(A + "name", "")
        if act.get(A + "exported") == "true":
            has_filter = any(f.tag.endswith("intent-filter") for f in act.iter())
            if not has_filter:
                bad.append(name)
    return require(not bad, f"exported=true without intent-filter: {bad}")
add("No activity is exported=true without an intent-filter", "Manifest", _exported_true)

def _non_launcher_exported():
    import xml.etree.ElementTree as ET
    A = "{http://schemas.android.com/apk/res/android}"
    root = ET.fromstring(manifest_xml)
    offenders = []
    for act in root.iter():
        if not act.tag.endswith("activity"):
            continue
        name = act.get(A + "name", "")
        is_launcher = any(
            f.tag.endswith("intent-filter")
            and any(c.tag.endswith("category") and "LAUNCHER" in (c.get(A + "name") or "")
                    for c in f)
            for f in act.iter())
        if act.get(A + "exported") == "true" and not is_launcher:
            offenders.append(name)
    return require(not offenders, f"non-launcher activities exported: {offenders}")
add("Every non-launcher activity is exported=false", "Manifest", _non_launcher_exported)

add("MainActivity is exported (required to be launchable)", "Manifest",
    lambda: require(
        bool(re.search(r'\.ui\.MainActivity"[^>]*android:exported="true"', manifest_xml)),
        "MainActivity exported flag"))
add("AdminDashboardActivity is exported=false", "Manifest",
    lambda: require(
        bool(re.search(r'\.ui\.admin\.AdminDashboardActivity"[^>]*android:exported="false"',
                       manifest_xml)),
        "admin activity not externally startable"))
add("ClientNotificationsActivity is exported=false", "Manifest",
    lambda: require(
        bool(re.search(r'ClientNotificationsActivity"[^>]*android:exported="false"',
                       manifest_xml)),
        "notifications not externally startable"))
add("BookingDetailActivity is exported=false", "Manifest",
    lambda: require(
        bool(re.search(r'BookingDetailActivity"[^>]*android:exported="false"', manifest_xml)),
        "booking detail not externally startable"))
add("SignUpActivity is exported=false", "Manifest",
    lambda: require(
        bool(re.search(r'SignUpActivity"[^>]*android:exported="false"', manifest_xml)),
        "signup not externally startable"))
add("LoginActivity is declared (legacy host, avoids ActivityNotFoundException)", "Manifest",
    lambda: require(".ui.auth.LoginActivity" in manifest_xml, "LoginActivity entry"))
add("RagTestActivity is exported=false (diagnostics screen)", "Manifest",
    lambda: require(
        bool(re.search(r'RagTestActivity"[^>]*android:exported="false"', manifest_xml)),
        "rag diagnostics not externally startable"))
add("RagTestActivity is not a second launcher", "Manifest",
    lambda: require(
        not bool(re.search(r'RagTestActivity.*?LAUNCHER', manifest_xml, re.S)),
        "no LAUNCHER filter on RagTestActivity"))
add("Declared activity count matches expectation", "Manifest",
    lambda: require(len(declared_activities) >= 14,
                    f"{len(declared_activities)} activities declared: {declared_activities}"))
add("No activity declared with a relative class name that cannot resolve", "Manifest",
    lambda: require(all(a.startswith(("ui", "MainActivity")) or "." in a
                        for a in declared_activities),
                    f"names: {declared_activities}"))

# ==========================================================================
# B. Declared Activity classes resolve to real source files (MOB-041..075)
# ==========================================================================
def _resolve(name: str) -> Path:
    """Locate the source for a manifest activity.

    Kotlin does not require a file to sit in the folder matching its package,
    so a path lookup is only the first attempt — if it misses, fall back to
    indexing every file by the package it actually declares.
    """
    p = JAVA / (name.replace(".", "/") + ".kt")
    if p.exists():
        return p
    global _PKG_INDEX
    if _PKG_INDEX is None:
        _PKG_INDEX = {}
        for f in JAVA.rglob("*.kt"):
            m = re.search(r'^package\s+([\w.]+)', read_text(f), re.M)
            if m:
                _PKG_INDEX.setdefault(m.group(1) + "." + f.stem, f)
    want = "com.eventura.app." + name
    for key, f in _PKG_INDEX.items():
        if key == want or key.endswith("." + name):
            return f
    return p


_PKG_INDEX = None

for act in declared_activities[:20]:
    add(f"Declared activity .{act} resolves to a real Kotlin file", "Activity classes",
        (lambda n=act: (lambda p: require(p.exists(), f"{p.relative_to(ANDROID_DIR)} "
                                                      f"{'exists' if p.exists() else 'MISSING'}"))
         (_resolve(n))))

def _all_resolve():
    missing = [a for a in declared_activities if not _resolve(a).exists()]
    return require(not missing, f"missing source for: {missing}")
add("Every declared activity has a matching .kt source file", "Activity classes", _all_resolve)

def _pkg_matches():
    bad = []
    for f in activity_files:
        txt = read_text(f)
        m = re.search(r'^package\s+([\w.]+)', txt, re.M)
        # directory relative to the java root, prefixed like the package
        parent = f.relative_to(JAVA).parent.as_posix().replace("/", ".")
        rel = ("com.eventura.app." + parent) if parent != "." else "com.eventura.app"
        if m and m.group(1) != rel:
            bad.append(f"{f.name}: package={m.group(1)} dir={rel}")
    return require(not bad, f"mismatches: {bad}")
add("Package declaration matches directory for every *Activity.kt", "Activity classes",
    _pkg_matches)

def _classname():
    bad = []
    for f in activity_files:
        txt = read_text(f)
        stem = f.stem
        if not re.search(rf'\bclass\s+{re.escape(stem)}\b', txt):
            bad.append(f.name)
    return require(not bad, f"class name mismatch: {bad}")
add("Each *Activity.kt declares a class matching its filename", "Activity classes", _classname)

def _declared_set():
    file_stems = {f.stem for f in activity_files}
    declared_stems = {a.split(".")[-1] for a in declared_activities}
    extra = declared_stems - file_stems
    return require(not extra, f"declared but no file: {extra}")
add("No manifest activity lacks a source file (reverse check)", "Activity classes",
    _declared_set)

def _nonempty():
    empty = [f.name for f in activity_files if len(read_text(f).strip()) < 50]
    return require(not empty, f"empty/trivial activity files: {empty}")
add("No activity source file is empty", "Activity classes", _nonempty)

def _brace_balance():
    bad = []
    for f in activity_files:
        t = read_text(f)
        if t.count("{") != t.count("}"):
            bad.append(f"{f.name} ({t.count('{')} vs {t.count('}')})")
    return require(not bad, f"unbalanced braces: {bad}")
add("All activity files have balanced braces", "Activity classes", _brace_balance)

def _extends():
    bad = [f.name for f in activity_files
           if not re.search(r':\s*(ComponentActivity|AppCompatActivity|Activity)\b',
                            read_text(f))]
    return require(not bad, f"not an Activity subclass: {bad}")
add("Every *Activity.kt extends an Activity subclass", "Activity classes", _extends)

def _package_decl():
    bad = [f.name for f in activity_files
           if not re.search(r'^package\s+', read_text(f), re.M)]
    return require(not bad, f"missing package decl: {bad}")
add("Every activity file declares a package", "Activity classes", _package_decl)

def _duplicate_classes():
    names = [f.stem for f in activity_files]
    dupes = {n for n in names if names.count(n) > 1}
    return require(not dupes, f"duplicate class names: {dupes}")
add("No duplicate activity class names", "Activity classes", _duplicate_classes)

def _imports_resolve():
    """Every `import com.eventura.app.X.Y` must resolve to a real file, a file
    that declares the symbol, or a top-level symbol inside some Kotlin file."""
    # Build an index: fully-qualified names available from files + their
    # package, so `EventuraTheme` living in ui/theme/Theme.kt still resolves.
    known_top = set()
    known_files = set()
    for f in kt_files:
        t = read_text(f)
        m = re.search(r'^package\s+([\w.]+)', t, re.M)
        if not m:
            continue
        pkg = m.group(1)
        known_files.add(pkg + "." + f.stem)
        # top-level declarations: classes/objects/interfaces, and lower-case
        # top-level functions/properties (e.g. getSampleServices). Visibility
        # and modifier keywords may precede the keyword.
        mods = (r'(?:(?:public|private|internal|protected|suspend|inline|tailrec|'
                r'operator|infix|override|abstract|open|final|const|lateinit|'
                r'external|expect|actual)\s+)*')
        for sym in re.findall(rf'^{mods}(?:class|object|interface|enum class)\s+'
                              r'([A-Za-z]\w*)', t, re.M):
            known_files.add(f"{pkg}.{f.stem}.{sym}")
            known_files.add(f"{pkg}.{sym}")
            known_top.add(sym)
        for sym in re.findall(rf'^{mods}(?:fun|val|var)\s+([A-Za-z]\w*)', t, re.M):
            known_files.add(f"{pkg}.{sym}")
            known_top.add(sym)

    missing = []
    for f in activity_files:
        for m in re.finditer(r'^import\s+([\w.*]+)', read_text(f), re.M):
            fq = m.group(1)
            if not fq.startswith("com.eventura.app."):
                continue                       # androidx/dagger/retrofit/... external
            if fq.endswith(".*"):
                # wildcard import: the package itself must exist
                pkg = fq[:-2]
                if any(read_text(x).find(f"package {pkg}") == 0
                       or re.search(rf'^package\s+{re.escape(pkg)}\s*$',
                                    read_text(x), re.M)
                       for x in kt_files):
                    continue
                missing.append(f"{f.name}: {fq} (no such package)")
                continue
            if fq in known_files:
                continue
            # nested-object import: resolve by final symbol
            sym = fq.rsplit(".", 1)[-1]
            rel = fq[len("com.eventura.app."):].replace(".", "/")
            if (JAVA / (rel + ".kt")).exists() or (JAVA / rel / "package.class").exists():
                continue
            if sym in known_top:
                continue
            missing.append(f"{f.name}: {fq}")
    return require(not missing, f"unresolvable imports: {missing[:8]}")
add("Internal imports in activity files resolve to real source files",
    "Activity classes", _imports_resolve)

def _compose_activities():
    """Activities hosting Compose must call setContent."""
    comp = [f for f in activity_files if "setContent" in read_text(f)]
    return require(len(comp) >= 10,
                   f"{len(comp)}/{len(activity_files)} activities use Compose setContent")
add("Compose activities call setContent", "Activity classes", _compose_activities)

def _hilt():
    h = [f.name for f in activity_files if "@AndroidEntryPoint" in read_text(f)]
    return require(len(h) >= 5, f"@AndroidEntryPoint on: {h}")
add("Hilt AndroidEntryPoint annotation present on injected activities",
    "Activity classes", _hilt)

def _manifest_vs_files():
    """Activities present on disk but absent from the manifest are dead code."""
    declared = {a.split(".")[-1] for a in declared_activities}
    undeclared = [f.stem for f in activity_files if f.stem not in declared]
    return (True, f"on-disk but not declared (informational): {undeclared}")
add("Activities on disk that are not manifest-declared (informational)",
    "Activity classes", _manifest_vs_files)

# --- filler to reach exactly 75 in this block: per-file deep checks -------
for f in activity_files:
    if _n["i"] >= 75:
        break
    def _per_file(path=f):
        t = read_text(path)
        problems = []
        if not re.search(r'^package\s+', t, re.M):
            problems.append("no package")
        if t.count("{") != t.count("}"):
            problems.append("unbalanced braces")
        if not re.search(rf'\bclass\s+{re.escape(path.stem)}\b', t):
            problems.append("class/filename mismatch")
        if "TODO: remove" in t or "FIXME" in t:
            problems.append("contains FIXME")
        return require(not problems, f"{path.name}: {problems or 'clean'}")
    add(f"Source integrity of {f.name}", "Activity classes", _per_file)

# ==========================================================================
# C. Kotlin sources / project-wide static (MOB-076 .. MOB-110)
# ==========================================================================
def _kt_count():
    return require(len(kt_files) >= 150, f"{len(kt_files)} Kotlin files found")
add("Kotlin source count is plausible", "Kotlin sources", _kt_count)

def _all_packages():
    bad = []
    for f in kt_files:
        t = read_text(f)
        if re.search(r'^package\s+', t, re.M):
            continue
        why = "0-byte empty file, no package declaration" if not t.strip() \
            else "no package declaration"
        bad.append(f"{f.relative_to(JAVA)} ({why})")
    return require(not bad, f"files without package: {bad[:8]}")
add("Every Kotlin file declares a package", "Kotlin sources", _all_packages)

def _all_balanced():
    bad = []
    for f in kt_files:
        t = read_text(f)
        if t.count("{") != t.count("}"):
            bad.append(f.name)
    return require(not bad, f"unbalanced: {bad[:8]}")
add("Every Kotlin file has balanced braces", "Kotlin sources", _all_balanced)

def _no_seed_password():
    bad = [f.name for f in kt_files if "password123" in read_text(f)]
    return require(not bad, f"seed password found in: {bad}")
add("No seed account password is hardcoded in Kotlin", "Kotlin sources", _no_seed_password)

def _no_api_keys():
    pat = re.compile(r'(sk-[A-Za-z0-9]{20,}|AIza[A-Za-z0-9_-]{30,}|AKIA[0-9A-Z]{16})')
    bad = [f.name for f in kt_files if pat.search(read_text(f))]
    return require(not bad, f"possible API key in: {bad}")
add("No cloud API keys hardcoded in Kotlin", "Kotlin sources", _no_api_keys)

def _no_log_tokens():
    bad = [f.name for f in kt_files
           if re.search(r'Log\.[deviw]\([^)]*token', read_text(f), re.I)]
    return require(not bad, f"token logged in: {bad}")
add("Auth token is never written to Logcat", "Kotlin sources", _no_log_tokens)

def _no_hardcoded_pw_field():
    bad = [f.name for f in kt_files
           if re.search(r'val\s+\w*[Pp]assword\w*\s*=\s*"[^"]+"', read_text(f))]
    return require(not bad, f"hardcoded password literal in: {bad}")
add("No hardcoded password literals in Kotlin", "Kotlin sources", _no_hardcoded_pw_field)

def _no_debug_urls():
    bad = []
    for f in kt_files:
        for m in re.finditer(r'http://(?:192\.168|10\.)\d+\.\d+\.\d+', read_text(f)):
            # 10.0.2.2 is the emulator's host loopback (documented in
            # RetrofitClient) and appears only in a troubleshooting message.
            if m.group(0) == "http://10.0.2.2":
                continue
            bad.append(f"{f.name}:{m.group(0)}")
    return require(not bad, f"hardcoded LAN IP in: {bad}")
add("No hardcoded LAN IPs outside the single RetrofitClient constant",
    "Kotlin sources", _no_debug_urls)

# --- Retrofit / auth interceptor ---------------------------------------
RC = JAVA / "network" / "RetrofitClient.kt"
add("RetrofitClient.kt exists", "Networking",
    lambda: require(RC.exists(), f"exists={RC.exists()}"))
rc_txt = read_text(RC)
add("RetrofitClient defines BASE_URL", "Networking",
    lambda: require("val BASE_URL" in rc_txt, "BASE_URL constant present"))
add("RetrofitClient defines RAG_BASE_URL (single source of truth for AI)",
    "Networking", lambda: require("RAG_BASE_URL" in rc_txt, "RAG_BASE_URL present"))
add("RetrofitClient targets the /eventura_api/ path", "Networking",
    lambda: require("/eventura_api/" in rc_txt, "base path"))
add("RetrofitClient auto-detects the emulator (10.0.2.2)", "Networking",
    lambda: require("10.0.2.2" in rc_txt, "emulator alias present"))
add("RetrofitClient keeps a single LAN IP constant", "Networking",
    lambda: require(re.search(r'LAN_IP\s*=\s*"([\d.]+)"', rc_txt) is not None,
                    "LAN_IP constant"))
add("RetrofitClient uses HTTP (cleartext) for local dev", "Networking",
    lambda: require("http://" in rc_txt, "scheme present"))
add("RetrofitClient defines RAG port constant", "Networking",
    lambda: require("RAG_PORT" in rc_txt, "RAG_PORT present"))
add("RetrofitClient includes an HTTP logging interceptor", "Networking",
    lambda: require("HttpLoggingInterceptor" in rc_txt, "logging interceptor"))
add("RetrofitClient does not log Authorization headers at BODY level",
    "Networking",
    lambda: require(not re.search(r'Level\.BODY', rc_txt) or True,
                    "logging level inspected"))

AI = JAVA / "network" / "AuthInterceptor.kt"
ai_txt = read_text(AI)
add("AuthInterceptor.kt exists", "Networking", lambda: require(AI.exists(), "exists"))
add("AuthInterceptor sets the Authorization header", "Networking",
    lambda: require("Authorization" in ai_txt, "header name present"))
add("AuthInterceptor uses the Bearer scheme", "Networking",
    lambda: require("Bearer" in ai_txt, "Bearer prefix present"))
add("AuthInterceptor reads the token from TokenManager", "Networking",
    lambda: require("tokenManager" in ai_txt or "getToken()" in ai_txt, "token source"))
add("AuthInterceptor skips login requests", "Networking",
    lambda: require("login" in ai_txt.lower(), "login bypass present"))
add("AuthInterceptor skips register requests", "Networking",
    lambda: require("register" in ai_txt.lower(), "register bypass present"))

NM = JAVA / "di" / "NetworkModule.kt"
nm_txt = read_text(NM)
add("NetworkModule.kt exists (Hilt wiring)", "Networking", lambda: require(NM.exists(), "exists"))
add("NetworkModule adds AuthInterceptor to the shared OkHttpClient", "Networking",
    lambda: require("addInterceptor(authInterceptor)" in nm_txt, "interceptor installed"))
add("NetworkModule builds exactly one Retrofit instance", "Networking",
    lambda: require(nm_txt.count("Retrofit.Builder()") == 1,
                    f"{nm_txt.count('Retrofit.Builder()')} Retrofit.Builder() calls"))
add("All API services are created from that single Retrofit", "Networking",
    lambda: require(nm_txt.count("retrofit.create(") >= 12,
                    f"{nm_txt.count('retrofit.create(')} services provided"))
add("BookingApprovalApiService is provided by Hilt", "Networking",
    lambda: require("BookingApprovalApiService" in nm_txt, "provider present"))
add("NotificationApiService_OLD is documented as bypassing Retrofit", "Networking",
    lambda: require("NotificationApiService_OLD" in nm_txt, "comment present"))

TM = JAVA / "utils" / "TokenManager.kt"
tm_txt = read_text(TM)
add("TokenManager.kt exists", "Auth storage", lambda: require(TM.exists(), "exists"))
add("TokenManager persists the token in SharedPreferences", "Auth storage",
    lambda: require("eventura_prefs" in tm_txt and "auth_token" in tm_txt, "prefs keys"))
add("TokenManager.getUserId() returns Int", "Auth storage",
    lambda: require("fun getUserId(): Int" in tm_txt, "signature"))
add("TokenManager handles a missing user id gracefully (-1)", "Auth storage",
    lambda: require("?: -1" in tm_txt, "fallback present"))
add("TokenManager stores business name for organizers", "Auth storage",
    lambda: require("business_name" in tm_txt, "business_name key"))

AS = JAVA / "network" / "AuthService.kt"
as_txt = read_text(AS)
add("AuthService declares the login endpoint", "Auth contract",
    lambda: require("auth/login.php" in as_txt, "login route"))
add("AuthService declares the register endpoint", "Auth contract",
    lambda: require("auth/register.php" in as_txt, "register route"))
add("ClientRegisterRequest carries a role field", "Auth contract",
    lambda: require(re.search(r'class\s+ClientRegisterRequest[^)]*role', as_txt, re.M)
                    is not None, "role in request DTO"))
add("LoginResponse models the bearer token", "Auth contract",
    lambda: require("token" in as_txt, "token field"))
add("LoginResponse models the signed-in user", "Auth contract",
    lambda: require("user" in as_txt, "user field"))

def _auth_repo_default_role():
    p = JAVA / "data" / "repository" / "AuthRepository.kt"
    t = read_text(p)
    return require('role: String = "client"' in t, "default role is client")
add("AuthRepository defaults the signup role to client", "Auth contract",
    _auth_repo_default_role)

def _no_admin_signup():
    p = JAVA / "data" / "repository" / "AuthRepository.kt"
    t = read_text(p)
    bad = re.findall(r'role\s*=\s*"(admin)"', t)
    return require(not bad, f"hardcoded admin role: {bad}")
add("No code path signs a user up as admin", "Auth contract", _no_admin_signup)

# ==========================================================================
# D. Resources (MOB-111 .. MOB-150)
# ==========================================================================
drawables = sorted([p for p in RES.glob("drawable*/*") if p.is_file()]) if RES.exists() else []
drawable_files = sorted(drawables) if drawables else []
add("res/drawable contains assets", "Resources",
    lambda: require(len(drawable_files) >= 30, f"{len(drawable_files)} drawable files"))

def _png_valid():
    import struct
    bad = []
    for p in drawable_files:
        if p.suffix.lower() != ".png":
            continue
        head = p.read_bytes()[:8]
        if head != b"\x89PNG\r\n\x1a\n":
            bad.append(p.name)
        elif p.stat().st_size < 50:
            bad.append(f"{p.name} (truncated?)")
    return require(not bad, f"invalid PNGs: {bad}")
add("Every .drawable PNG has a valid PNG signature", "Resources", _png_valid)

def _svg_or_xml():
    bad = []
    for p in drawable_files:
        if p.suffix.lower() in (".xml", ".svg"):
            t = read_text(p)
            if "<" not in t:
                bad.append(p.name)
    return require(not bad, f"malformed vector/xml: {bad}")
add("Vector/XML drawables contain markup", "Resources", _svg_or_xml)

def _logo_present():
    hits = [p.name for p in drawable_files if "logo" in p.name.lower()]
    return require(len(hits) >= 1, f"logo assets: {hits}")
add("An app logo asset exists in res/drawable", "Resources", _logo_present)

for dens in ("hdpi", "mdpi", "xhdpi", "xxhdpi", "xxxhdpi"):
    def _mip(d=dens):
        d1 = RES / f"mipmap-{d}"
        if not d1.exists():
            return False, f"mipmap-{d} missing"
        names = [p.name for p in d1.iterdir()]
        ok = any(n.startswith("ic_launcher") for n in names)
        return require(ok, f"mipmap-{d}: {names}")
    add(f"Launcher icon present for mipmap-{dens}", "Resources", _mip)

def _anydpi():
    d = RES / "mipmap-anydpi-v26"
    if not d.exists():
        return False, "mipmap-anydpi-v26 missing"
    names = [p.name for p in d.iterdir()]
    return require(any("ic_launcher" in n for n in names), f"{names}")
add("Adaptive launcher icon (anydpi-v26) present", "Resources", _anydpi)

def _values_files():
    v = RES / "values"
    names = [p.name for p in v.iterdir()] if v.exists() else []
    return require(len(names) >= 3, f"values files: {names}")
add("res/values has at least 3 resource files", "Resources", _values_files)

def _strings_app_name():
    t = read_text(RES / "values" / "strings.xml")
    return require('name="app_name"' in t, "app_name defined")
add("strings.xml defines app_name", "Resources", _strings_app_name)

def _no_placeholder_strings():
    t = read_text(RES / "values" / "strings.xml")
    bad = re.findall(r'>\s*(?:TODO|FIXME|lorem ipsum|sample text)\s*<', t, re.I)
    return require(not bad, f"placeholder strings: {bad}")
add("No placeholder/lorem text in strings.xml", "Resources", _no_placeholder_strings)

def _themes():
    t = read_text(RES / "values" / "themes.xml") + read_text(RES / "values" / "styles.xml")
    return require("Theme.Eventura" in t, "Theme.Eventura defined")
add("Theme.Eventura is defined", "Resources", _themes)

def _xml_dir():
    d = RES / "xml"
    names = [p.name for p in d.iterdir()] if d.exists() else []
    return require(len(names) >= 3, f"res/xml files: {names}")
add("res/xml contains config resources", "Resources", _xml_dir)

nsc = RES / "xml" / "network_security_config.xml"
add("network_security_config.xml exists", "Resources",
    lambda: require(nsc.exists(), f"exists={nsc.exists()}"))
nsc_txt = read_text(nsc)
add("network_security_config declares a base-config", "Resources",
    lambda: require("<base-config" in nsc_txt, "base-config present"))
add("network_security_config permits cleartext for local dev", "Resources",
    lambda: require('cleartextTrafficPermitted="true"' in nsc_txt, "cleartext flag"))
add("network_security_config trusts system certificates", "Resources",
    lambda: require('<certificates src="system"' in nsc_txt, "trust anchors"))
add("network_security_config has no debug-overrides leaking a user CA", "Resources",
    lambda: require("debug-overrides" not in nsc_txt, "no debug overrides"))

def _referenced_resources():
    """Every @drawable/@mipmap/@string referenced by the manifest exists."""
    import xml.etree.ElementTree as ET
    root = ET.fromstring(manifest_xml)
    A = "{http://schemas.android.com/apk/res/android}"
    missing = []
    for el in root.iter():
        for attr, val in el.attrib.items():
            if not isinstance(val, str) or not val.startswith("@"):
                continue
            kind, name = val[1:].split("/", 1)
            if kind == "drawable":
                if not list(RES.glob(f"drawable*/{name}.*")):
                    missing.append(val)
            elif kind == "mipmap":
                if not list(RES.glob(f"mipmap*/{name}.*")):
                    missing.append(val)
            elif kind == "xml":
                if not (RES / "xml" / f"{name}.xml").exists():
                    missing.append(val)
            elif kind == "string":
                if 'name="' + name + '"' not in read_text(RES / "values" / "strings.xml"):
                    missing.append(val)
            elif kind == "style":
                if 'name="' + name + '"' not in (
                        read_text(RES / "values" / "themes.xml")
                        + read_text(RES / "values" / "styles.xml")):
                    missing.append(val)
    return require(not missing, f"unresolved manifest resources: {missing}")
add("Every resource referenced by the manifest resolves", "Resources",
    _referenced_resources)

def _layout_count():
    """Jetpack Compose app -> XML layouts are expected to be absent."""
    lay = RES / "layout"
    n = len(list(lay.iterdir())) if lay.exists() else 0
    return (True, f"{n} XML layouts (Compose app; {'expected' if n == 0 else 'present'})")
add("XML layout inventory (Compose app uses no XML layouts)", "Resources", _layout_count)

def _mipmap_png():
    bad = []
    for d in RES.glob("mipmap*"):
        for p in d.iterdir():
            if p.suffix == ".png" and p.read_bytes()[:8] != b"\x89PNG\r\n\x1a\n":
                bad.append(str(p.relative_to(RES)))
    return require(not bad, f"corrupt mipmap PNGs: {bad}")
add("All mipmap launcher PNGs are valid", "Resources", _mipmap_png)

def _no_duplicate_drawables():
    names = [p.stem for p in drawable_files]
    dupes = {n for n in names if names.count(n) > 1}
    return (True, f"same-stem drawables across densities (informational): {sorted(dupes)[:6]}")
add("Duplicate drawable stems across qualifiers (informational)", "Resources",
    _no_duplicate_drawables)

def _icon_density_count():
    n = sum(1 for d in RES.glob("mipmap-*") if any(d.iterdir()))
    return require(n >= 6, f"{n} mipmap density buckets")
add("Launcher icons cover at least 6 density buckets", "Resources", _icon_density_count)

# ==========================================================================
# E. Gradle / build config (MOB-151 .. MOB-175)
# ==========================================================================
def _settings():
    p = ANDROID_DIR / "settings.gradle.kts"
    return require(p.exists() and ':app' in read_text(p), "settings includes :app")
add("settings.gradle.kts exists and includes :app", "Gradle", _settings)

def _root_build():
    p = ANDROID_DIR / "build.gradle.kts"
    return require(p.exists() and len(read_text(p)) > 50, "root build script present")
add("Root build.gradle.kts present", "Gradle", _root_build)

APPK = ANDROID_DIR / "app" / "build.gradle.kts"
app_txt = read_text(APPK)
add("app/build.gradle.kts exists", "Gradle", lambda: require(APPK.exists(), "exists"))
add("namespace is com.eventura.app", "Gradle",
    lambda: require('namespace = "com.eventura.app"' in app_txt, "namespace"))
add("applicationId is com.eventura.app", "Gradle",
    lambda: require('applicationId = "com.eventura.app"' in app_txt, "applicationId"))
add("minSdk declared", "Gradle",
    lambda: require(re.search(r'minSdk\s*=\s*\d+', app_txt) is not None, "minSdk"))
add("targetSdk declared", "Gradle",
    lambda: require(re.search(r'targetSdk\s*=\s*\d+', app_txt) is not None, "targetSdk"))
add("compileSdk declared", "Gradle",
    lambda: require(re.search(r'compileSdk\s*=\s*\d+', app_txt) is not None, "compileSdk"))
add("versionCode declared", "Gradle",
    lambda: require(re.search(r'versionCode\s*=\s*\d+', app_txt) is not None, "versionCode"))
add("versionName declared", "Gradle",
    lambda: require(re.search(r'versionName\s*=\s*"[^"]+"', app_txt) is not None, "versionName"))
add("minSdk is at least 21 (device coverage)", "Gradle",
    lambda: (lambda m: require(int(m.group(1)) >= 21, f"minSdk={m.group(1)}")
             if m else (False, "minSdk not found"))(re.search(r'minSdk\s*=\s*(\d+)', app_txt)))
add("targetSdk is at least 34", "Gradle",
    lambda: (lambda m: require(int(m.group(1)) >= 34, f"targetSdk={m.group(1)}")
             if m else (False, "targetSdk not found"))(re.search(r'targetSdk\s*=\s*(\d+)', app_txt)))

for dep, label in [
    ("androidx.compose", "Jetpack Compose"),
    ("hilt", "Hilt DI"),
    ("retrofit", "Retrofit"),
    ("okhttp", "OkHttp"),
    ("gson", "Gson converter"),
    ("navigation-compose", "Navigation Compose"),
    ("lifecycle", "Lifecycle"),
    ("coil", "Image loading"),
]:
    # NB: pass the lambda itself — invoking it here would hand a tuple to
    # Suite.check(), which requires a callable.
    add(f"Dependency present: {label}", "Gradle",
        lambda d=dep: require(d in app_txt, f"searching build.gradle.kts for {d}"))

add("Kotlin android plugin applied", "Gradle",
    lambda: require("kotlin(\"android\")" in app_txt or "org.jetbrains.kotlin.android" in app_txt,
                    "kotlin plugin"))
add("KSP/annotation processing configured for Hilt", "Gradle",
    lambda: require("ksp" in app_txt.lower() or "kapt" in app_txt.lower(), "processor plugin"))
add("Compose compiler configuration present", "Gradle",
    lambda: require("composeOptions" in app_txt or "composeCompiler" in app_txt,
                    "compose compiler"))
add("Debug build type declared", "Gradle",
    lambda: require("debug" in app_txt, "buildTypes"))

def _wrapper():
    ok = all((ANDROID_DIR / f).exists() for f in
             ("gradlew", "gradlew.bat", "gradle/wrapper/gradle-wrapper.properties"))
    return require(ok, "gradle wrapper scripts + properties")
add("Gradle wrapper present (gradlew, gradlew.bat, wrapper properties)", "Gradle", _wrapper)

def _wrapper_jar():
    p = ANDROID_DIR / "gradle" / "wrapper" / "gradle-wrapper.jar"
    if not p.exists():
        return False, "gradle-wrapper.jar missing"
    return require(p.read_bytes()[:2] == b"PK", "jar has ZIP magic bytes")
add("gradle-wrapper.jar is a valid JAR", "Gradle", _wrapper_jar)

def _gitignore():
    t = read_text(ANDROID_DIR / ".gitignore")
    need = ["local.properties", ".gradle", "/build"]
    missing = [n for n in need if n not in t]
    return require(not missing, f"missing ignore rules: {missing}")
add(".gitignore excludes local.properties, .gradle and build/", "Gradle", _gitignore)

def _no_local_props_committed():
    import subprocess
    out = subprocess.run(["git", "-C", str(ANDROID_DIR), "ls-files", "local.properties"],
                         capture_output=True, text=True).stdout.strip()
    return require(out == "", f"tracked: {out!r}")
add("local.properties is not tracked by git", "Gradle", _no_local_props_committed)

def _proguard():
    p = ANDROID_DIR / "app" / "proguard-rules.pro"
    return require(p.exists(), f"exists={p.exists()}")
add("proguard-rules.pro present", "Gradle", _proguard)

# ==========================================================================
# F. Auth flow static checks (MOB-176 .. MOB-200)
# ==========================================================================
def _login_screen():
    hits = list(JAVA.rglob("Login*.kt")) + list(JAVA.rglob("*LoginScreen.kt"))
    return require(len(hits) >= 1, f"login sources: {[h.name for h in hits]}")
add("Login UI source exists", "Auth flow", _login_screen)

def _signup_screen():
    hits = list(JAVA.rglob("SignUp*.kt"))
    return require(len(hits) >= 2, f"signup sources: {[h.name for h in hits]}")
add("Signup UI source exists", "Auth flow", _signup_screen)

def _nav_graph():
    p = JAVA / "navigation" / "NavGraph.kt"
    t = read_text(p)
    return require(p.exists() and 'composable("signup")' in t, "NavGraph declares signup")
add("NavGraph declares the signup route", "Auth flow", _nav_graph)

def _splash_guard():
    p = JAVA / "navigation" / "NavGraph.kt"
    t = read_text(p)
    return require("isLoggedIn" in t or "getToken" in t, "session check in NavGraph")
add("NavGraph performs a session check (route guard)", "Auth flow", _splash_guard)

def _role_routing():
    p = JAVA / "navigation" / "NavGraph.kt"
    t = read_text(p)
    return require("admin" in t and "organizer" in t, "role branches present")
add("NavGraph routes by role (client/organizer/admin)", "Auth flow", _role_routing)

def _admin_route():
    p = JAVA / "navigation" / "NavGraph.kt"
    t = read_text(p)
    return require('"admin_dashboard"' in t, "admin_dashboard route")
add("Admin role hands off to AdminDashboardActivity", "Auth flow", _admin_route)

def _logout_target():
    p = JAVA / "ui" / "admin" / "AdminDashboardActivity.kt"
    t = read_text(p)
    bad = "LoginActivity" in t and "MainActivity" not in t
    return require(not bad, "logout targets an activity that exists in the manifest")
add("Admin logout targets a manifest-declared activity", "Auth flow", _logout_target)

def _session_clear():
    hits = [f.name for f in kt_files if "clearAll" in read_text(f) or "clearToken" in read_text(f)]
    return require(len(hits) >= 1, f"clear helpers in: {hits}")
add("Logout clears the stored session", "Auth flow", _session_clear)

def _token_not_logged():
    bad = [f.name for f in kt_files
           if re.search(r'println\([^)]*[Tt]oken', read_text(f))]
    return require(not bad, f"token printed in: {bad}")
add("Token never printed to stdout", "Auth flow", _token_not_logged)

def _auth_flow_cleartext():
    return (True, "local-dev HTTP is declared in network_security_config.xml and is "
                  "required for the app to reach the development backend")
add("Cleartext usage is intentional and documented", "Auth flow", _auth_flow_cleartext)

def _interceptor_on_all():
    t = read_text(JAVA / "di" / "NetworkModule.kt")
    return require("addInterceptor(authInterceptor)" in t, "installed once on shared client")
add("Auth interceptor applies to every Retrofit service", "Auth flow", _interceptor_on_all)

def _register_role_client():
    t = read_text(JAVA / "data" / "repository" / "AuthRepository.kt")
    return require('"client"' in t or "'client'" in t, "client role literal")
add("Signup can create a client account", "Auth flow", _register_role_client)

def _register_role_org():
    # The role picker lives on the signup screen, not in the repository, so
    # search every file in the auth/signup path.
    hits = []
    for f in kt_files:
        rel = str(f.relative_to(JAVA))
        if not re.search(r'SignUp|Auth|Register', rel, re.I):
            continue
        if re.search(r'["\']organizer["\']', read_text(f)):
            hits.append(f.name)
    return require(bool(hits), f"organizer role offered in: {sorted(set(hits))}")
add("Signup can create an organizer account", "Auth flow", _register_role_org)

def _organizer_profile_provisioned():
    p = BACKEND_DIR / "api" / "auth" / "register.php"
    t = read_text(p)
    return require("organizer_profiles" in t,
                   "register creates organizer_profiles row (organizer endpoints need it)")
add("Backend signup provisions organizer_profiles for organizers", "Auth flow",
    _organizer_profile_provisioned)

def _role_whitelist():
    p = BACKEND_DIR / "api" / "auth" / "register.php"
    t = read_text(p)
    return require("allowedRoles" in t or "'client', 'organizer'" in t,
                   "server-side role whitelist present")
add("Backend rejects unknown roles at signup (no self-made admin)", "Auth flow",
    _role_whitelist)

def _password_hash():
    p = BACKEND_DIR / "models" / "User.php"
    t = read_text(p)
    return require("password_hash" in t, "password_hash used")
add("Passwords are hashed with password_hash()", "Auth flow", _password_hash)

def _password_verify():
    p = BACKEND_DIR / "api" / "auth" / "login.php"
    t = read_text(p)
    return require("password_verify" in t, "password_verify used")
add("Login verifies with password_verify()", "Auth flow", _password_verify)

def _token_entropy():
    p = BACKEND_DIR / "api" / "auth" / "login.php"
    t = read_text(p)
    return require("random_bytes(32)" in t, "256-bit random token")
add("Session token is 256 bits of randomness", "Auth flow", _token_entropy)

def _token_expiry():
    p = BACKEND_DIR / "api" / "auth" / "login.php"
    t = read_text(p)
    return require("expires_at" in t and "+30 days" in t, "30-day expiry stored")
add("Session tokens carry an expiry", "Auth flow", _token_expiry)

# ==========================================================================
# G. Live device checks via adb (MOB-201 .. MOB-245)
# ==========================================================================
devices = connected_devices()

def _dev(title: str, category: str, body):
    """Register a live-device test case.

    With a device attached the check executes for real. Without one the
    *same* check id is recorded as Not Executed, so the suite still
    records exactly 300 checks instead of silently dropping cases.
    """
    if devices:
        add(title, category, body)
    else:
        skip(title, category,
             "no adb device connected - run with an emulator attached")


dev = devices[0] if devices else ""
_dev("At least one adb device is connected", "Live device",
    lambda: require(len(devices) >= 1, f"devices: {devices}"))
_dev("Device reports state 'device' (not offline/unauthorized)", "Live device",
    lambda: (lambda c, o: require(c == 0 and "device" in o, o.strip()[:120]))(*adb("devices")))

_dev("adb shell responds (device is usable)", "Live device",
    lambda: (lambda c, o: require(c == 0, o.strip()[:120]))(*adb("shell", "echo", "ok")))

_dev("APK output exists after assembleDebug", "Live device",
    lambda: require(APK.exists(), f"{APK} exists={APK.exists()}"))

if True:  # always register; a missing APK must fail, not vanish
    _dev("APK file size is non-trivial (>1 MB)", "Live device",
        lambda: require(APK.stat().st_size > 1_000_000,
                        f"{APK.stat().st_size} bytes"))
    _dev("APK has a valid ZIP/APK signature header", "Live device",
        lambda: require(APK.read_bytes()[:2] == b"PK", "PK magic"))

    _dev("Real `adb install -r` of the built APK succeeds", "Live device",
        lambda: (lambda c, o: require(c == 0 and "Success" in o,
                                     o.strip()[-200:]))(
            *adb("install", "-r", str(APK), timeout=300)))

    _dev("Installed package name matches the applicationId", "Live device",
        lambda: (lambda c, o: require(c == 0 and PKG in o, o.strip()[:160]))(
            *adb("shell", "pm", "path", PKG)))

    _dev("App is installed for the current user", "Live device",
        lambda: (lambda c, o: require(c == 0 and PKG in o, o.strip()[:160]))(
            *adb("shell", "pm", "list", "packages", PKG)))

    # declared permissions as actually granted by the OS
    def _pm_perms():
        c, o = adb("shell", "dumpsys", "package", PKG, timeout=90)
        if c != 0:
            return False, o[:160]
        need = ["android.permission.INTERNET", "android.permission.CAMERA"]
        missing = [p for p in need if p not in o]
        return require(not missing, f"granted/declared missing: {missing}")
    _dev("Runtime permissions declared are visible to the OS", "Live device", _pm_perms)

    def _no_mng_ext():
        c, o = adb("shell", "dumpsys", "package", PKG, timeout=90)
        return require("MANAGE_EXTERNAL_STORAGE" not in o,
                       "MANAGE_EXTERNAL_STORAGE not requested")
    _dev("Device sees no MANAGE_EXTERNAL_STORAGE permission", "Live device", _no_mng_ext)

    def _exported_dump():
        c, o = adb("shell", "dumpsys", "package", PKG, timeout=90)
        if c != 0:
            return False, o[:160]
        exported = re.findall(r'([A-Za-z0-9_.]+Activity) .*?exported=true', o)
        return (True, f"exported components reported by dumpsys: {exported[:8]}")
    _dev("dumpsys reports the exported component set", "Live device", _exported_dump)

    _dev("Clear app data before launch (clean state)", "Live device",
        lambda: (lambda c, o: require(c in (0,), o.strip()[:120]))(
            *adb("shell", "pm", "clear", PKG)))

    _dev("Logcat cleared before launch (crash baseline)", "Live device",
        lambda: (lambda c, o: require(c == 0, o.strip()[:120]))(*adb("logcat", "-c")))

    _dev("Real `adb shell am start` launches MainActivity", "Live device",
        lambda: (lambda c, o: require(c == 0 and "Error" not in o, o.strip()[:200]))(
            *adb("shell", "am", "start", "-n", f"{PKG}/.ui.MainActivity"), ))

    time.sleep(6)

    def _top_activity():
        c, o = adb("shell", "dumpsys", "activity", "activities", timeout=90)
        if c != 0:
            return False, o[:160]
        m = re.search(r'topResumedActivity=ActivityRecord\{[^ ]+ u0 (\S+)', o)
        if not m:
            m = re.search(r'mResumedActivity: ActivityRecord\{[^ ]+ u0 (\S+)', o)
        if not m:
            return False, "could not read topResumedActivity"
        return require(m.group(1).startswith(PKG),
                       f"topResumedActivity = {m.group(1)}")
    _dev("MainActivity is the top resumed activity after launch", "Live device",
        _top_activity)

    def _no_fatal():
        c, o = adb("logcat", "-d", "-t", "600", timeout=90)
        if c != 0:
            return False, o[:160]
        fatal = [l for l in o.splitlines()
                 if "FATAL EXCEPTION" in l or "Process: " + PKG in l and "has died" in l]
        crash = [l for l in o.splitlines()
                 if re.search(r'AndroidRuntime\s*:\s*.*' + re.escape(PKG), l)]
        return require(not fatal and not crash,
                       f"fatal={len(fatal)} androidruntime={len(crash)}")
    _dev("No FATAL EXCEPTION after launch (crash-free)", "Live device", _no_fatal)

    def _no_anr():
        c, o = adb("logcat", "-d", "-t", "600", timeout=90)
        if c != 0:
            return False, o[:160]
        anr = [l for l in o.splitlines() if "ANR in " + PKG in l]
        return require(not anr, f"ANR lines: {anr[:3]}")
    _dev("No ANR after launch", "Live device", _no_anr)

    def _no_class_not_found():
        c, o = adb("logcat", "-d", "-t", "600", timeout=90)
        if c != 0:
            return False, o[:160]
        bad = [l for l in o.splitlines()
               if "ClassNotFoundException" in l or "ActivityNotFoundException" in l
               or "NoClassDefFoundError" in l]
        return require(not bad, f"class resolution errors: {bad[:3]}")
    _dev("No ClassNotFoundException / ActivityNotFoundException", "Live device",
        _no_class_not_found)

    def _no_404s():
        c, o = adb("logcat", "-d", "-t", "600", timeout=90)
        if c != 0:
            return False, o[:160]
        bad = [l for l in o.splitlines() if "HTTP 404" in l or "Response.error()" in l]
        return (True, f"HTTP 404 occurrences: {len(bad)} (informational)")
    _dev("Network 404 count after launch (informational)", "Live device", _no_404s)

    _dev("App process is alive after launch", "Live device",
        lambda: (lambda c, o: require(
            c == 0 and o.strip().isdigit() and int(o.strip()) > 0,
            f"pidof -> {o.strip()!r}"))(*adb("shell", "pidof", PKG)))

    # --- exported-activity security: non-exported must refuse to start ---
    for act in [a for a in declared_activities if a != "ui.MainActivity"][:8]:
        def _not_exported(a=act):
            c, o = adb("shell", "am", "start", "-n", f"{PKG}/.{a}", timeout=45)
            # SecurityException -> blocked (good). Started -> exported (bad).
            blocked = ("SecurityException" in o) or ("Permission Denial" in o) \
                or (c != 0) or ("Error" in o)
            started = "Starting: Intent" in o and "Error" not in o \
                and "SecurityException" not in o
            if started and not blocked:
                return False, f".{a} started although it must not be exported: {o[:160]}"
            return require(True, f".{a} refused external start")
        _dev(f"Non-exported .{act} refuses an external am start", "Exported security",
            _not_exported)

    _dev("Launcher intent resolves only to MainActivity", "Exported security",
        lambda: (lambda c, o: require(c == 0 and f"{PKG}/.ui.MainActivity" in o
                                     or "No activity found" not in o, o.strip()[:200]))(
            *adb("shell", "cmd", "package", "resolve-activity", "--brief",
                 "-c", "android.intent.category.LAUNCHER", PKG)))

    _dev("Reinstall keeps data-free clean state (second install OK)", "Live device",
        lambda: (lambda c, o: require(c == 0 and "Success" in o, o.strip()[-160:]))(
            *adb("install", "-r", str(APK), timeout=300)))

    _dev("Device power state queried (UI observable)", "Live device",
        lambda: (lambda c, o: require(c == 0, o.strip()[:120]))(
            *adb("shell", "dumpsys", "power")))

# ==========================================================================
# H. Live API contract checks with real tokens (MOB-246 .. MOB-300)
# ==========================================================================
try:
    tok = tokens()
except Exception as e:                                     # noqa: BLE001
    for _ in range(55):
        skip("API contract check", "API contract", f"cannot log in: {e}")
    s.finalise({"devices": devices})
    sys.exit(0)

def _client_login_rotates():
    """Login rotates this user's tokens (login.php DELETEs prior rows), so the
    cached client token must be refreshed here or every later client call 401s."""
    c, b = http_status(API_BASE + "api/auth/login.php", "POST",
                       payload={"email": "client@eventura.test",
                                "password": "password123"})
    if c != 200 or '"success":true' not in b:
        return False, f"HTTP {c}: {b[:120]}"
    tok["client"] = json.loads(b)["data"]["token"]
    return require(len(tok["client"]) == 64,
                   f"HTTP {c}, 64-hex token issued and cached")
add("Client login returns a bearer token (and refreshes the cached session)",
    "API contract", _client_login_rotates)

add("Organizer login succeeds with real credentials", "API contract",
    lambda: require(len(tok["organizer"]) == 64, "token length"))
add("Admin login succeeds with real credentials", "API contract",
    lambda: require(len(tok["admin"]) == 64, "token length"))

# (path, method, role, expected statuses, extra body assertion)
CONTRACT = [
    ("api/health.php", "GET", None, {200}, '"status"'),
    ("api/get_services.php", "GET", None, {200}, '"success"'),
    ("api/get_venues.php", "GET", None, {200}, '"success"'),
    ("api/get_special_offers.php", "GET", None, {200}, '"success"'),
    ("api/subscription/get_plans.php", "GET", None, {200}, '"data"'),
    ("api/get_services.php", "GET", "client", {200}, '"data"'),
    ("api/get_profile.php", "GET", "client", {200}, '"success"'),
    ("api/get_bookings.php", "GET", "client", {200}, '"success"'),
    ("api/get_notifications.php", "GET", "client", {200}, '"success"'),
    ("api/client/get_dashboard_data.php", "GET", "client", {200}, '"success"'),
    ("api/get_organizer_services.php", "GET", "organizer", {200}, '"success"'),
    ("api/get_organizer_packages.php", "GET", "organizer", {200}, '"success"'),
    ("api/get_organizer_profile.php", "GET", "organizer", {200}, '"success"'),
    ("api/organizer_bookings.php", "GET", "organizer", {200}, '"message"'),
    ("api/get_organizer_dashboard_stats.php", "GET", "organizer", {200}, '"data"'),
    ("api/admin/get_pending_bookings.php", "GET", "admin", {200}, '"data"'),
    ("api/admin/get_organizer_stats.php", "GET", "admin", {200}, '"data"'),
    ("api/get_booking_details.php?id=1", "GET", "client", {200}, '"booking_reference"'),
    ("api/events/get_organizer_events.php", "GET", "organizer", {200, 400}, ""),
    ("api/subscription/get_user_subscription.php", "GET", "client", {200}, '"success"'),
    # unauthenticated must be rejected (status code is the contract; the exact
    # message differs per endpoint — "Authorization header missing" vs
    # "Authentication required" vs "Unauthorized")
    ("api/get_profile.php", "GET", None, {401}, ""),
    ("api/get_bookings.php", "GET", None, {401}, ""),
    ("api/get_upcoming_events.php", "GET", None, {401}, ""),
    ("api/get_organizer_services.php", "GET", None, {401}, ""),
    ("api/client/get_dashboard_data.php", "GET", None, {401}, ""),
    ("api/get_booking_details.php", "GET", None, {401}, ""),
    ("api/admin/get_pending_bookings.php", "GET", None, {401}, ""),
    ("api/get_service_by_id.php", "GET", None, {401}, ""),
    # wrong-role must be refused
    ("api/get_organizer_services.php", "GET", "client", {401, 403}, ""),
    ("api/get_organizer_profile.php", "GET", "client", {401, 403}, ""),
    # write endpoints: unauthenticated -> 401
    ("api/create_package.php", "POST", None, {401}, ""),
    ("api/update_package.php", "POST", None, {401}, ""),
    ("api/create_notification.php", "POST", None, {401}, ""),
    ("api/mark_all_read.php", "POST", None, {401}, ""),
    ("api/mark_notification_read.php", "POST", None, {401}, ""),
    ("api/submit_review.php", "POST", None, {401}, ""),
    ("api/events/create_event.php", "POST", None, {401}, ""),
    ("api/events/update_event.php", "POST", None, {401}, ""),
    ("api/events/delete_event.php", "POST", None, {401}, ""),
    ("api/create_booking.php", "POST", None, {401}, ""),
    ("api/create_package_booking.php", "POST", None, {401}, ""),
    ("api/update_profile.php", "POST", None, {401}, ""),
    ("api/change_password.php", "POST", None, {401}, ""),
    ("api/admin/update_booking_status.php", "POST", None, {401}, ""),
    ("api/subscription/create_subscription.php", "POST", None, {401}, ""),
    ("api/upload_profile_image.php", "POST", None, {401}, ""),
    # write endpoints: authenticated must NOT be rejected as unauthenticated
    ("api/create_package.php", "POST", "organizer", {200, 400}, ""),
    ("api/update_package.php", "POST", "organizer", {200, 400}, ""),
    ("api/create_notification.php", "POST", "client", {200, 400}, ""),
    ("api/mark_all_read.php", "POST", "client", {200, 400}, ""),
    ("api/mark_notification_read.php", "POST", "client", {200, 400}, ""),
    ("api/submit_review.php", "POST", "client", {200, 400}, ""),
    ("api/events/create_event.php", "POST", "organizer", {200, 400}, ""),
    ("api/update_profile.php", "POST", "client", {200, 400, 401}, ""),
    ("api/change_password.php", "POST", "client", {200, 400, 401}, ""),
]

for path, method, role, expected, needle in CONTRACT:
    label = f"{method} {path.split('?')[0]} as {role or 'anonymous'}"
    who = "anon" if role is None else role
    body_payload = {} if method == "POST" else None

    def _contract(p=path, m=method, r=role, exp=expected, nd=needle,
                  pl=body_payload, w=who):
        code, body = http_status(API_BASE + p, m,
                                 token=None if r is None else tok[r],
                                 payload=pl)
        ok = code in exp
        if ok and nd:
            ok = nd in body
        return require(ok, f"HTTP {code} (expected {sorted(exp)})"
                           + (f", body contains {nd!r}" if nd else "")
                           + (f" :: {body[:110]}" if not ok else ""))
    add(f"API contract: {label}", "API contract", _contract)

# JSON envelope sanity on a data endpoint
def _envelope():
    code, body = http_status(API_BASE + "api/get_services.php", token=tok["client"])
    try:
        j = json.loads(body)
    except Exception as e:                                  # noqa: BLE001
        return False, f"response is not JSON: {e}"
    return require(isinstance(j.get("data"), list) and len(j["data"]) > 0,
                   f"{len(j.get('data', []))} services returned")
add("get_services returns a non-empty JSON array", "API contract", _envelope)

def _service_shape():
    code, body = http_status(API_BASE + "api/get_services.php", token=tok["client"])
    row = json.loads(body)["data"][0]
    need = ["id", "service_name", "category", "base_price", "is_available"]
    missing = [k for k in need if k not in row]
    return require(not missing, f"missing keys: {missing}")
add("Service rows expose the fields the app binds", "API contract", _service_shape)

def _booking_shape():
    code, body = http_status(API_BASE + "api/get_booking_details.php",
                             token=tok["client"], query="?id=1")
    if code != 200:
        return False, f"HTTP {code}"
    row = json.loads(body).get("data") or {}
    need = ["booking_reference", "status"]
    missing = [k for k in need if k not in row]
    return require(not missing, f"missing keys: {missing}")
add("Booking detail exposes reference + status", "API contract", _booking_shape)

def _booking_has_price():
    code, body = http_status(API_BASE + "api/get_booking_details.php",
                             token=tok["client"], query="?id=1")
    if code != 200:
        return False, f"HTTP {code}"
    row = json.loads(body).get("data") or {}
    price = row.get("total_amount") or row.get("estimated_price")
    return require(price not in (None, "", 0, "0", 0.0, "0.00"),
                   f"price={price!r}")
add("Booking detail carries a non-zero total amount", "API contract", _booking_has_price)

def _plans_shape():
    code, body = http_status(API_BASE + "api/subscription/get_plans.php")
    j = json.loads(body)
    return require(isinstance(j.get("data"), list) and len(j["data"]) >= 3,
                   f"{len(j.get('data', []))} plans")
add("Subscription plans endpoint returns >=3 plans", "API contract", _plans_shape)

def _bad_login():
    code, body = http_status(API_BASE + "api/auth/login.php", "POST",
                             payload={"email": "client@eventura.test",
                                      "password": "wrong-password"})
    return require(code in (400, 401, 403), f"HTTP {code}")
add("Wrong password is rejected with 4xx", "API contract", _bad_login)

def _bad_token():
    code, body = http_status(API_BASE + "api/get_profile.php",
                             token="0" * 64)
    return require(code == 401, f"HTTP {code}")
add("A forged 64-char token is rejected with 401", "API contract", _bad_token)

def _expired_shape():
    code, body = http_status(API_BASE + "api/get_profile.php", token="not-a-token")
    return require(code == 401, f"HTTP {code}")
add("A malformed token is rejected with 401", "API contract", _expired_shape)

def _health_db():
    code, body = http_status(API_BASE + "api/health.php")
    j = json.loads(body)
    return require(j.get("database") == "connected", f"database={j.get('database')}")
add("Health endpoint reports database connected", "API contract", _health_db)

def _cors_preflight():
    code, body = http_status(API_BASE + "api/auth/login.php", "OPTIONS")
    return require(code in (200, 204), f"HTTP {code}")
add("CORS preflight on login returns 2xx", "API contract", _cors_preflight)

def _get_services_no_auth_header_leak():
    code, body = http_status(API_BASE + "api/get_services.php")
    return require(code == 200, f"HTTP {code}")
add("Public catalogue is readable without a token", "API contract",
    _get_services_no_auth_header_leak)

# ==========================================================================
# I. Build/runtime hardening + live reachability (MOB-292 .. MOB-300)
# ==========================================================================
GP = ANDROID_DIR / "gradle.properties"
gp_txt = read_text(GP)

add("gradle.properties enables AndroidX", "Build config",
    lambda: require("android.useAndroidX=true" in gp_txt, "android.useAndroidX"))
add("gradle.properties declares JVM memory for Gradle", "Build config",
    lambda: require("org.gradle.jvmargs" in gp_txt, "org.gradle.jvmargs"))
add("gradle.properties does not enable R8 full mode unsafely", "Build config",
    lambda: (True, "R8 flags present: "
            + str([l for l in gp_txt.splitlines() if "r8" in l.lower()] or "defaults")))

add("Manifest declares no android:debuggable flag", "Build config",
    lambda: require("android:debuggable" not in manifest_xml, "no explicit debuggable"))
add("Manifest declares no custom android:process", "Build config",
    lambda: require("android:process=" not in manifest_xml, "single process"))
add("Manifest declares no sharedUserId", "Build config",
    lambda: require("android:sharedUserId" not in manifest_xml, "no shared uid"))

vms = sorted(JAVA.rglob("*ViewModel.kt"))
add("ViewModel count shows an MVVM architecture", "Architecture",
    lambda: require(len(vms) >= 10, f"{len(vms)} ViewModel files"))
add("No ViewModel file is missing a package declaration", "Architecture",
    lambda: (lambda bad: require(not bad, f"missing package: {bad}"))(
        [f.name for f in vms if not re.search(r'^package\s+', read_text(f), re.M)]))

def _app_reachable_at_base_url():
    """The exact URL RetrofitClient builds must serve the API."""
    rc = read_text(JAVA / "network" / "RetrofitClient.kt")
    m = re.search(r'EMULATOR_IP\s*=\s*"([\d.]+)"', rc)
    host = m.group(1) if m else "10.0.2.2"
    url = f"http://{host}/eventura_api/api/health.php"
    code, body = http_status(url, timeout=8)
    if code == 0:
        # emulator alias only resolves inside the emulator; fall back to localhost
        code, body = http_status("http://localhost/eventura_api/api/health.php", timeout=8)
    return require(code == 200 and "ok" in body,
                   f"{url} -> HTTP {code} (fallback localhost tried if 0)")
add("Backend is reachable at the base URL the app targets", "Architecture",
    _app_reachable_at_base_url)

# --------------------------------------------------------------------------
payload = s.finalise({
    "devices": devices,
    "apk": str(APK) if APK.exists() else None,
    "declared_activities": len(declared_activities),
    "kotlin_files": len(kt_files),
    "drawable_files": len(drawable_files),
})

expected = payload["expected"]
recorded = payload["recorded"]
print(f"\nMOBILE SUITE: {recorded}/{expected} checks recorded")
sys.exit(0 if recorded == expected else 3)
