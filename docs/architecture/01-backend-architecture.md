# 01 — Backend Architecture (Modular Monolith)

Status: **[PROPOSED]**. The repository currently contains only the Initializr application class (see 00-phase0-audit-report.md).

## 1. System context

```mermaid
flowchart LR
    subgraph Client
      SPA[React SPA<br/>Vite build]
    end
    subgraph Backend["Spring Boot 4.1 modular monolith (single deployable JAR)"]
      API[REST /api/v1]
      MODS[Business modules]
      AI[ai module<br/>LangChain4j]
    end
    PG[(PostgreSQL 17<br/>+ pg_trgm + pgvector)]
    R[(Redis)]
    K[[Kafka - optional profile]]
    LLM[LLM provider<br/>Ollama local / hosted]
    SPA -- HTTPS JSON, Bearer JWT --> API
    API --> MODS
    API --> AI
    MODS --> PG
    MODS --> R
    MODS -- outbox relay --> K
    AI -- typed tools --> MODS
    AI --> LLM
    AI -- vectors --> PG
```

**Why a modular monolith (ADR-001):** two developers, one store, strong transactional coupling between billing and inventory. A single DB transaction is the simplest correct way to keep bill, payment and stock consistent. Microservices would need sagas for the same guarantee. Module boundaries are enforced in code (package rules + architecture tests), so a module such as `notification` or `ai` *can* be extracted later, as the vision doc (§5) requires.

## 2. Package layout

Base package: **`com.medassist`** **[CONFIRM]**. The Initializr created `com.medassist.medassist` (a duplicated segment). Moving the single class now costs nothing, while moving 300 classes later is expensive. The alternative is to keep `com.medassist.medassist` as the root. Either works; the spec's layout shows `com/medassist/`.

```
com.medassist
├── MedassistAiApplication.java
├── common/            # shared kernel: errors, paging DTOs, money utils, clock, security helpers, audit API
│   ├── api/           # ApiError/ProblemDetail factory, PageResponse<T>, GlobalExceptionHandler
│   ├── domain/        # Money/Quantity helpers, BusinessException hierarchy, StoreClock
│   ├── persistence/   # BaseEntity (audit columns), JPA auditing config
│   ├── security/      # CurrentUser accessor, Permission constants
│   └── config/        # Jackson, OpenAPI, CORS, time
├── identity/          # login, refresh, logout, JWT issuing, OAuth2 linking, password policy
├── user/              # employee management (CRUD, activation, role assignment)
├── store/             # store profile, business settings, tax categories   (new module; see note)
├── medicine/          # medicine, category, manufacturer, active ingredient
├── inventory/         # batch, stock movement, adjustments, FEFO allocator, alerts, expiry job
├── supplier/
├── purchase/          # purchase, items, receipts (GRN), supplier payments
├── customer/
├── billing/           # bill drafts, BillingCalculator, completion, invoice numbering, PDF, returns
├── payment/           # bill payment recording & payment policy (see note)
├── dashboard/         # read-only aggregation queries (reports)
├── notification/      # in-app notifications, listeners for domain events
├── audit/             # audit_log writer + query API
└── ai/                # chat, conversations, tools, RAG ingestion & retrieval, guardrails
```

Inside each module:

```
<module>/
├── api/            # @RestController + request/response DTOs (records) + validation annotations
├── application/    # @Service use-case classes, @Transactional boundaries, @PreAuthorize
├── domain/         # JPA entities, domain rules, domain events, module-specific exceptions
├── infrastructure/ # Spring Data repositories, native queries, external adapters
└── <Module>Api.java  # (optional) public facade interface other modules may call
```

**Module rules:**
1. A module may call another module **only** through its public facade (`InventoryApi`, `MedicineQueryApi`, …) or by listening to its published domain events. It never touches another module's repositories or entities. Verified by Spring Modulith `ApplicationModules.verify()` or ArchUnit (decision in Phase 1).
2. Entities never leave the module. Controllers return DTOs (spec §6).
3. Cross-module references in JPA are by **ID** (`Long medicineId`), not `@ManyToOne` across modules. FK constraints still exist in the DB. This keeps modules extractable and avoids accidental lazy-loading across boundaries. Inside a module, normal JPA associations are used (`Purchase` → `PurchaseItem`).
4. Constructor injection only. Lombok is limited to `@Getter`, `@RequiredArgsConstructor` and `@Slf4j`. No `@Data` on entities (broken `equals/hashCode` with JPA).

**Notes on spec module list:**
- `store` is added (store profile, GSTIN, settings, tax categories). The spec puts configurable thresholds and GST "somewhere", and a dedicated module avoids scattering them.
- `payment` is kept thin: payment-method enums, `PaymentPolicy` (full / partial / credit) and recording. Recording a bill payment happens **inside** billing's completion transaction via a direct call to the payment facade (same transaction), not via events. Payment and stock must commit atomically.

## 3. Key dependency directions

```mermaid
flowchart TD
    billing --> inventory
    billing --> medicine
    billing --> customer
    billing --> payment
    billing --> store
    purchase --> inventory
    purchase --> supplier
    purchase --> medicine
    inventory --> medicine
    inventory --> store
    dashboard -. read-only queries .-> billing & inventory & purchase
    notification -. events .-> inventory & purchase & billing
    ai --> inventory & billing & purchase & dashboard & medicine
    all[every module] --> common
    all --> audit
```

No cycles. `inventory` doesn't know about `billing` or `purchase`. They call `InventoryApi.receive(...)` / `InventoryApi.allocateAndIssue(...)` with a `StockReference(type, id, lineId)`.

## 4. Cross-cutting design

