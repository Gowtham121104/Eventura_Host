# Eventura — Google Play Pre-Submission Compliance Audit

> **Step 5 of the QA pass. Read-only**: no app, website or build file was changed by this audit.
> Everything below was verified against the repository and the live system on **2026-12-31**.
> Where a fix would change app behaviour it is marked **requires approval (Rule 2)** and left open,
> exactly like findings C–G in `ARCHITECTURE_AND_DEFECTS.md` §7.

**Scope**: the Android client (`android/`) as it would be uploaded to Google Play, plus the
Play Console prerequisites that depend on what the code contains. The website is out of scope
for Play policy (it is not a Play app).

---

## 1. Verdict

| Severity | Count | Meaning used in this audit |
|---|---|---|
| **Critical** | **0** | Would cause data loss, a security breach, or is illegal. |
| **High** | **3** | Google Play will reject the upload, or the uploaded build cannot work / violates a mandatory policy. |
| Medium | 4 | Must be resolved before release, but is not by itself a rejection. |
| Low | 4 | Should be cleaned up; no immediate blocker. |
| Info | 4 | Reminders and Console-side prerequisites. |

**Bottom line: the build is *not* ready to submit today.** Three High items block it
(PS-01 target API level, PS-02 the release build cannot reach any backend, PS-03 no account
deletion). None of them were fixed in this step because each one changes shipped behaviour or
adds functionality and therefore needs your approval first (Rule 2). Everything else about the
app's Play posture is in good shape — see §4.

---

## 2. High findings

### PS-01 — `targetSdk = 34`, below the level Google Play currently requires — **High**

* **Requirement**: Google Play requires new apps and app updates to target the previous
  Android major release's API level; **API 35 (Android 15) has been mandatory since
  2025-08-31**, and the bar rises again each year. Confirm the exact current minimum in
  Play Console → *Policy → Target API level* (this audit could not reach Google's policy
  pages from this machine, so the number should be re-checked there before upload).
* **Evidence**: `android/app/build.gradle.kts:12,17` — `compileSdk = 34`, `targetSdk = 34`
  (`minSdk = 21`).
* **Impact**: the upload is rejected until the values are bumped; a bump to 35 also pulls in
  runtime behaviour changes (edge-to-edge enforcement, foreground-service types, etc.).
* **Recommendation**: raise `compileSdk`/`targetSdk` to the current minimum, re-run
  `MOB-001..300` on the emulator, then submit.
* **Status**: **OPEN — requires approval (Rule 2).**

### PS-02 — The release build cannot reach any backend — **High**

* **Evidence**:
  * `android/app/build.gradle.kts:57-64` defines `release { buildConfigField("String", "BASE_URL", "\"https://api.eventura.com/api/\"") }`,
    but **`BuildConfig.BASE_URL` is never read anywhere** — the only `BuildConfig` reference in
    the whole app is `NetworkModule.kt:49` (`BuildConfig.DEBUG`, for the log level).
  * The app really uses `RetrofitClient.kt:19-26`: `LAN_IP = "10.233.138.58"` (a private
    LAN address) with `PORT = "80"`, i.e. `http://10.233.138.58/eventura_api/` on a real
    device, and `http://10.0.2.2/eventura_api/` on an emulator. There is no runtime override.
  * Live probe (2026-12-31): `https://api.eventura.com/api/`, `/api/health.php`,
    `/api/auth/login.php`, `/eventura_api/api/health.php` and `/` all return **HTTP 404**
    (the host resolves — 51.145.87.225 — but serves nothing of ours).
* **Impact**: a Play build installed on any phone outside the developer's LAN times out on
  every API call (30 s per request, `OkHttpClient`), so login, browsing and booking cannot
  work. Plain HTTP to a LAN IP also only functions because cleartext is globally permitted
  (PS-05).
* **Recommendation**: make `BuildConfig.BASE_URL` the single source of truth (debug → local
  dev host, release → the deployed API over HTTPS) and deploy the backend to that host.
* **Status**: **OPEN — requires approval (Rule 2)** (it changes where the app sends every
  request).

### PS-03 — Accounts can be created but never deleted — **High**

* **Requirement**: Google Play — *Apps that enable users to create accounts must also provide
  a way to request account deletion*, in-app or via a web page, with the request honoured
  within a defined period. Non-compliant apps are rejected.
