# 08 — Testing Strategy

Status: **[PROPOSED]**. Today the repository has one test (`contextLoads`), and it **fails** for lack of a datasource (verified 2026-11-26, see 07 §2).

## 1. Layers

| Layer | Tooling | Scope | Runs |
|---|---|---|---|
| Unit | JUnit 6, Mockito, AssertJ | Pure domain logic: `BillingCalculator`, `FefoAllocator`, `ReorderService` formula, purchase status transitions, money rounding, validators | every build, < 10 s |
| Slice | `@WebMvcTest` + Spring Security test | Controller validation, error mapping (`ProblemDetail`), **auth matrix** (401/403/2xx) | every build |
| Persistence | `@DataJpaTest` + **Testcontainers PostgreSQL** (`pgvector/pgvector:pg17`) | Flyway migrations apply cleanly, constraints (CHECKs, partial unique indexes), native/aggregate queries, trigram search | every build |
| Integration | `@SpringBootTest` + Testcontainers (Postgres, later Redis/Kafka) + MockMvc | Full flows through HTTP with real DB and transactions | every build (Kafka tests in a separate Maven profile) |
| Architecture | Spring Modulith `ApplicationModules.verify()` or ArchUnit | No cross-module repository access, no cycles, no entity in controller signatures | every build |
| Frontend unit/component | Vitest, RTL | Components, Zod schemas, utils | every build |
| Frontend API integration | Vitest + MSW (handlers from OpenAPI examples) | Query hooks, 401→refresh→retry, error-to-field mapping | every build |
| E2E | Playwright against `docker compose --profile full` with seeded data | Spec §22 end-to-end list | CI on `develop`/PRs to `main`, nightly |
| AI | Fake `ChatModel` + real tools/services | Tool authorization and orchestration, see 06 §9 | every build. Live-LLM tests tagged and manual |
| Performance (Phase 11) | k6 or Gatling | POS search p95 < 300 ms, sale completion p95 < 500 ms at 20 concurrent cashiers, dashboard p95 < 800 ms on 1 year of synthetic data (~150k bills) | pre-release |

Shared test infrastructure: a singleton-container base class (one Postgres per JVM), `TestDataFactory` builders, a `MutableClock` bean for expiry and "today" logic, and `@WithMockPermissions("BILL_CREATE")` for security tests.

## 2. Critical scenarios (spec §22) → concrete tests

| # | Scenario | Test |
|---|---|---|
| 1 | Expired medicine cannot be sold | Integration: batch expiry = store-yesterday → complete → 422 `BATCH_EXPIRED`, stock unchanged. Also checks the override-batch path and the `block_sale_within_days_of_expiry` setting. Also a case where the nightly job has **not** run. |
| 2 | Insufficient stock | 422 `INSUFFICIENT_STOCK`. No bill_item, movement or invoice number consumed. |
| 3 | Concurrent sales cannot oversell | Testcontainers: batch with 10 units. 20 threads (`ExecutorService` + `CountDownLatch` start gate) each complete a separate draft for 1 unit → exactly 10 succeed, 10 fail with `INSUFFICIENT_STOCK`, final qty 0, and the batch's movement ledger sums to 0 (+10 received, −10 sold). Repeated 20× in a loop. Variant: two medicines locked in opposite order → no deadlock (ordered locking). |
| 4 | Failed transactions leave no inconsistency | Inject a failure after the stock decrement (test-only `@MockitoSpyBean` on the invoice-sequence service throwing) → bill still DRAFT, batch qty unchanged, no payment rows, sequence not advanced. |
| 5 | Duplicate receiving | Same `Idempotency-Key` twice → one receipt, one movement, same response. Different key but quantity exceeding the ordered quantity → 422. Parallel receipts on the same purchase → serialised by lock, total ≤ ordered. |
| 6 | Unauthorized users | Generated matrix test: for every endpoint × role → expected status from the permission matrix table (a single source YAML that also drives the docs table). |
| 7 | AI tools respect permissions | Each tool × each role with a real SecurityContext. CASHIER denied all. PHARMACIST denied sales/purchase tools. Denial recorded in `ai_tool_invocation` + `audit_log`. |
| 8 | AI cannot execute business-changing operations | Reflection test: no `@Tool` method resides in a class that has `@Transactional(readOnly=false)` write paths. All tools are annotated `@Transactional(readOnly = true)`. Scripted-model test asking to "create a purchase order" → no write tool exists, so DB row counts are unchanged. |

Additional invariants (property-style tests): `batch.current_quantity == Σ movements`; `bill.grand_total == Σ line_total + round_off`; `purchase.received_total == Σ receipt line values`; invoice numbers strictly sequential per FY with no gaps across 1,000 completions.

## 3. Mapping existing acceptance criteria

`docs/05-acceptance-criteria.md` defines AC-001 … AC-058. Each AC gets at least one test, named `AC_xxx_y_<description>` (e.g. `AC_015_4_rejectsExpiryBeforeManufacturing`). A small script lists ACs without a matching test name, and that report is included in each phase summary.

Gap: ACs are missing for US-050–055 (AI), US-059–060 (audit/security) and US-005–007 (employee management). **[PROPOSED]** Add them in an addendum file `docs/05a-acceptance-criteria-addendum.md` (new file, existing doc untouched) at the start of Phases 2 and 9.

## 4. CI gates

`mvn verify` (unit + slice + Testcontainers integration + architecture) · `npm run lint && npm run typecheck && npm test -- --run && npm run build` · OpenAPI drift check (generated TS types must match the committed ones) · Docker image builds · E2E on PRs to `main`. JaCoCo report, starting at a 70% line-coverage gate on `application`/`domain` packages and raised over time. Coverage is a signal; the critical-scenario tests are mandatory.
