# Eventura

Event management platform — clients browse packages and book events, organizers
manage services/bookings/events, and an admin oversees the whole platform.
AI-powered recommendations are served by a separate RAG microservice.

This repository holds **everything under one roof**: the website (frontend +
backend + AI) and the Android app.

---

## Repository layout

```
Eventura-Repo/
├── website/
│   ├── frontend/    React 19 + Vite + TypeScript + Tailwind CSS v4 (SPA)
│   ├── backend/     PHP + MySQL REST API (Apache/XAMPP)
│   │   └── database/schema.sql   27-table schema, structure only
│   └── ai/          FastAPI + LangChain + FAISS RAG service (port 8000)
└── android/         Native Android app (Kotlin + Jetpack Compose + Hilt)
```

All four projects talk to each other through HTTP, so they can be run on one
machine during development.

---

## Prerequisites

| Tool | Version | Used by |
|---|---|---|
| PHP + Apache (XAMPP) | 8.1+ | backend |
| MySQL / MariaDB | 8.0+ / 10.4+ | backend |
| Node.js + npm | 20+ | frontend |
| Python | 3.10+ | ai |
| Android Studio + JDK | Koala+ / 17 | android |

---

## 1. Backend — `website/backend/`

The frontend and Android app both expect the API to be served under the URL
path **`/eventura_api/`**.

1. Copy (or point your Apache `DocumentRoot` at) this folder as
   `<htdocs>/eventura_api`.
2. Create the database and load the schema:

   ```bash
   mysql -u root -e "CREATE DATABASE eventura_db_v2 CHARACTER SET utf8mb4"
   mysql -u root eventura_db_v2 < database/schema.sql
   ```

   The dump contains **table structure only** — no rows, so no sample data or
   credentials are shipped.
3. Set your database credentials in `config/database.php`.
4. API reference: [`API_DOCUMENTATION.md`](website/backend/API_DOCUMENTATION.md).

CORS is already open for `http://localhost:5173` (the Vite dev server).

### Creating an admin account

Registration only allows `client` and `organizer` — this is enforced server-side
in `api/auth/register.php` so nobody can sign themselves up as an admin.
Register normally through the app, then promote the account:

```sql
UPDATE users SET role='admin', user_type='admin' WHERE email='you@example.com';
```

---

## 2. AI / RAG — `website/ai/`

```bash
cd website/ai
python -m venv .venv
.venv\Scripts\activate          # Windows: .venv\Scripts\activate
pip install -r requirements.txt
python main.py                  # serves http://localhost:8000
```

> The first start downloads the sentence-transformers embedding model and
> builds the FAISS index, so allow a minute or two before it answers.

Endpoints are namespaced under `/rag/…` (e.g. `/rag/recommend`, `/rag/chat`,
`/rag/events`).

---

## 3. Website — `website/frontend/`

```bash
cd website/frontend
npm install
npm run dev                     # http://localhost:5173
```

Other scripts: `npm run build` (type-checks then bundles), `npm run lint`.

Configuration lives in `src/config/api.ts` and can be overridden with
environment variables — see [`.env.example`](website/frontend/.env.example):

| Variable | Default | Purpose |
|---|---|---|
| `VITE_API_HOST` | `localhost` | host running the PHP backend |
| `VITE_API_PORT` | `80` | backend port |
| `VITE_RAG_URL` | `http://localhost:8000/` | RAG microservice |

---

## 4. Android app — `android/`

Open the `android/` folder in Android Studio and run.

**Before running on a physical device**, update the LAN IP in
`app/src/main/java/com/eventura/app/network/RetrofitClient.kt`:

```kotlin
private const val LAN_IP = "10.x.x.x"   // your PC's address on the same Wi-Fi
```

The emulator case (`10.0.2.2`) is detected automatically, so nothing else needs
changing for emulator runs. Clear-text HTTP is permitted in the manifest, which
is what lets the app reach a plain-HTTP dev backend.

---

## Configuration quick reference

| What | Where |
|---|---|
| DB host/name/user/password | `website/backend/config/database.php` |
| Backend URL (web) | `website/frontend/src/config/api.ts` or `.env` |
| Backend URL + LAN IP (Android) | `android/.../network/RetrofitClient.kt` |
| RAG service port | `website/ai/main.py` (`uvicorn`), `RetrofitClient.RAG_PORT` |

---

## Notes on what is *not* committed

- `node_modules/`, `dist/`, `build/`, `.gradle/` — build output
- `local.properties` — machine-specific Android SDK path
- `*.log` — runtime logs
- `.env` — secrets (use `.env.example` as the template)
- `website/backend/uploads/` — user-uploaded files at runtime
- database **rows** — `database/schema.sql` is structure-only