* **Evidence**: registration exists — `website/backend/api/auth/register.php`,
  `android/.../AuthRepository.kt:58` (`register(...)`), `SignUpActivity`, `NavGraph.kt:109`.
  A repo-wide search for `delete account`, `delete_account`, `account deletion`,
  `removeAccount`, `erase … account` across `website/backend/api`, `website/frontend/src` and
  `android/app/src/main` returns **nothing**; the only "Deleted user account" string is sample
  text in `AuditLogsScreen.kt:377`. `models/User.php` has no delete path either.
* **Impact**: policy violation → rejection at submission, or removal later.
* **Recommendation**: add an in-app "Delete my account" action that calls a guarded backend
  endpoint (hard-delete or anonymise the row), plus a confirmation e-mail/interval — or a web
  deletion form linked from the profile screen.
* **Status**: **OPEN — requires approval (Rule 2)** (new functionality).

---

## 3. Medium / Low / Info findings

| ID | Sev | Finding | Evidence | Status |
|---|---|---|---|---|
| PS-04 | **M** | `allowBackup="true"` with **empty** `backup_rules.xml` / `data_extraction_rules.xml` (both are untouched template comments) → the whole private storage, including the auth token in `SharedPreferences("eventura_prefs")`, is included in cloud/adb backups. Same as SEC-D09/SEC-D10. | `AndroidManifest.xml:22`; `res/xml/backup_rules.xml`; `res/xml/data_extraction_rules.xml` | OPEN — not approved (Rule 2, finding D) |
| PS-05 | **M** | Cleartext HTTP allowed **globally** (`base-config cleartextTrafficPermitted="true"`), not scoped to dev hosts — and PS-02 means the release build genuinely depends on it. Same as SEC-D11. | `AndroidManifest.xml:28-29`, `res/xml/network_security_config.xml` | OPEN — not approved (Rule 2, finding E) |
| PS-06 | **M** | **No hosted privacy-policy URL.** The app does contain a real 350-line policy (`PrivacyPolicyScreen.kt`, "Eventura is committed to protecting your privacy…") but it is app text only — no URL anywhere in either client, and Play Console *requires a URL* for an app that collects name, e-mail, phone, photos and business details. | `PrivacyPolicyScreen.kt` (no `http` string in file); repo-wide URL search | OPEN — Console prerequisite (host the same text publicly) |
| PS-07 | **M** | **No release signing configuration.** `buildTypes { release { … } }` has no `signingConfig`, so `./gradlew bundleRelease` yields an *unsigned* AAB that cannot be uploaded. Normal for a repo (the upload keystore must not be committed), but it has to exist before submission. | `android/app/build.gradle.kts:48-65` | OPEN — release process |
| PS-08 | **L** | Three permissions are **declared but never used**: `CAMERA` (the photo flow uses `ActivityResultContracts.TakePicture()` → the system camera app, no permission needed), `READ_MEDIA_IMAGES` and `READ_EXTERNAL_STORAGE` (the picker is `GetContent()` → no permission needed). Only `WRITE_EXTERNAL_STORAGE` is genuinely requested, and only on API ≤ 29, correctly. Unused *sensitive* permissions must be justified in the Play permission form for no benefit. | `AndroidManifest.xml:11-18`; `ProfileScreen.kt:81,90`; only runtime request: `BookingDetailActivity.kt:92` | OPEN — needs approval (manifest change) |
| PS-09 | **L** | Firebase is bundled but inert: `firebase-bom`, `firebase-messaging`, `firebase-storage-ktx` are dependencies, yet the `google-services` plugin is not applied, `google-services.json` does not exist and no Kotlin code calls a Firebase API. Dead weight in the AAB (and would throw `Default FirebaseApp is not initialized` if anyone ever called it). | `build.gradle.kts:123-126` vs plugins block `:1-8`; repo-wide `google-services.json` search: none | OPEN — needs approval (dependency change) |
| PS-10 | **L** | No R8/minification: `isMinifyEnabled` / `isShrinkResources` are never set, so release keeps all code unobfuscated and un-shrunk. Not a policy issue; larger artifact, no code shrinking. | `android/app/build.gradle.kts` (whole file) | OPEN — needs approval (build change) |
| PS-11 | **I** | `versionCode = 1`, `versionName = "0.1.0"` — every Play upload needs a higher `versionCode`. | `build.gradle.kts:18-19` | ACCEPTED (bump at release) |
| PS-12 | **I** | `RagTestActivity` ("RAG diagnostics screen") ships in the production build. It is **not exported** (`exported="false"`) and only reachable from inside the app, so it is not an attack surface, but confirm it is meant to be user-visible. | `AndroidManifest.xml:56-60` | OPEN — product decision |
| PS-13 | **I** | Console-side prerequisites that code cannot satisfy: Data safety form (the app collects name, e-mail, phone, photos, booking data — no location, no contacts, no advertising ID), content-rating questionnaire, store-listing assets (512 px icon, feature graphic, screenshots), and the privacy URL from PS-06. | app permissions inventory (§4) | OPEN — Console checklist (§5) |

