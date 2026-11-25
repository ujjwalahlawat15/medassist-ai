# 09 — Implementation Roadmap

Status as of 2026-11-26: **Phase 0 complete (documentation only), awaiting approval.** No phase after 0 has started.

Each phase is independently testable and ends with a demo against a real PostgreSQL database plus the phase report required by the master spec §30 (tests run, actual results, files changed, open issues, roadmap update).

Legend: **D1** = Developer 1 (backend, DB, security, AI, DevOps) · **D2** = Developer 2 (frontend, UI/UX, frontend tests).

## Phase overview

```mermaid
gantt
    dateFormat  YYYY-MM-DD
    axisFormat  %d %b
    title Indicative plan (2 developers, ~1 phase per 1–2 weeks)
    section Core MVP (Release 1)
    P1 Foundation               :p1, 2026-12-01, 7d
    P2 Identity & Security      :p2, after p1, 10d
    P3 Medicine & Batch         :p3, after p2, 8d
    P4 Inventory                :p4, after p3, 8d
    P5 Supplier & Purchase      :p5, after p4, 10d
    P6 Customer & Billing       :p6, after p5, 14d
    P7 Dashboard & Notifications:p7, after p6, 8d
    section Release 2
    P8 Redis/Kafka/Outbox       :p8, after p7, 8d
    P9 AI Assistant & Tools     :p9, after p8, 12d
    P10 RAG & Agent workflows   :p10, after p9, 12d
    section Release 3
    P11 Production readiness    :p11, after p10, 12d
```

Dates are indicative only. They assume part-time capacity and will be re-baselined after Phase 1.

---

## Phase 0 — Audit & Architecture ✅ (this deliverable)
Deliverables: `docs/architecture/00`–`10`. No code, POM or config changes.
**Exit:** human approval of the architecture plus answers to the open questions in 00-phase0-audit-report.md §6.

## Phase 1 — Foundation
| D1 (backend/devops) | D2 (frontend) |
|---|---|
| Branching: create `develop` (with approval) and protect `main` | `frontend/` via Vite React-TS template, Tailwind 4, ESLint/Prettier, Vitest, path aliases |
| Base package decision (move to `com.medassist` if approved) | AppShell layout, routing skeleton, design tokens, base components (Button, Input, DataTable, Modal, Toast, EmptyState, ErrorState, Skeleton) |
| `application.properties` → `application.yml` + profiles `dev/test/prod` (with approval) | Axios client + error normaliser for ProblemDetail, TanStack Query provider |
| Dependencies: Flyway starter, springdoc 3.x, (Modulith spike), Testcontainers | `openapi-typescript` pipeline (generates from the backend) |
| `V1`/`V2` migrations: extensions, store_profile, business_setting, audit_log (+ append-only trigger) | `/health` status page proving FE↔BE wiring |
| `common`: ProblemDetail handler, BusinessException hierarchy, PageResponse, MoneyMath, StoreClock, JSON BigDecimal-as-string, CORS, correlation-id filter, structured logging | |
| Temporary security config: permit `/actuator/health` and OpenAPI in dev, deny everything else | |
| `docker-compose.yml` with profiles (core: postgres+redis), `.env.example`, `.gitignore` update (`.env`, `frontend/node_modules`, `hs_err_pid*.log`) | |
| GitHub Actions: backend `mvn verify`, frontend lint/typecheck/test/build | |
| Fix `contextLoads` with a Testcontainers test config | |

**Acceptance:** backend starts against Compose Postgres. Flyway migrates. `/actuator/health` UP, including db. Frontend starts and shows backend health. `mvn verify` and `npm test` pass in CI. OpenAPI UI is reachable in dev.

## Phase 2 — Identity & Security
| D1 | D2 |
|---|---|
| `V3`/`V4`: identity tables + seeded roles/permissions/matrix | Login page, first-run setup wizard |
| Setup endpoint (first OWNER), login, refresh rotation + reuse detection, logout/logout-all, `/auth/me`, change password, lockout, rate limiting | Auth context (in-memory access token), silent refresh interceptor, protected routes, `PermissionGate` |
| `SecurityFilterChain` (resource server JWT), `@EnableMethodSecurity`, security_version check | Employee management pages (list, create, edit role, activate/deactivate, reset password) |
| User module: employee CRUD, last-OWNER protection | Profile page + change password |
| Audit for auth events | Tests: login form, refresh flow (MSW), permission-based nav |
| Optional Google OIDC behind a flag (can slip to Phase 11 if time is short) | |
| Tests: auth integration, refresh reuse, lockout, **permission-matrix test harness** | |

