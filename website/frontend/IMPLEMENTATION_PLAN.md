# Eventura Web — Detailed Implementation Plan

> Goal: a standalone **web application** containing **every feature present in the Android app**
> (client portal + organizer dashboard + admin panel), built in `G:\Eventura\Zip29\Zip15\eventura-web`,
> reusing the existing PHP/MySQL backend.

**Status legend:** ✅ live in Android app (real API) · 🟡 exists in Android but orphaned/sample-data · 🔴 missing everywhere (model exists, no UI/API)

---

## 1. Tech stack & architecture

| Layer | Choice | Notes |
|---|---|---|
| Frontend | **React 19 + Vite + TypeScript** | scaffolded at `eventura-web/`, builds in ~180 ms |
| Routing | **react-router-dom 7.18** | role-based route guards mirror the app's `user_type` routing |
| HTTP | **axios 1.22** | single client with `Authorization: Bearer` interceptor (mirrors `AuthInterceptor.kt`) |
| State | React context + hooks (auth/session) + per-page data hooks | mirrors the app's ViewModel-per-screen pattern |
| Styling | **Tailwind CSS v4** (`@tailwindcss/vite`) | ✅ installed & wired; design tokens in `src/index.css` (`--color-eventura-blue: #1976d2` from the app's Material theme) |
| Backend | **existing PHP API** `C:\xampp\htdocs\eventura_api` | 83 files, ~46 endpoints, `.htaccess` maps `/api/X` ↔ `/X` |
| AI | **existing RAG service** `http://localhost:8000/rag/recommend` | same service the app calls via `10.0.2.2:8000` |
| DB | MySQL `eventura` schema (32 tables) | single source of truth shared with the app |

**Base URL for the web app:** `http://localhost/eventura_api/api/` (same origin as XAMPP — no CORS issues; CORS headers already present in the PHP for non-same-origin use).

**Auth:** identical to the app — `POST auth/login.php` → JWT/opaque token → stored (localStorage) → axios interceptor adds `Authorization: Bearer <token>`; role from login response (`client` / `organizer` / `admin`) redirects to the matching portal. No token refresh exists server-side (same as app).

---

## 2. Feature inventory → web mapping

### 2.1 Auth & entry (all ✅ in app)

| Android | Web route | API | Notes |
|---|---|---|---|
| `SplashScreen` | `/` loading splash → redirect | — | 1.2 s splash, then session check |
| `EnhancedLoginScreen` (`login`) | `/login` | `POST auth/login.php` | role-based redirect: organizer/admin → `/organizer`, else `/client` |
| `SignUpScreen` (`signup`) | `/register` | `POST auth/register.php` | name, email, phone, password, role picker (client/organizer) |
| `/* TODO Forgot password */` | `/forgot-password` | ⚠️ no endpoint | **Gap:** implement `forgot_password.php` + `reset_password.php` (Phase 5) or hide the link (app hides it too) |

### 2.2 Client portal (`/client/*` — mirrors `ClientNavigation.kt`)

| Android screen (route) | Status | Web route | API used |
|---|---|---|---|
| `EnhancedClientDashboardScreen` (`dashboard`) — Home/Packages/Profile tabs + AI FAB | ✅ but renders **sample data** | `/client` (tabbed layout) | `api/client/get_dashboard_data.php` (⚠️ double-`api` path), `get_special_offers.php` |
| Bottom nav: Home / Packages / Profile + center AI FAB | ✅ | same 3 tabs + FAB → `/client/ai` | — |
| Search bar, notification bell (was hardcoded badge `5`) | ✅ real | bell → real unread count | `notifications/get_notifications.php` returns `unread_count` |
| `PackageDetailsScreen` (`package_details/{id}`) — gallery, inclusions, reviews, Book/Customize/Contact | 🟡 sample data | `/client/packages/:id` | `get_package_by_id.php`; reviews placeholder → `submit_review.php` |
| `CustomizePackageScreen` (`customize_package/{id}`) — toggle inclusions, live total | 🟡 | `/client/packages/:id/customize` | local state → price calc |
| `ReviewBookingScreen` (`review_booking/...`) — venue picker, guests, payment terms, confirm | ✅ | `/client/packages/:id/review` | `get_venues.php`, `create_package_booking.php` |
| `MyEventsScreen` (`my_events`) — status tabs All/Pending/Confirmed/Completed | ✅ | `/client/bookings` | `get_bookings.php?client_id=`, `cancel_booking.php` |
| `BookingDetailScreen` (`booking_detail/{id}`) | ✅ | `/client/bookings/:id` | `get_booking_details.php` |
| `BookingDetailActivity` — **invoice PDF download** + review box | 🟡 | `/client/bookings/:id` → "Download invoice" | client-side PDF (jsPDF) or server endpoint; `submit_review.php` |
| `RecentBookingsScreen` (`recentBookings`) — **orphan route, never reachable** | 🟡 | merged into `/client/bookings` tab | `get_package_bookings.php` |
| `ProfileScreen` — header/edit/photo, stats, My Events, change password, theme, account settings, logout | ✅ | `/client/profile` | `get_profile.php`, `update_profile.php`, `upload_profile_image.php`, `change_password.php`, `get_booking_stats.php`, `get_upcoming_events.php` |
| `AccountSettingsActivity` | 🟡 | `/client/profile/settings` | static rows + change password |
| `ClientNotificationsActivity` — filters, mark-all-read (was hardcoded `userId = 1`) | ✅ real | `/client/notifications` | `notifications/get_notifications.php`, `mark_notification_read.php`, `mark_all_read.php` (real user id from session); **View Details → `/client/bookings/:id`**; list reloads on resume |
| `ServiceDetailActivity` + "Book Now" → 4-step `ServiceBookingActivity` wizard (EventDetails → Customization → ContactInfo → Review) | ✅ | `/client/services/:id` + `/client/services/:id/book` (4-step wizard) | `create_booking.php`, `get_venues.php` |
| `EventDetailsActivity` (orphan, no launcher) | 🟡 | `/client/events/:id` | no API exists → local/detail from package data |
| `SubscriptionScreen` (dead code, targets **non-existent** `payment/{plan}` route) | 🟡 | `/client/subscription` (+ payment step) | `subscription/get_plans.php`, `get_user_subscription.php`, `create_subscription.php`; **Razorpay checkout** |
| **AI:** `RagLauncherScreen` (`rag_launcher`) — event-type cards + budget | ✅ | `/client/ai` | local |
| **AI:** `RagRecommendationScreen` (`rag_recommendations/{type}/{budget}`) — query, results → package details | ✅ | `/client/ai/results` | `POST http://localhost:8000/rag/recommend` |
| **AI:** `ai_recommendations.php` (scored packages, currently dead code in app) | ✅ endpoint exists | also wired on web `/client/ai` | `api/ai_recommendations.php?endpoint=get_recommendations` |
| Dashboard special offers / services / event-type chips | 🟡 sample | real data on `/client` | `get_special_offers.php` |

### 2.3 Organizer portal (`/organizer/*` — mirrors `OrganizerNavigationHost.kt` + bottom nav)

Bottom nav in app: **Dashboard | Events | Bookings | Services | Profile** → web: same 5 sections (sidebar layout).

| Android screen (route) | Status | Web route | API |
|---|---|---|---|
| `EnhancedOrganizerDashboardScreen` (`organizer_dashboard`) — urgent actions, revenue card, stats grid, quick actions, upcoming events, recent activity | ✅ | `/organizer` | `get_organizer_dashboard_stats.php` (⚠️ note: app sends manual `Authorization` header), `organizer_api.php?endpoint=get_events` |
| `OrganizerPackagesScreen` (`organizer_packages`) — package list + type filter chips | ✅ | `/organizer/packages` | `get_organizer_packages.php` |
| `OrganizerEditPackageScreen` (`edit_package/{id}`) | ✅ | `/organizer/packages/:id/edit` | `get_package_by_id.php`, `update_package.php` |
| `CreateEventScreen` (`create_event`) — **dead route, FAB is `// TODO: Validate and save to API`** | 🟡 | `/organizer/packages/new` | ⚠️ **no create-package endpoint** → Phase 3: add `create_package.php` |
| `CreateEventPackageScreen` (orphan full wizard: pricing, included services, add-ons, payment split terms, multi-image) | 🟡 | used as the create/edit form | same as above + `get_organizer_services.php` |
| `OrganizerServicesScreen` (`organizer_services`) — search, category chips, status toggle, delete (`// TODO`) | 🟡 | `/organizer/services` | `get_organizer_services.php`, `update_service.php` (toggle); **delete endpoint missing** → Phase 3 |
| `CreateServiceScreen` (`create_service`) | ✅ | `/organizer/services/new` | `create_service.php` |
| `EditServiceScreen` (`edit_service/{id}`) | ✅ | `/organizer/services/:id/edit` | `get_service_by_id.php`, `update_service.php` |
| `BookingRequestsScreen` (`booking_requests`) — pending list, date filter chips, Approve/Reject | ✅ | `/organizer/bookings` | `admin/get_pending_bookings.php`, `admin/update_booking_status.php` |
| `ApprovalDialog` (remarks + modified price) / `RejectionDialog` (8 preset reasons + custom) | ✅ | modals on the same page | same |
| `OrganizerVenuesScreen` (`manage_venues`) — venue CRUD, base64 image upload | ✅ | `/organizer/venues` | `get_venues.php`, `add_venue.php`, `edit_venue.php`, `delete_venue.php` |
| `EditOrganizerProfileScreen` (`edit_organizer_profile`) | ✅ | `/organizer/profile/edit` | `get_organizer_profile.php`, `update_organizer_profile.php` |
| `ChangePasswordScreen` (`change_password`) | ✅ | `/organizer/profile/password` | `change_password.php` |
| `AboutScreen` / `PrivacyPolicyScreen` | ✅ | `/organizer/about`, `/organizer/privacy` | static |

**Orphaned organizer screens (🟡 — built on `getSample*()` data, unreachable in the app). The web app will include ALL of them, wired to real data where an endpoint exists and to new endpoints where one must be created:**

| Android orphan screen | Web route | Data plan |
|---|---|---|
| `AnalyticsScreen` — KPI cards, team performance, forecast, export PDF/CSV | `/organizer/analytics` | extend `get_organizer_dashboard_stats.php` → new `organizer/analytics.php` |
| `MonthlyRevenueScreen` — monthly revenue, category bars, payment methods, export | `/organizer/revenue` | new `organizer/revenue.php` |
| `PaymentsScreen` — revenue chart, payment list, invoice generate | `/organizer/payments` | 🔴 **no payment API at all** → new `payments.php` (Phase 4) |
| `NotificationsScreen` | `/organizer/notifications` | reuse `notifications/*` endpoints with organizer id |
| `ReviewsScreen` — rating summary, 5-star distribution, reply | `/organizer/reviews` | new `get_vendor_reviews.php` (reviews exist in DB via `submit_review.php`) |
| `PendingRequestsScreen` — inquiry approve/reject/quote/chat | `/organizer/requests` | new `organizer/requests.php` |
| `ActiveBookingsScreen` / `ViewBookingsScreen` | `/organizer/bookings/active`, `/organizer/bookings/all` | `get_bookings.php` (already supports status filters) |
| `EventsListScreen` / `EventDetailScreen` (incl. **Team Members section**) / `UpcomingEventsScreen` (countdown) / `OrganizerEventsScreen` | `/organizer/events`, `/organizer/events/:id` | `organizer_api.php?endpoint=get_events`; 🔴 team members → new `team.php` (Phase 4) |
| `TotalVendorsScreen` / `AvailableVendorsScreen` / `AssignedEventsScreen` | `/organizer/vendors`, `/vendors?filter=…` | 🔴 no vendor API → new `vendors.php` (Phase 4) |

### 2.4 Admin panel (`/admin/*` — mirrors `AdminDashboardProfessional.kt`)

In-app nav: **Dashboard | Users | Vendors | Events | Revenue | Settings** (all `onNavigateTo*` are `{ /* TODO */ }` — only tabs work).

| Android screen | Status | Web route | Data plan |
|---|---|---|---|
| `DashboardHome` — gradient header, 8 KPI cards, event status cards, bar+pie charts, upcoming events carousel, recent activity, top organizers, AI suggestions | 🟡 **all hardcoded** | `/admin` | new `admin/stats.php` (real counts from DB) |
| `UserManagementScreen` — tabs Clients/Organizers/Vendors, tables, filters | 🟡 hardcoded | `/admin/users` | new `admin/users.php` (real `users` table) |
| `VendorManagementScreen` — vendor KPIs, filters, cards | 🟡 | `/admin/vendors` | new `admin/vendors.php` |
| `EventManagementScreen` — status chips, events table, New Event | 🟡 | `/admin/events` | `organizer_api.php?endpoint=get_events` (admin scope) |
| `RevenueManagementScreen` — Overview/Transactions/Invoices, Export CSV | 🟡 | `/admin/revenue` | new `admin/revenue.php` |
| `SettingsScreen` — Platform Config, Categories, Roles, Notifications, System Info | 🟡 | `/admin/settings` | new `admin/settings.php` |
| **11 orphan admin screens**: UsersManagement, EventsOversight, PlatformAnalytics (Daily/Weekly/Monthly/Yearly), FinancialManagement (Revenue/Payouts/Refunds), VerificationCompliance (Organizer/Vendor KYC), ContentModeration (Reviews/Media/Reports), NotificationCenter (Send/Campaigns), SupportTickets, AuditLogs, SystemSettings (6 categories) | 🟡 hardcoded | `/admin/analytics`, `/admin/verification`, `/admin/moderation`, `/admin/notifications`, `/admin/support`, `/admin/audit`, `/admin/finance` | new `admin/*` endpoints (Phase 5) |
| Old static `admin_backup/` sidebar (Dashboard, Users, Organisers, Clients, Vendors, Staff, Events, Services & Packages, Finance, Content, Feedback, Analytics, Settings) | 🔴 deactivated | informs the admin sidebar IA | — |

### 2.5 Cross-cutting gaps (🔴 = must be created for full parity)

1. **Payments** — ✅ **RESOLVED 2026-12-24**: `payments`, `invoices`, `quotations` tables exist *and* `organizer_api.php` already exposes `get_payments`, `record_payment`, `get_invoices`, `create_invoice`, `get_revenue_stats` (verified live: 1 payment, 1 invoice). Only Razorpay integration for *subscription* checkout is still missing.
2. **Team members** — ✅ **RESOLVED**: `team_members` + `event_team_assignments` tables exist and the router exposes full `get/add/update/delete_team_member` (verified: 1 member). No work needed.
3. **Vendors** — ⚠️ the only gap with **no table at all**: add a `vendors` table + endpoints (13 categories in `Vendor.kt`). Phase 5.
4. **Chat/communication** — `ChatMessage`/`Conversation` models only; **RESOLVED: out of scope** — the app has no working chat either; documented as a known gap (§8)
5. **Reviews reply** — ✅ **RESOLVED**: `submit_review.php` writes, `reviews.response` column exists, and the router exposes `get_reviews` + `respond_to_review` (verified live). No work needed.
6. **Stub/missing endpoints** — ✅ **verified 2026-12-24: there are NO stub endpoints.** All 46 endpoints referenced by the Android app + web app exist and every one runs real SQL. Two files *were* broken (`api/admin/get_package_bookings.php`, `api/client/get_pending_bookings.php` — one-level-short `require` path → PHP fatal) and are now **fixed**. Remaining gaps are *absent* endpoints (payments/team/vendors/admin), listed in §4.2 — not stubs.
7. **Sample-data screens** — every 🟡 screen must be re-pointed from `getSample*()` to real endpoints. ~30 `getSample*()` functions remain (admin panel, organizer analytics/payments/reviews/vendors, client dashboard).

---

## 3. Folder structure

```
eventura-web/
├── index.html
├── package.json / tsconfig*.json / vite.config.ts
├── src/
│   ├── main.tsx                 # router + providers
│   ├── App.tsx                  # route table + role guards
│   ├── config/
│   │   └── api.ts               # BASE_URL = http://localhost/eventura_api/api/  (single place to change IP)
│   ├── api/                     # axios instance + one module per domain (mirrors ApiService.kt)
│   │   ├── client.ts            # auth interceptor: Bearer token from localStorage
│   │   ├── auth.ts  events.ts  packages.ts  bookings.ts  venues.ts  services.ts
│   │   ├── reviews.ts  notifications.ts  subscription.ts  profile.ts  stats.ts
│   │   ├── admin.ts  rag.ts     # rag.ts → http://localhost:8000/rag/recommend
│   ├── types/                   # TS interfaces = ports of the Kotlin data classes
│   │   ├── booking.ts  client.ts  organizer.ts  subscription.ts  rag.ts  ...
│   ├── context/
│   │   └── AuthContext.tsx      # token + user + user_type (mirrors TokenManager)
│   ├── hooks/                   # useXData() per screen (mirrors ViewModels)
│   ├── layout/
│   │   ├── AuthLayout.tsx  ClientLayout.tsx (bottom nav)  
│   │   ├── OrganizerLayout.tsx (sidebar, 5 sections)  AdminLayout.tsx (sidebar, 6+ sections)
│   ├── pages/
│   │   ├── auth/                # Login, Register, ForgotPassword
│   │   ├── client/              # Dashboard, PackageDetails, Customize, ReviewBooking,
│   │   │                        # Bookings, BookingDetail, ServiceDetail, ServiceWizard(4 steps),
│   │   │                        # Profile, AccountSettings, Notifications, Subscription, AiLauncher, AiResults
│   │   ├── organizer/           # Dashboard, Packages(+edit/new), Services(+edit/new),
│   │   │                        # BookingRequests, Venues, Profile, About, Privacy,
│   │   │                        # Analytics, Revenue, Payments, Reviews, Notifications,
│   │   │                        # Events(+detail), Requests, Bookings(active/all), Vendors
│   │   └── admin/               # Dashboard, Users, Vendors, Events, Revenue, Settings,
│   │                            # Analytics, Finance, Verification, Moderation,
│   │                            # Notifications, Support, Audit
│   ├── components/              # shared: StarRating, StatusChip, StatCard, Modal,
│   │                            # DataTable, FileUpload, EmptyState, Toast, PdfInvoice
│   └── styles/
└── IMPLEMENTATION_PLAN.md       # this file
```

**Design principle:** every Android file has a named web counterpart — the mapping tables in §2 are the route table.

---

## 4. Backend contract (PHP) — reuse + required additions

_Verified 2026-12-24 by probing all 83 PHP files (live requests, 3 roles)._

### 4.1 Existing endpoints the web app calls (verified against Android API layer)
- Auth: `auth/login.php`, `auth/register.php` — login returns `data.user.organizer_id` (**profile id**, not user id: `organizer@eventura.test` → user 3 → `organizer_id` 1)
- Client: `api/client/get_dashboard_data.php` (⚠️ double-`api` path — call it exactly as the app does), `get_special_offers.php`, `get_upcoming_events.php`, `get_booking_stats.php`, `get_profile.php`, `update_profile.php`, `upload_profile_image.php`, `change_password.php`
- Bookings: `create_booking.php`, `create_package_booking.php`, `get_bookings.php`, `get_booking_details.php`, `cancel_booking.php`, `get_package_bookings.php`, `admin/get_pending_bookings.php`, `admin/update_booking_status.php`
- Packages/events/services: `get_organizer_packages.php`, `get_package_by_id.php`, `update_package.php`, `create_package.php`, `get_organizer_services.php`, `get_services.php`, `get_service_by_id.php`, `create_service.php`, `update_service.php`, `organizer/organizer_api.php?endpoint=get_events|get_dashboard_stats|get_booking_requests`
- Venues: `get_venues.php`, `add_venue.php`, `edit_venue.php`, `delete_venue.php`
- Events CRUD: `api/events/create_event.php`, `get_organizer_events.php`, `update_event.php`, `delete_event.php` (also `api/organizer_events.php` — takes `?organizer_id=`)
- Reviews: `submit_review.php`
- Notifications: `notifications/get_notifications.php`, `mark_notification_read.php`, `mark_all_read.php`
- Subscription: `subscription/get_plans.php`, `get_user_subscription.php`, `create_subscription.php`
- Stats: `get_organizer_dashboard_stats.php`, `admin/get_organizer_stats.php`, `ai_recommendations.php?endpoint=get_recommendations`
- Health: `health.php`

**Fixed 2026-12-24** (all re-probed green afterwards):
- `api/admin/get_package_bookings.php` — `require_once __DIR__.'/../config/…'` → needed `/../../config/…`
- `api/client/get_pending_bookings.php` — same one-level-short path
- `api/create_service.php` — auth queried `users.token` (always NULL) → 400 on every call; now checks `user_tokens`
- `api/create_service.php` + `organizer/organizer_api.php` — split-brain column: reads use `name`, the router wrote only `service_name` → both now write **both** columns
- `organizer/organizer_api.php` — 49 × `bindParam(… ?? …)` (fatal: `??` yields a value, not a reference) → `bindValue`
- `api/create_notification.php` — same fatal, 6 sites → `bindValue`
- `organizer/organizer_api.php` — `logActivity(… $user['user_id'] …)` but `verifyToken()` returns `id` → warning leaking into JSON (8 sites)

**Call-contract gotchas** (encoded in `eventura-web/src/api/organizer.ts`):
- `Request::get()` reads `$_GET` → `delete_service` / `delete_event` take ids as **query params** even on POST; `create_event` / `update_event` take them in the JSON body
- `admin/update_booking_status.php` wants `action: APPROVE|REJECT` + `remarks` + `rejection_reason`, not a `status` field; only `PENDING` rows can be actioned
- `api/update_package.php` requires `status` **and** `image` on every call, and reports "no changes detected" when `rowCount()==0`
- `api/create_service.php` restricts `category` to CATERING, DECORATION, DJ, PHOTOGRAPHY, VIDEOGRAPHY, VENUE, ENTERTAINMENT

### 4.2 Database tables (26, `eventura_db_v2`)
`users`, `user_tokens`, `organizer_profiles`, `organizer_social_media`, `organizer_working_hours`,
`packages`, `services`, `package_services_map`, `venues`, `venue_images`, `events`,
`bookings`, `booking_requests`, `booking_status_history`, `quotations`, `invoices`, `payments`,
`reviews`, `notifications`, `special_offers`, `subscription_plans`, `plan_features`,
`user_subscriptions`, `team_members`, `event_team_assignments`, `event_tasks`, `activity_logs`

Seeded counts: 4 users · 2 packages · 2 services · 3 venues · 2 events (organizer_id 1) ·
1 booking · 1 review (has `response` col) · 1 payment · 1 invoice · 1 team member ·
2 activity_logs · 4 subscription plans · 1 special offer · 2 notifications.
⚠️ **No `vendors` table** — the only domain entity with no table at all.

### 4.3 `organizer/organizer_api.php` — 33-endpoint router (discovered 2026-12-24)
Single authenticated router (`?endpoint=…`, Bearer token, resolves `organizer_id` from the token).
**All 18 GET endpoints verified live with the seeded organizer.** This already covers most of
what §4.2 listed as "new" — Phase 4 needs far less backend work than first planned:

| Group | Endpoints |
|---|---|
| Events | `get_events`, `get_event_detail`, `create_event`, `update_event`, `delete_event`, `get_event_trends` |
| Bookings | `get_booking_requests`, `get_booking_request_detail`, `update_booking_status`, `create_quotation`, `convert_to_event` |
| Team | `get_team_members`, `add_team_member`, `update_team_member`, `delete_team_member` ✅ *table + API both exist* |
| Services | `get_services`, `create_service`, `update_service`, **`delete_service`** ✅ *deletes the Phase-3 blocker* |
| Money | `get_payments`, `record_payment`, `get_revenue_stats`, `get_invoices`, `create_invoice`, `update_invoice` ✅ *no new `payments.php` needed* |
| Reviews | `get_reviews`, `respond_to_review` ✅ *listing + reply both exist* |
| Misc | `get_dashboard_stats`, `get_recent_activity`, `get_analytics`, `get_revenue_trends`, `get_notifications`, `mark_notification_read` |

Also live: `api/events/get_organizer_events.php?organizer_id=` and `api/events/get_organizer_analytics.php?organizer_id=`
(takes `organizer_id` as a **query param**, not from the token).

### 4.4 New endpoints still genuinely required
- **P3:** none — `create_package.php`, `create_service.php`, `update_service.php`, `delete_service` (via router) all exist
- **P4:** none for organizer scope — covered by §4.3. Remaining: `get_vendor_reviews.php` only if vendor-level (not organizer-level) review listing is wanted
- **P5 (admin):** `admin/stats.php`, `admin/users.php`, `admin/vendors.php`, `admin/revenue.php`, `admin/settings.php`, `admin/audit.php`, `admin/support.php`, `admin/moderation.php`, `admin/verification.php`, `admin/notifications.php`, `admin/analytics.php`, `forgot_password.php`/`reset_password.php` — **plus a `vendors` table** (the only entity with no table)
- ~~implement the 12 stub endpoints~~ → **no stubs exist**; see §2.5 #6

---

## 5. Phases & milestones

### Phase 0 — Foundation ✅ DONE
- [x] `eventura-web` scaffolded (React 19 + Vite + TS), builds clean (`tsc -b && vite build` ~400 ms)
- [x] `react-router-dom` 7.18, `axios` 1.22, `tailwindcss` 4.3 installed
- [x] Tailwind wired into `vite.config.ts`, design tokens in `index.css`
- [x] `config/api.ts` (single IP/URL config, `resolveImageUrl`), `api/client.ts` (axios + Bearer interceptor + 401 handling), `context/AuthContext.tsx` (session = TokenManager)
- [x] Router skeleton with role guards (`RequireAuth` mirrors NavGraph splash logic), Login/Register pages, portal placeholders
- [x] **Accept met:** backend restarted (`health.php` → `database: connected`), `POST auth/login.php` → 200 + token round-trip verified

### Phase 1 — Auth + Client portal (core) ✅ DONE
- [x] Login / register / role routing / session persistence
- [x] Dashboard (real data, not samples), packages grid → details → customize → review → booking confirm
- [x] My bookings (tabs), booking detail, cancel, invoice PDF, review submit
- [x] Profile (edit, photo upload, change password, stats, upcoming events), notifications
- [x] **Accept met:** full booking flow works end-to-end in the browser against the live PHP API (booking `PKG-6B22D5B4C892C` in MySQL)

### Phase 2 — AI / RAG ✅ DONE
- [x] AI launcher (event-type cards from `GET /rag/events`, real package counts) → results from `localhost:8000/rag/recommend`
- [x] Package/service result cards → package details; `ai_recommendations.php` scored list as secondary tab
- [x] `/client/ai/chat` assistant: transcript, context pills, rich renderer, embedded scored results, suggestion chips, multi-turn session
- [x] **Accept met:** same output the emulator shows; 14/14 RAG regression cases pass (`test_rag_v3.ps1`)

### Phase 3 — Organizer portal (live features + create operations) ✅ DONE
- [x] `layout/OrganizerLayout.tsx` — sidebar (Dashboard · Events · Bookings · Packages · Services · Venues · Profile), mobile drawer
- [x] Dashboard: real `get_organizer_dashboard_stats.php` + pending queue + upcoming events + quick actions
- [x] Packages: list, event-type filter chips, create/edit form, activate/deactivate
- [x] Services: list, search, category chips, create/edit, availability toggle, **delete** (router `delete_service`)
- [x] Venues: full CRUD incl. base64 image upload
- [x] Booking requests: Approve dialog (remarks + revised price) / Reject dialog (8 preset reasons + custom)
- [x] Events: list, create, detail, edit, delete (the app's `CreateEventScreen` FAB is `// TODO` — wired here for real)
- [x] Profile: organizer profile edit + change password
- [x] **Accept met:** organizer created + deleted an event through the UI; 0 console errors across all 15 routes; `npm run build` green

**Backend defects found & fixed while wiring Phase 3** (all verified by re-probe, 11/11 clean):
| File | Defect | Fix |
|---|---|---|
| `api/create_service.php` | Auth read `users.token`, which is always NULL (login writes `user_tokens`) → every call 400 | Inline lookup against `user_tokens` + resolve `organizer_profiles.id` |
| `api/create_service.php` | Wrote only `name`; router wrote only `service_name` → router-created services read back null | Both writes now set `name` **and** `service_name` |
| `organizer/organizer_api.php` | `bindParam(':x', $data['x'] ?? default)` — `??` is a value, not a reference → **fatal** on every write | 49 lines → `bindValue` (same signature, by value) |
| `api/create_notification.php` | Same `bindParam` + `??` fatal | 6 lines → `bindValue` |
| `organizer/organizer_api.php` | `logActivity($db, $user['user_id'], …)` but `JWT::verifyToken()` returns `id` → PHP warning polluting JSON (8 sites) | `$user['id'] ?? $user['user_id'] ?? null` |
| `organizer/organizer_api.php` | `delete_service` / `delete_event` read `Request::get()` = `$_GET` → ids must be **query params** even on POST | Documented in `api/organizer.ts` |
| `api/admin/update_booking_status.php` | Expects `action: APPROVE\|REJECT` + `remarks`, not `status` | Documented in `api/organizer.ts` |
| `api/update_package.php` | Requires `status` **and** `image` on every call or it warns + reports "no changes" | Always sent by the form |

### Phase 4 — Organizer advanced (orphaned screens → real data)
- Analytics, monthly revenue, payments (+ invoice), reviews + reply, notifications, pending requests, active/all bookings, vendors, **team members**
- **Backend is already done** — §4.3 discovered `organizer/organizer_api.php` exposes all 33 of these (verified live: payments, invoices, reviews + `respond_to_review`, team CRUD, revenue stats, analytics). Only `vendors` still needs a table + endpoint.
- **Accept:** every 🟡 organizer screen renders real DB data; exports (CSV/PDF) work

### Phase 5 — Admin panel
- 6 core tabs + 11 orphaned screens, all on real `admin/*` endpoints; admin sidebar IA (from `admin_backup` list)
- Backend: `admin/*` endpoints, settings/audit/support/moderation, forgot-password flow
- **Accept:** admin sees real user/event/revenue counts; can manage users/events/settings

### Phase 6 — Hardening & parity audit
- Feature-by-feature audit against §2 tables (every row = a checkbox)
- Empty/error/loading states, responsive layout (mobile web ≈ app), role-guard tests
- `.env`-style config for API/RAG URLs; README runbook
- **Accept:** 100% of §2 rows implemented or explicitly documented as out-of-scope with reason

---

## 6. Testing strategy

1. **API smoke:** reuse/extend `G:\Eventura\Zip29\Zip15\_smoke_test.ps1` (46 checks) before each phase
2. **Manual E2E script:** register client → browse → book → organizer approve → admin view (the same script proven on the emulator)
3. **RAG:** `test_rag_server.ps1` + browser check of the recommendation card
4. **Type safety:** `tsc -b` in CI/`npm run build` must stay clean

---

## 7. Runbook (draft)

```powershell
# 1. Backend (once per reboot) — see G:\Eventura\Zip29\Zip15\RUNBOOK.md
C:\xampp\apache\bin\httpd.exe            # detached
C:\xampp\mysql\bin\mysqld.exe --defaults-file=C:\xampp\mysql\bin\my.ini
# 2. RAG service
powershell -File G:\Eventura\Zip29\Zip15\start_rag_server.ps1
# 3. Web app
cd G:\Eventura\Zip29\Zip15\eventura-web
npm run dev          # http://localhost:5173
npm run build        # dist/ → copy to C:\xampp\htdocs\eventura-web for static hosting
```

Seed logins (same as app): `client@eventura.test` / `organizer@eventura.test` / `admin@eventura.test`, password `password123`.

---

## 8. Resolved decisions

- [x] **Styling:** Tailwind CSS v4 — installed and configured
- [x] **Chat:** **out of scope** — the Android app has `ChatMessage`/`Conversation` models but zero chat UI and zero chat API. Documented as a known gap in both apps; revisit only if requested (would need new backend tables + polling)
- [x] **Invoices:** client-side PDF via jsPDF (mirrors the app's `PdfDocument` generation in `BookingDetailActivity`)
- [x] **Orphaned screens:** **include all** 17 organizer + 11 admin screens, wired to real data (new endpoints where none exist — payments, vendors, team, admin stats)