| Concern | Design | Why |
|---|---|---|
| Error format | RFC 9457 `ProblemDetail` (native in Spring 7) with extensions `code`, `errors[]` (field, message), `traceId`. One `@RestControllerAdvice`. | Standard, machine-readable, and one format for validation, business and security errors (spec §21). |
| Exceptions | `BusinessException(code, httpStatus)` subclasses: `NotFoundException` (404), `ConflictException` (409, duplicates, state transitions), `BusinessRuleViolationException` (422, expired batch, insufficient stock, price > MRP), `ForbiddenOperationException` (403). | Stable error codes like `BATCH_EXPIRED` and `INSUFFICIENT_STOCK` that the frontend can map to UX. |
| Validation | Bean Validation on request DTOs (syntax). Business rules in services (semantics). DB constraints as the final net. | Spec rule 10, never only frontend. |
| Transactions | `@Transactional` on application-service methods only. Read services use `readOnly = true`. No transactions in controllers. | Clear boundaries (spec §14). |
| Time | Inject `java.time.Clock`. `StoreClock.today()` uses `store_profile.timezone`. | Deterministic tests for expiry/"today's sales". |
| Money | `BigDecimal`, scale 2, `RoundingMode.HALF_UP`, centralised in `MoneyMath`. JSON serialises BigDecimal **as string**. | Avoid JS float precision loss on the frontend. |
| IDs in API | Numeric IDs for business documents (authorisation is permission-based, single store). UUID for conversations. | |
| Pagination | `page` (0-based), `size` (default 20, max 100), `sort=field,dir` with a per-endpoint whitelist. Response `{content, page:{number,size,totalElements,totalPages}}`. | Spring Data `PagedModel` shape, stable contract. Whitelisted sort prevents arbitrary-column sorting. |
| Idempotency | `Idempotency-Key` header (UUID) on bill completion, purchase receipt, payment recording. Stored in unique columns. Replay returns the original result. | Counter networks are flaky, and double-clicks happen. |
| Logging | Boot 4 structured JSON logging (ECS) in non-dev profiles. MDC `traceId`, `userId`. Never log tokens, passwords, full prompts with PII. | Centralised logging (spec §23). |
| Observability | Actuator: `health` (liveness/readiness groups incl. DB, Redis), `info`, `metrics`, `prometheus` (authenticated). Micrometer timers on sale completion and AI calls. | |
| Configuration | `application.yml` + `application-{dev,test,prod}.yml`. All secrets via env vars (`${DB_PASSWORD}`). `.env.example` documents them. | Spec says YAML. Repo currently has `.properties` (see audit). |
| Caching (Phase 8) | Spring Cache over Redis for catalog lookups and dashboard summaries (TTL 60 s, evict on write). **Never** for stock quantities used in sale validation. | Spec §18. |
| Events | Phase 7: in-process `ApplicationEventPublisher` + `@TransactionalEventListener(AFTER_COMMIT)`. Phase 8: transactional outbox (Modulith registry or own table) → Kafka topics. Consumers are idempotent (`processed_event`). | Reliable delivery without dual-write (spec §16, §19). |
| Scheduling | `@Scheduled` nightly expiry/low-stock evaluation (store timezone). ShedLock if more than one instance is ever deployed. | |

## 5. Kafka — justification and limits (ADR-007)

Honest assessment: **a single-store monolith does not *need* Kafka**. In-process events plus an outbox table already give reliability. Running Kafka on AWS (MSK ≈ hundreds of USD per month) is disproportionate for one store.

**[PROPOSED]** Kafka is implemented behind a `messaging.kafka.enabled` flag, with real, non-demo uses:
1. Notification fan-out (`LowStockDetected`, `BatchExpiryDetected`, `PurchaseReceived`) → notification consumer.
2. Knowledge-document indexing pipeline (`KnowledgeDocumentUploaded` → embedding worker), which is slow work you don't want on the request thread.
3. Analytics/event history for future multi-store aggregation.

With the flag off, the same outbox rows are relayed to in-process listeners. Production deployment decides whether Kafka is used **[CONFIRM in Phase 11]**.

## 6. Architecture decision records (summary)

| ADR | Decision | Alternatives rejected | Reason |
|---|---|---|---|
| 001 | Modular monolith | Microservices | Atomic bill+stock transaction, team of 2 |
| 002 | Keep Spring Boot 4.1 / Java 17 | Downgrade to 3.5, upgrade to Java 21 | 3.5 is EOL. Java 21 is optional later (virtual threads), no blocker |
| 003 | Spring Security resource server + Nimbus for JWT | JJWT | Native, no extra dependency drift |
| 004 | Opaque, hashed, rotating refresh tokens in DB + HttpOnly cookie | JWT refresh tokens, localStorage | Revocable. Reuse detection. XSS can't read it |
| 005 | Pessimistic row locks on batches + DB CHECK constraints | Optimistic retry only | Hot rows at the counter. Deterministic behaviour, no retry storms |
| 006 | `bill_line` + per-batch `bill_item`; `purchase_receipt` entity | Spec's single-level items | Partial receipts and FEFO splits need it |
| 007 | Kafka optional behind outbox | Kafka mandatory | Cost/benefit for a single store |
| 008 | LangChain4j core with manual config, own pgvector store | LC4J beta starters, LC4J pgvector beta, Spring AI | Stability on Boot 4.1. Schema owned by Flyway. No duplicate frameworks |
| 009 | Tax-inclusive pricing, GST back-calculated, snapshot rates per line | Tax added on top | MRP is tax-inclusive in India |
| 010 | Deterministic reorder calculation in Java; LLM only explains it | LLM computes reorder quantities | Numbers must be auditable and reproducible |
| 011 | Permission-based authorities (`hasAuthority('BILL_CREATE')`), roles map to permissions | `hasRole` checks scattered in code | One matrix, testable, the AI tools reuse it |