**Acceptance:** end-to-end login/refresh/logout works in the browser. Every protected endpoint enforces roles (matrix test green). AC-001–AC-004 pass.

## Phase 3 — Medicine & Batch
| D1 | D2 |
|---|---|
| `V5` catalog + `V6` inventory tables (batch, movement, adjustment) | Medicine list (search, filters, pagination), add/edit form (Zod), details page |
| Medicine/category/manufacturer/ingredient/tax-category CRUD, trigram search, composition search, deactivation | Category/manufacturer/ingredient management dialogs |
| Batch creation (manual/opening stock) with all validation rules (dates, prices ≤ MRP, uniqueness) creating an `OPENING_STOCK` movement | Batch management UI per medicine |
| Tests: AC-008–AC-017 | Tests: form validation, list query hooks |

**Acceptance:** medicine and batch workflows work with real DB records. AC-008–AC-017 green.

## Phase 4 — Inventory
| D1 | D2 |
|---|---|
| `InventoryApi`: receive / issue (FEFO allocator) / adjust / write-off / block, all with pessimistic locks + movements | Inventory overview, batch-level stock, low-stock, out-of-stock, expiry pages (filters by window) |
| Low-stock/out-of-stock/expiring/expired queries (store timezone) | Stock adjustment dialog (reason required), movement history table |
| `inventory_alert` evaluation (nightly `@Scheduled` + on-change), dedup | |
| Tests: concurrency (scenario 3 at the inventory level), ledger invariant, AC-018–AC-024 | |

**Acceptance:** stock calculations correct and tested, including concurrency.

## Phase 5 — Supplier & Purchase
| D1 | D2 |
|---|---|
| `V7`: supplier, purchase, items, receipts, payments | Supplier pages, purchase list/filters |
| Purchase lifecycle, totals (tax-exclusive supplier pricing, free units), receipt with batch create/merge rules, idempotency | Purchase create/edit (multi-line grid), order action |
| Supplier payments, outstanding, void, cancel/short-close | **Receiving screen** (per-line batch entry, partial receipt) |
| `PurchaseReceived` domain event | Supplier payment dialog, outstanding view |
| Tests: scenario 5, AC-025–AC-034 | Tests: receiving form validation, partial receipt flow |

**Acceptance:** receiving updates inventory correctly. Duplicate receiving can't duplicate stock. Outstanding is correct.

## Phase 6 — Customer & Billing
| D1 | D2 |
|---|---|
| `V8`/`V9`: customer, bill, bill_line, bill_item, bill_payment, invoice_sequence, sales_return | Customer pages (search by name/phone, create inline from POS) |
| Draft bill API, `BillingCalculator` (tax-inclusive GST back-calc, discounts with role limits, round-off) | **POS screen** (keyboard-first, search, cart, held bills, payment split, completion with idempotency) |
| Atomic completion (FEFO, locks, payments, invoice numbering), credit policy per setting | Invoice view + print stylesheet, PDF download |
| PDF invoice (library chosen after licence/compat check) | Sales history with date filters, invoice details |
| Sales history, customer history, sales returns (restock or not) | Returns dialog |
| Tests: scenarios 1–4, AC-035–AC-045, invariants | Tests: POS critical workflow (RTL + MSW), money formatting |

**Acceptance:** the complete real billing workflow passes tests. Invoice PDF is generated with GSTIN, HSN and tax split.

## Phase 7 — Dashboard & Notifications
| D1 | D2 |
|---|---|
| Aggregation queries (today, month, txn count, avg bill, top sellers, purchase summary, outstanding, trend by day) with date filters | Dashboard widgets (Recharts), date range filter, role-specific layout |
| `V10` notification. In-process listeners for LowStock/Expiry/PurchaseReceived, fan-out to users with permission, dedupe keys | Notification bell (unread count polling 60 s), notifications page, mark read |
| Reports endpoints, GST summary | Reports page with CSV export |
| Tests: AC-046–AC-049, AC-056–AC-058, query performance on seeded volume | |

