# 05 — Security Design

Status: **[PROPOSED]**. Today the app has only Spring Security's default auto-configuration: a generated password and no custom chain.

## 1. Authentication

```mermaid
sequenceDiagram
    participant UI as React SPA
    participant API as Spring Boot
    participant DB as PostgreSQL
    UI->>API: POST /api/v1/auth/login {email, password}
    API->>DB: load user (status, lock, hash)
    API->>API: BCrypt verify (cost 12), rate limit by IP+email
    API->>DB: insert refresh_token(hash, family)
    API-->>UI: 200 {accessToken (15 min JWT), user, permissions}<br/>Set-Cookie ma_refresh (HttpOnly, Secure, SameSite=Strict, Path=/api/v1/auth)
    UI->>API: GET /api/v1/... Authorization: Bearer <access>
    Note over UI,API: access token expires
    UI->>API: POST /api/v1/auth/refresh (cookie + X-Requested-With header)
    API->>DB: find by hash → valid? rotate: revoke old, insert new (same family)
    API-->>UI: new access token + new cookie
    Note over API: reused/revoked token presented → revoke entire family, audit SECURITY_REFRESH_REUSE
```

| Item | Decision |
|---|---|
| Password hashing | `BCryptPasswordEncoder(12)` via `DelegatingPasswordEncoder` (algorithm can be upgraded later). Policy: ≥ 10 chars, checked against a small common-password list. |
| Access token | JWT, HS256 with a ≥ 256-bit secret from env (`JWT_SECRET`) in v1. Switch to RS256 with a KMS-held key in prod (**[CONFIRM]**, Phase 11). 15-minute TTL. Claims: `sub` (user id), `email`, `role`, `perms` (permission codes), `ver` (user security version), `jti`. Validated by Spring `oauth2ResourceServer().jwt()`. |
| Permission freshness | `app_user.security_version` increments on role change, deactivation or password change. A cached check (short-TTL lookup) rejects tokens whose `ver` is stale, so deactivation takes effect within seconds rather than 15 minutes. |
| Refresh token | Opaque 256-bit random value, SHA-256 hashed in DB, 7-day TTL (configurable), **rotated on every use**, reuse detection by family. |
| Logout | Revoke current refresh token (or all sessions via `/auth/logout-all`) and clear the cookie. Access tokens expire naturally. |
| CSRF | API is stateless Bearer, so CSRF is disabled for those routes. The **cookie-based** `/auth/refresh` and `/auth/logout` require `SameSite=Strict`, an `Origin` header check against allowed origins, and a custom header (`X-Requested-With: medassist`). |
| Account lockout | 5 failed logins → `locked_until = now + 15 min`. Audited. Generic "invalid credentials" message (no user enumeration, AC-002.2/3). |
| Rate limiting | Login, refresh and register: 10/min per IP and 5/min per email. AI chat: 20/min per user. In-memory buckets in Phase 2, Redis-backed in Phase 8 (multi-instance safe). Returns 429 with `Retry-After`. |
| CORS | Explicit allowed origins from config (`APP_CORS_ORIGINS`), credentials allowed only for the auth paths, no wildcard. |
| Security headers | `Strict-Transport-Security` (prod), `X-Content-Type-Options`, `Referrer-Policy: no-referrer`, a strict CSP on the SPA (served by nginx/CloudFront), `frame-ancestors 'none'`. |

### Registration / onboarding [CONFIRM]
The docs have "User registration" (US-001, UC-001). An open public sign-up in a pharmacy system would let anyone create an account. **Proposal:**
1. **First-run setup**: `POST /api/v1/setup` works **only while zero users exist**. It creates the store profile and the OWNER account. After that it permanently returns 409.
2. All other accounts are **employee onboarding** by OWNER (`POST /api/v1/users`) with a temporary password and forced change on first login.
3. `POST /api/v1/auth/register` from the spec is therefore *not* exposed publicly. AC-001.x (duplicate email, invalid email, hashed password) apply to setup and onboarding.

### Optional Google OAuth2 / OIDC
- Disabled unless `GOOGLE_CLIENT_ID`/`GOOGLE_CLIENT_SECRET` are set (`@ConditionalOnProperty`). Local dev works without it.
- Flow: SPA → `/oauth2/authorization/google` → callback handled by Spring Security → the backend looks up `user_identity(provider, sub)`.
  - **Linked:** issue our tokens.
  - **Not linked:** only if `email_verified = true` **and** an *active existing* employee has that exact email **and** the employee has opted in from their profile ("Link Google account" while logged in). Otherwise login is denied. **No auto-provisioning. Role always comes from our DB**, never from Google claims (spec §8).