---

## 4. What already passes (verified, not assumed)

| Check | Result | Evidence |
|---|---|---|
| Only the launcher activity is exported | **PASS** | `MainActivity` `exported="true"` with `MAIN`/`LAUNCHER` (`AndroidManifest.xml:43-52`); every other activity and the `FileProvider` are `exported="false"` (15/15) |
| No `android:debuggable` in the manifest | **PASS** | manifest grep: absent → release builds default to `false` |
| App identity present (`label`, `icon`, `roundIcon`) | **PASS** | `AndroidManifest.xml:23-26`; adaptive icon + webp in every density bucket (`mipmap-{m,h,x,xx}dpi`, `anydpi-v26`) |
| Permission set is minimal | **PASS** | `INTERNET`, `ACCESS_NETWORK_STATE`, `CAMERA`, `READ_MEDIA_IMAGES`, `READ/WRITE_EXTERNAL_STORAGE` (both scoped with `maxSdkVersion`) — **no location, SMS, contacts, call log, microphone or advertising ID** |
| Legacy storage permission handled correctly | **PASS** | `WRITE_EXTERNAL_STORAGE` limited to API ≤ 29 and actually requested at runtime before the PDF download (`BookingDetailActivity.kt:92-104`), skipped entirely on Android 11+ (scoped storage) |
| Photo flows need no storage permission | **PASS** | gallery = `GetContent()` (`ProfileScreen.kt:81`), camera = `TakePicture()` (`ProfileScreen.kt:90`) — both system pickers |
| No system notifications ⇒ no `POST_NOTIFICATIONS` needed | **PASS** | zero references to `NotificationManager`/`NotificationCompat` in the app; notifications are an in-app list only |
| No foreground services, receivers, deep links or intent filters beyond the launcher | **PASS** | manifest has one `<intent-filter>` total → no App Links / `assetlinks.json` obligation |
| `minSdk`/`targetSdk`/`versionCode`/`versionName` all set | **PASS** | `build.gradle.kts:16-19` (but see PS-01 for the target level) |
| Network security config file exists | **PASS (partial)** | present, but permits cleartext globally — PS-05 |
| No secrets in the manifest | **PASS** | no API keys, no `google-services.json`, no signing material committed |
| Release build type separates its config from debug | **PASS (inert)** | `build.config` fields exist per build type (`build.gradle.kts:48-65`) — but `BASE_URL` is never read, PS-02 |

---

## 5. Play Console checklist before pressing *Create release*

1. Fix **PS-01** (target API level) and **PS-02** (release API host), rebuild, re-run
   `MOB-001..300` — the suite must still record 300/300.
2. Implement **PS-03** (account deletion) or the submission will violate policy.
3. Host `PrivacyPolicyScreen.kt`'s text at a public HTTPS URL → fill in **PS-06**.
4. Create the upload keystore + `signingConfig` (**PS-07**), run `./gradlew bundleRelease`,
   upload the **AAB** (Play no longer accepts APKs for new releases).
5. Complete: Data safety form, content rating, target audience, privacy policy URL,
   store listing (icon/feature graphic/screenshots), payment declarations (none — the app
   does not handle payments itself).
6. Run the pre-launch report / internal testing track first; only then production.

---

## 6. Statement of work performed

* Audit was **read-only**: `git status` after this step shows no changes to `android/`,
  `website/` or any build file caused by Step 5.
* Every finding above cites a file/line or a live probe; nothing was assumed from documentation
  alone. Live probes performed: `api.eventura.com` (6 paths, all HTTP 404), repository-wide
  permission/account-deletion/`BuildConfig` searches, manifest and Gradle inspection.
* The three High findings are **not fixed** because fixing any of them changes shipped
  behaviour or adds functionality — they need explicit approval under Rule 2, same as
  findings C–G of the main defect register.