**→ Release 1 (Core MVP) tag** after Phase 7 E2E suite passes.

## Phase 8 — Advanced engineering
D1: Redis cache (catalog, dashboard) with eviction, Redis-backed rate limiting, outbox (Modulith registry or own table) + relay, Kafka topics/consumer groups/retry/DLT behind a flag, idempotent consumers, Testcontainers for Redis/Kafka, structured log shipping config.
D2: Playwright E2E suite (auth, medicine, purchase receiving, billing, payment, invoice, expiry). Accessibility pass. Loading/empty/error-state audit.
**Acceptance:** with Kafka on, notifications still arrive exactly once per condition (consumer idempotency test). Cache never used for sale validation (test).

## Phase 9 — AI assistant & tools
D1: LangChain4j core + provider config, `V12` AI tables, chat endpoint, conversation memory, intent router, all tools of 06 §4 with permission checks + invocation recording, ReorderService + structured output, guardrails, scripted-model tests (scenarios 7–8), Jackson-2 compatibility check (C-1).
D2: Chat UI (conversation list, message stream, tool-trace chips, "data used" panel, disclaimers), reorder suggestions table with "Create draft purchase" (normal confirmation flow).
**Acceptance:** spec §17.3 inventory/expiry/sales/purchase examples answered from real data. Permission matrix enforced for tools.

## Phase 10 — RAG & agentic workflows
D1: `V13` pgvector, document upload/approve/extract/chunk/embed/index pipeline (async), own `EmbeddingStore`, retrieval with visibility filter, source attribution, re-index/delete, prompt-injection suite, golden-set evaluation.
D2: Knowledge-base admin UI (upload, approve, status, re-index), source citation display.
**Acceptance:** recall@5 ≥ 0.8 on the golden set. Injection suite passes. Answers cite sources. Medical-advice requests are refused.

## Phase 11 — Production readiness
D1: Backend/frontend Dockerfiles (multi-stage, non-root, distroless/JRE), compose `full` profile, AWS architecture + IaC proposal, secrets management, RS256 keys, backup/restore runbook + restore test, migration strategy (expand/contract), monitoring/alerts, security review (OWASP ASVS L1 checklist, dependency scan), performance tests, demo data generator.
D2: Production build (CSP, cache headers), error boundary, final UX polish, user guide.
**Deployment to real AWS only after explicit approval.**

Proposed AWS baseline (cost-conscious, one store) **[CONFIRM]**: S3 + CloudFront (SPA) · ECS Fargate (1 task, 1 vCPU/2 GB) or a single EC2 t4g.small · RDS PostgreSQL 17 (db.t4g.micro/small, automated backups 7–14 days, pgvector) · Redis as ElastiCache t4g.micro **or** dropped in prod (in-memory caches + Postgres-backed rate limits) · Kafka **off** in prod unless justified · ALB + ACM (HTTPS) · Secrets Manager · CloudWatch logs/alarms.

---

## Two-developer working agreement

1. **Contract first:** at the start of each phase D1 publishes the OpenAPI for that phase's endpoints (stub controllers returning 501 are allowed *only on a feature branch*). D2 builds against generated types + MSW. Integration happens before the phase closes.
2. **Ownership:** D1 owns `src/`, `pom.xml`, `docker-compose.yml`, `.github/`, `infra/`. D2 owns `frontend/`. Shared: `docs/`, the OpenAPI snapshot. Neither edits the other's area without a PR review by the owner.
3. **Branches:** `main` (releases only, protected) ← `develop` (integration) ← `feature/<phase>-<topic>`. PRs need one review plus green CI. No direct pushes to `main`. Nothing is committed or pushed by the AI without human approval (spec §26).
4. **Parallelisable from day one:** D2 can start the design system and layout in Phase 1 with no backend dependency. Each later phase's UI can proceed against MSW once the OpenAPI snippet is agreed.
5. **Both understand the whole system:** D2 reviews at least one backend PR per phase, D1 reviews the POS and auth PRs.

## Change log
| Date | Change |
|---|---|
| 2026-11-26 | Initial Phase 0 roadmap |