- Tokens never go in the redirect URL. The callback redirects to the SPA with a one-time code (60 s, single use), which the SPA exchanges via `POST /auth/oauth/exchange`.

## 2. Authorization

- Authorities = **permission codes**. Roles are only bundles of permissions (seeded via Flyway).
- Enforcement in layers:
  1. URL rules in `SecurityFilterChain` (authenticated vs public; actuator restricted).
  2. **`@PreAuthorize("hasAuthority('X')")` on application-service methods**, the authoritative layer. It applies equally to REST calls, scheduled jobs (system principal) and **AI tools** (they call the same services).
  3. Data-scope checks in services, e.g. `BILL_READ_OWN` filters `cashier_id = currentUser`, and AI conversations filter `user_id = currentUser`.
- `@EnableMethodSecurity`. Every controller endpoint has a test asserting 401 (anonymous), 403 (wrong role) and 2xx (right role). That's a generated matrix test (see 08-testing-strategy.md).

### 2.1 Permission matrix [PROPOSED → CONFIRM]

✅ granted · ❌ denied · ◐ restricted scope

| Permission | Description | OWNER | MANAGER | PHARMACIST | CASHIER |
|---|---|:-:|:-:|:-:|:-:|
| USER_READ | List employees | ✅ | ✅ | ❌ | ❌ |
| USER_MANAGE | Create/update/deactivate employees, assign roles | ✅ | ❌ | ❌ | ❌ |
| SETTINGS_READ | Store profile, thresholds | ✅ | ✅ | ✅ | ✅ |
| SETTINGS_WRITE | Change store profile, tax categories, thresholds | ✅ | ❌ | ❌ | ❌ |
| MEDICINE_READ | Search/view medicines | ✅ | ✅ | ✅ | ✅ |
| MEDICINE_WRITE | Create/update medicines, categories, manufacturers, ingredients | ✅ | ✅ | ✅ | ❌ |
| MEDICINE_STATUS | Activate/deactivate medicine | ✅ | ✅ | ✅ | ❌ |
| BATCH_WRITE | Create/edit batch (pricing, dates) outside purchase flow | ✅ | ✅ | ✅ | ❌ |
| INVENTORY_READ | Stock, batches, low stock, expiry, movements | ✅ | ✅ | ✅ | ◐ (available qty only, via billing search) |
| INVENTORY_ADJUST | Adjustments, damage, opening stock | ✅ | ✅ | ✅ | ❌ |
| INVENTORY_WRITE_OFF | Write off expired stock | ✅ | ✅ | ✅ | ❌ |
| FEFO_OVERRIDE | Sell from a non-FEFO batch (reason required, audited) | ✅ | ✅ | ✅ | ❌ |
| BATCH_BLOCK | Block/unblock a batch (recall, quality) | ✅ | ✅ | ✅ | ❌ |
| SUPPLIER_READ | View/search suppliers | ✅ | ✅ | ✅ | ❌ |
| SUPPLIER_WRITE | Create/update/deactivate suppliers | ✅ | ✅ | ❌ | ❌ |
| PURCHASE_READ | View purchases | ✅ | ✅ | ✅ | ❌ |
| PURCHASE_WRITE | Create/edit/order purchases | ✅ | ✅ | ❌ | ❌ |
| PURCHASE_RECEIVE | Receive goods (GRN) | ✅ | ✅ | ✅ | ❌ |
| PURCHASE_CANCEL | Cancel / short-close purchase | ✅ | ✅ | ❌ | ❌ |
| SUPPLIER_PAYMENT_READ | View supplier payments & outstanding | ✅ | ✅ | ❌ | ❌ |
| SUPPLIER_PAYMENT_WRITE | Record / void supplier payments | ✅ | ✅ | ❌ | ❌ |
| CUSTOMER_READ | Search/view customers | ✅ | ✅ | ✅ | ✅ |
| CUSTOMER_WRITE | Create/update customers | ✅ | ✅ | ✅ | ✅ |
| CUSTOMER_HISTORY_READ | Customer purchase history | ✅ | ✅ | ✅ | ❌ |
| BILL_CREATE | Create drafts, complete sales | ✅ | ✅ | ✅ | ✅ |
| BILL_READ_OWN | See own bills | ✅ | ✅ | ✅ | ✅ |
| BILL_READ_ALL | See all bills / sales history | ✅ | ✅ | ❌ | ❌ |
| BILL_DISCOUNT_ELEVATED | Discount above cashier limit | ✅ | ✅ | ✅ | ❌ |
| SALES_RETURN | Process returns / refunds | ✅ | ✅ | ❌ | ❌ |
| PAYMENT_RECORD | Record bill payments | ✅ | ✅ | ✅ | ✅ |
| INVOICE_READ | View/print/PDF invoices (scope as BILL_READ_*) | ✅ | ✅ | ✅ | ✅ |
| DASHBOARD_OPERATIONAL | Sales counts, stock & expiry widgets | ✅ | ✅ | ◐ (inventory widgets only) | ❌ |
| DASHBOARD_FINANCIAL | Revenue, margins, supplier outstanding | ✅ | ❌ | ❌ | ❌ |
| REPORT_SALES | Sales reports | ✅ | ✅ | ❌ | ❌ |
| REPORT_FINANCIAL | Profit/margin, GST summaries | ✅ | ❌ | ❌ | ❌ |
| NOTIFICATION_READ | Own notifications | ✅ | ✅ | ✅ | ✅ |
| AUDIT_READ | View audit log | ✅ | ❌ | ❌ | ❌ |
| AI_CHAT | Use the assistant | ✅ | ✅ | ✅ | ❌ |
| AI_TOOL_INVENTORY | Inventory/expiry tools | ✅ | ✅ | ✅ | ❌ |
| AI_TOOL_SALES | Sales/analytics tools | ✅ | ✅ | ❌ | ❌ |
| AI_TOOL_PURCHASE | Purchase/outstanding/reorder tools | ✅ | ✅ | ❌ | ❌ |
| AI_KNOWLEDGE_QUERY | Medicine knowledge (RAG) | ✅ | ✅ | ✅ | ❌ |
| AI_KNOWLEDGE_MANAGE | Upload/approve/re-index documents | ✅ | ❌ | ✅ | ❌ |

