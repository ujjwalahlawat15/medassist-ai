# 02 — Frontend Architecture

Status: **[PROPOSED]**. There is no `frontend/` directory yet.

## 1. Stack

React 19 + TypeScript (strict) · Vite · Tailwind CSS 4 · React Router 7 (data router) · TanStack Query 5 · React Hook Form + Zod · Axios · Recharts · Vitest + React Testing Library + MSW · Playwright (E2E).
Exact versions get pinned in Phase 1 (see 07-dependency-compatibility.md).

## 2. Folder structure (`frontend/src`)

```
app/            # main.tsx, App.tsx, router.tsx, providers (QueryClient, Auth, Toast, Theme)
layouts/        # AppShell (sidebar + topbar + notification bell), AuthLayout, PrintLayout (invoice)
components/     # design system: Button, Input, Select, Combobox, DataTable, Pagination, Modal,
                # ConfirmDialog, Toast, Badge, EmptyState, ErrorState, Skeleton, DateRangePicker,
                # MoneyText, QuantityInput, PermissionGate
features/
  auth/         # login, OAuth callback, session refresh
  dashboard/
  medicines/    # list, form, details, categories, manufacturers
  inventory/    # batches, stock, low-stock, expiry, adjustments, movements
  suppliers/
  purchases/    # list, form, receiving (GRN), supplier payments
  customers/
  billing/      # POS screen, bill drafts, invoice view/print, sales history, returns
  reports/
  notifications/
  employees/
  ai-assistant/ # chat UI, conversation list, tool-call trace panel, source citations
  profile/  settings/
hooks/          # useDebounce, useHotkeys, usePermissions, useStoreDate
services/       # api client (axios instance + interceptors), generated OpenAPI types, query keys
types/          # shared domain types not generated from OpenAPI
utils/          # money formatting (string decimals → ₹ display), date (store TZ), errors
```

Each `features/<x>/` contains `api.ts` (TanStack Query hooks), `schemas.ts` (Zod), `components/`, `pages/` and `__tests__/`.

## 3. Key decisions

| Decision | Detail | Why |
|---|---|---|
| **API types generated from OpenAPI** | `openapi-typescript` generates `services/api-types.ts` from the backend `/v3/api-docs`. A CI step fails on drift. | One contract for both developers (spec §26 "define API contracts before parallel work"). |
| Server state = TanStack Query; no Redux | Local UI state lives in components, cart state in a `useReducer` within the POS feature. | Most state is server state. Avoids a global store. |
| Auth tokens | Access token **in memory only** (React context). Refresh token in an **HttpOnly, Secure, SameSite=Strict** cookie scoped to `/api/v1/auth`. On a 401, one queued silent refresh, then retry. On reload, call `/auth/refresh` to restore the session. | No token in `localStorage` (spec §8 "no insecure token storage"). |
| Role-aware navigation | `/auth/me` returns `permissions[]`. `PermissionGate` and `usePermissions()` hide what the user can't do. The **backend still enforces everything**. | Spec §20. |
| Money | Backend sends decimals as strings. The UI only formats them (`Intl.NumberFormat('en-IN', {style:'currency', currency:'INR'})`). Totals shown in POS come from the backend draft-recalculate endpoint, never client-side math. | Single source of truth for tax/discount math. |
| Dates | Display in store timezone (from `/store/profile`). Send `LocalDate` as `YYYY-MM-DD`. | |
| Forms | RHF + Zod schemas mirror backend validation for fast feedback. Backend `ProblemDetail.errors[]` are mapped onto fields. | Spec rule 10, never only frontend. |
| Errors / UX | Global toast for unexpected errors. Inline field errors. `ErrorState` with retry. Skeleton loaders. Empty states with a call to action. `ConfirmDialog` for destructive or irreversible actions (complete bill, cancel purchase, adjust stock). | Spec §20 design direction. |
| Accessibility | Semantic HTML, focus management in modals, visible focus rings, labelled inputs, WCAG AA contrast, full keyboard operation of POS. | |

## 4. Billing / POS screen (performance-critical)

- Keyboard-first: `F2` focuses medicine search, `↑/↓/Enter` selects, `+/-` changes quantity, `F9` opens payment, `Ctrl+Enter` completes.
- Search is debounced at 200 ms and hits `GET /medicines/search?q=&forBilling=true`. It returns active medicines with **available quantity and nearest expiry** (one aggregate query) so the cashier sees stock immediately.
- The cart is a server-side **draft bill**. Each change calls `PUT /bills/{id}/lines` and the backend returns recalculated totals and FEFO allocation preview. On a slow network, optimistic UI is used for quantity only, and totals are shown as "updating…".
- Completion sends an `Idempotency-Key`. On a network error the UI retries with the same key. Success navigates to the invoice view with Print/PDF buttons.
- Held bills: multiple open drafts per cashier (tabs).

## 5. Pages (spec §20) → routes

| Route | Page | Permission |
|---|---|---|
| `/login` | Login (+ "Sign in with Google" if enabled) | public |
| `/setup` | First-run store + owner setup (only when no users exist) | public, one-time |
| `/` | Dashboard (role-specific widgets) | DASHBOARD_OPERATIONAL |
| `/medicines`, `/medicines/new`, `/medicines/:id`, `/medicines/:id/edit` | Listing, add/edit, details | MEDICINE_READ / MEDICINE_WRITE |
| `/inventory`, `/inventory/batches`, `/inventory/low-stock`, `/inventory/expiry`, `/inventory/movements` | Inventory, batch mgmt, low stock, expiry, history | INVENTORY_READ |
| `/suppliers`… | Supplier management | SUPPLIER_READ |
| `/purchases`, `/purchases/new`, `/purchases/:id`, `/purchases/:id/receive` | Purchases & receiving | PURCHASE_READ / PURCHASE_RECEIVE |
| `/customers`… | Customers | CUSTOMER_READ |
| `/billing` | POS | BILL_CREATE |
| `/sales`, `/sales/:id` | Sales history, invoice details | BILL_READ_OWN / BILL_READ_ALL |
| `/reports` | Reports | REPORT_SALES |
| `/notifications` | Notifications | NOTIFICATION_READ |
| `/employees` | Employee management | USER_MANAGE |
| `/assistant` | AI assistant | AI_CHAT |
| `/profile` | Profile, change password, linked Google account | authenticated |
| `/settings` | Store profile, tax categories, thresholds | SETTINGS_WRITE |

## 6. Testing

- **Unit/component (Vitest + RTL):** design-system components, money/date utils, form validation (each Zod schema, valid and invalid).
- **API integration (MSW):** each feature's query hooks against MSW handlers **generated from OpenAPI examples**. Covers error mapping, the 401 → refresh → retry flow, and pagination.
- **Critical workflows (RTL + MSW):** POS add/remove/complete, purchase receiving, login.
- **E2E (Playwright)** against the docker-compose stack with a seeded DB: see 08-testing-strategy.md.

MSW mocks are a **development and test tool only**. No feature is "done" until it works against the real backend (spec §1 "no mock implementations as final features").