Assumptions encoded above that need confirmation: Manager has no financial reports or employee management (spec §4), the Cashier has no AI access, and the Pharmacist can override FEFO and receive goods but cannot create purchases.

## 3. Audit logging
Audited actions (write through `AuditService` in the same transaction as the change, or `REQUIRES_NEW` for failures and denials):
login success/failure/lockout, refresh-token reuse, logout-all, user created/role changed/deactivated, OAuth link/unlink, settings changes, medicine deactivation, price changes on batches, stock adjustment/write-off/block, FEFO override, purchase ordered/received/cancelled, supplier payment recorded/voided, bill completed/cancelled, sales return, discount above limit, every AI tool call that was **denied** (successes go to `ai_tool_invocation`).

## 4. Secrets & data protection
- No secrets in the repo. `.env.example` holds placeholders only. Production uses AWS Secrets Manager / SSM Parameter Store injected as env vars.
- DB: separate migration role (DDL) vs application role (DML, no DDL, no `UPDATE/DELETE` on `audit_log`).
- PII minimisation: customer name/phone only. Logs mask phone numbers (`98XXXXXX21`). AI prompts sent to hosted providers exclude customer PII by tool design: tools return aggregates or medicine-level data, not customer records.
- Backups encrypted (RDS automated backups + snapshot), TLS everywhere in prod.

## 5. Threats → controls (summary)
| Threat | Control |
|---|---|
| Credential stuffing | Rate limits, lockout, BCrypt |
| Stolen access token | 15-min TTL, security_version revocation |
| Stolen refresh token | HttpOnly cookie, rotation + reuse detection, logout-all |
| XSS | React escaping, no `dangerouslySetInnerHTML` (AI markdown rendered with a sanitiser), CSP |
| CSRF on cookie endpoints | SameSite=Strict + Origin check + custom header |
| IDOR | Permission + scope checks in services, tested |
| Privilege escalation | Role only changed by OWNER. OAuth role ignored. Last OWNER can't be deactivated or demoted |
| Mass assignment | Explicit request DTOs, no entity binding |
| SQL injection | JPA parameters, whitelisted sort fields, AI never generates SQL |
| Prompt injection / AI abuse | See 06-ai-architecture.md §7 |
