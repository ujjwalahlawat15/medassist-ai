# 03 — Database Design (PostgreSQL)

Status: **[PROPOSED]**. Nothing here exists in the repository yet. There are no entities and no migrations.
The schema will be created by Flyway migrations, phase by phase (see 09-implementation-roadmap.md).

## 1. Global conventions

| Rule | Decision | Why |
|---|---|---|
| Database | PostgreSQL 17 with extensions `pg_trgm`, `vector` (pgvector), `citext` | Trigram gives fast partial/fuzzy name search. pgvector keeps RAG in the same transactional DB (no extra infra). `citext` gives case-insensitive unique emails/names. |
| Primary keys | `BIGINT` from a per-table **sequence** (`GenerationType.SEQUENCE`, `allocationSize = 50`). AI conversations and outbox events use `UUID`. | `IDENTITY` disables Hibernate JDBC batching, and bills/purchases insert many child rows. UUIDs are used where IDs are user-visible and owned per user (conversations), to avoid enumeration. |
| Money | `NUMERIC(14,2)` for amounts. `NUMERIC(14,4)` for unit costs that come from pack ÷ pack-size division. Java `BigDecimal` only. | Spec rule 1–3. Four decimals keep unit-cost rounding error below a paisa per line. |
| Percentages / rates | `NUMERIC(5,2)` (e.g. GST 12.00, discount 5.50) | |
| Quantities | `INTEGER` in **base units** (tablet, capsule, ml-bottle, tube…) | Avoids fractional stock. Pack-level display is derived using `medicine.pack_size`. Supports loose-strip sales. **[CONFIRM]** see §6. |
| Business dates | `DATE` (`LocalDate`): expiry, manufacturing, invoice date, payment date | |
| Timestamps | `TIMESTAMPTZ` (`Instant`), stored UTC. Store timezone (`Asia/Kolkata`) is held in `store_profile.timezone` and used for "today"/"this month" boundaries. | Spec rule 4–5. |
| Soft delete | No `DELETE` on business records. `active BOOLEAN` / status enums only. FK `ON DELETE RESTRICT` everywhere except pure child-of-aggregate rows (e.g. `knowledge_chunk`). | Spec rule 8. Historical invoices must survive deactivation. |
| Enums | `VARCHAR(32)` + `CHECK (col IN (...))`, mapped with `@Enumerated(STRING)` | Readable, and new values can be added via migration without PostgreSQL enum-type pain. |
| Auditing columns | `created_at`, `updated_at`, `created_by`, `updated_by` on mutable master data | Spring Data JPA auditing. |
| Optimistic locking | `version BIGINT` on all mutable aggregates | Protects concurrent edits of medicine, supplier, purchase and bill drafts. |
| Pessimistic locking | `SELECT … FOR UPDATE` on `batch` rows (ordered by `id`) during sale completion, receiving and adjustment. Also on `invoice_sequence` and `purchase` rows during receipt/payment. | Stock correctness under concurrency (spec §11, critical scenario 3). Ordering by id prevents deadlocks. |
| Last line of defence | `CHECK (current_quantity >= 0)` on `batch`, `CHECK (paid_total <= …)` on purchase/bill | Even a buggy code path cannot persist negative stock or overpayment. |
| Naming | snake_case, singular table names, `fk_<table>_<col>`, `uk_…`, `ix_…`, `ck_…` | |

## 2. ER diagram — overview (relationships)

```mermaid
erDiagram
    ROLE ||--o{ APP_USER : "assigned to"
    ROLE ||--o{ ROLE_PERMISSION : grants
    PERMISSION ||--o{ ROLE_PERMISSION : "granted by"
    APP_USER ||--o{ REFRESH_TOKEN : owns
    APP_USER ||--o{ USER_IDENTITY : "linked external login"

    MANUFACTURER ||--o{ MEDICINE : makes
    MEDICINE_CATEGORY ||--o{ MEDICINE : classifies
    TAX_CATEGORY ||--o{ MEDICINE : "taxed as"
    MEDICINE ||--o{ MEDICINE_INGREDIENT : contains
    ACTIVE_INGREDIENT ||--o{ MEDICINE_INGREDIENT : "part of"

    MEDICINE ||--o{ BATCH : "stocked as"
    BATCH ||--o{ STOCK_MOVEMENT : "changed by"
    STOCK_ADJUSTMENT ||--o{ STOCK_MOVEMENT : "references"
    MEDICINE ||--o{ INVENTORY_ALERT : "raises"

    SUPPLIER ||--o{ PURCHASE : "supplies"
    PURCHASE ||--|{ PURCHASE_ITEM : "has lines"
    MEDICINE ||--o{ PURCHASE_ITEM : "ordered"
    PURCHASE ||--o{ PURCHASE_RECEIPT : "received via (GRN)"
    PURCHASE_RECEIPT ||--|{ PURCHASE_RECEIPT_ITEM : "has lines"
    PURCHASE_ITEM ||--o{ PURCHASE_RECEIPT_ITEM : "fulfilled by"
    BATCH ||--o{ PURCHASE_RECEIPT_ITEM : "created/topped-up by"
    PURCHASE ||--o{ SUPPLIER_PAYMENT : "paid by"

    CUSTOMER |o--o{ BILL : "optional (walk-in = null)"
    APP_USER ||--o{ BILL : "cashier"
    BILL ||--|{ BILL_LINE : "cart lines"
    BILL_LINE ||--|{ BILL_ITEM : "FEFO allocations"
    BATCH ||--o{ BILL_ITEM : "sold from"
    BILL ||--o{ BILL_PAYMENT : "paid by"
    BILL ||--o{ SALES_RETURN : "returned via"
    SALES_RETURN ||--|{ SALES_RETURN_ITEM : lines
    BILL_ITEM ||--o{ SALES_RETURN_ITEM : "returned"

    APP_USER ||--o{ NOTIFICATION : receives
    APP_USER ||--o{ AUDIT_LOG : "performed"

    APP_USER ||--o{ AI_CONVERSATION : owns
    AI_CONVERSATION ||--o{ AI_MESSAGE : contains
    AI_CONVERSATION ||--o{ AI_TOOL_INVOCATION : "traced"
    KNOWLEDGE_DOCUMENT ||--o{ KNOWLEDGE_CHUNK : "split into"
```

### Core transactional detail

```mermaid
erDiagram
    MEDICINE {
        bigint id PK
        varchar code UK
        citext brand_name
        bigint manufacturer_id FK
        bigint category_id FK
        bigint tax_category_id FK
        varchar dosage_form
        varchar strength
        int pack_size
        varchar base_unit
        boolean allow_loose_sale
        varchar schedule
        int min_stock_level
        int reorder_quantity
        boolean active
        bigint version
    }
    BATCH {
        bigint id PK
        bigint medicine_id FK
        varchar batch_number
        date manufacturing_date
        date expiry_date
        numeric mrp_per_pack
        numeric selling_price_per_pack
        numeric avg_unit_cost
        int current_quantity
        varchar status
        bigint version
    }
    STOCK_MOVEMENT {
        bigint id PK
        bigint batch_id FK
        bigint medicine_id FK
        varchar movement_type
        int quantity_delta
        int balance_after
        varchar reference_type
        bigint reference_id
        bigint reference_line_id
        text reason
        bigint performed_by FK
        timestamptz occurred_at
    }
    BILL {
        bigint id PK
        varchar invoice_number UK
        varchar status
        varchar payment_status
        bigint customer_id FK
        bigint cashier_id FK
        numeric gross_total
        numeric discount_total
        numeric taxable_total
        numeric cgst_total
        numeric sgst_total
        numeric round_off
        numeric grand_total
        numeric paid_total
        uuid completion_key UK
        timestamptz completed_at
    }
    BILL_ITEM {
        bigint id PK
        bigint bill_id FK
        bigint bill_line_id FK
        bigint batch_id FK
        varchar medicine_name_snapshot
        varchar batch_number_snapshot
        date expiry_snapshot
        varchar hsn_code
        numeric gst_rate
        numeric mrp_per_pack
        numeric selling_price_per_pack
        int pack_size
        int quantity_units
        numeric gross_amount
        numeric discount_amount
        numeric taxable_amount
        numeric cgst_amount
        numeric sgst_amount
        numeric line_total
        int returned_units
    }
    MEDICINE ||--o{ BATCH : ""
    BATCH ||--o{ STOCK_MOVEMENT : ""
    BILL ||--|{ BILL_ITEM : ""
    BATCH ||--o{ BILL_ITEM : ""
```

## 3. Tables by module

### 3.1 identity / user

**role**: `id SMALLINT PK`, `code VARCHAR(32) UK` (OWNER, MANAGER, PHARMACIST, CASHIER), `name`, `description`. Seeded by Flyway, read-only in v1.

**permission**: `id SMALLINT PK`, `code VARCHAR(64) UK` (e.g. `BILL_CREATE`), `module`, `description`. Seeded.

**role_permission**: `(role_id, permission_id) PK`. Seeded. The permission matrix lives in 05-security-design.md.

**app_user**: `id`, `email CITEXT UK NOT NULL`, `password_hash VARCHAR(100) NULL` (null only for Google-only accounts, if allowed), `full_name`, `phone`, `role_id FK NOT NULL`, `status` (ACTIVE / INACTIVE / LOCKED), `failed_login_count INT`, `locked_until TIMESTAMPTZ`, `last_login_at`, `password_changed_at`, `must_change_password BOOLEAN`, `security_version INT` (incremented on role change, deactivation or password change; embedded in JWTs to invalidate them early), audit columns, `version`.
*One role per user* **[PROPOSED]**. For a 3–10 person store, multi-role adds UI and authorization complexity without benefit. OWNER already holds every permission.

**refresh_token**: `id`, `user_id FK`, `token_hash CHAR(64) UK` (SHA-256 of an opaque 256-bit random token; the raw token is never stored), `family_id UUID` (rotation chain), `issued_at`, `expires_at`, `revoked_at`, `revoke_reason`, `replaced_by_id FK self`, `created_ip`, `user_agent`. Indexes: `ix_refresh_token_user`, `ix_refresh_token_family`.
Reuse of a rotated token revokes the whole family (theft detection).

**user_identity** (optional Google login): `id`, `user_id FK`, `provider` ('GOOGLE'), `provider_subject`, `email_at_link`, `linked_at`. `UK(provider, provider_subject)`. Rows are created only by explicit linking to an *existing* employee account. No auto-provisioning.

### 3.2 store configuration (new; not in spec entity list)

**store_profile** (single row, `CHECK (id = 1)`): `legal_name`, `trade_name`, address fields, `state_code CHAR(2)`, `gstin VARCHAR(15)`, `drug_license_numbers TEXT`, `phone`, `email`, `timezone` (default `Asia/Kolkata`), `currency` ('INR'), `invoice_prefix`, `financial_year_start_month` (default 4).
*Why:* the invoice must show store GSTIN and drug-licence numbers (AC-043.3). Reports also need the store timezone and the Indian financial year.

**business_setting**: `key VARCHAR(64) PK`, `value JSONB`, `updated_by`, `updated_at`. Typed and validated in code. Examples: `inventory.expiry_warning_days` (default 90), `billing.block_sale_within_days_of_expiry` (default 0), `billing.max_discount_pct.CASHIER`, `billing.allow_credit_sales`, `billing.round_to_rupee`, `pricing.tax_inclusive` (default true), `ai.enabled`.

**tax_category**: `id`, `code UK`, `description`, `hsn_code VARCHAR(8)`, `gst_rate NUMERIC(5,2)`, `cess_rate NUMERIC(5,2) DEFAULT 0`, `effective_from DATE`, `active`.
*Why:* GST rates are configurable data, not code (spec §14). Rates are copied onto every bill/purchase line at transaction time, so a later rate change never rewrites history.

### 3.3 medicine

**manufacturer**: `id`, `name CITEXT UK`, `address`, `contact`, `active`.

**medicine_category**: `id`, `name CITEXT UK`, `description`, `active`. Flat list in v1.

**active_ingredient** (salt / generic name): `id`, `name CITEXT UK`. GIN trigram index on `name`.

**medicine**: see diagram. Plus `barcode VARCHAR(32) UK NULL`, `prescription_required BOOLEAN`, `description TEXT`, `reorder_quantity INT NULL`, audit columns.
- `UK(brand_name, manufacturer_id, strength, dosage_form, pack_size)`. This is the "same unique identifier" from AC-008.3.
- `code` is a human-friendly SKU (auto `MED-000123` if blank).
- `schedule` CHECK in ('OTC','G','H','H1','X') (Drugs & Cosmetics Rules schedule). **[CONFIRM]** whether H1 prescription capture is in scope.
- `min_stock_level` is in base units, `CHECK >= 0`.
- Indexes: GIN trigram on `brand_name`, btree on `(active, category_id)`, `(active, manufacturer_id)`.
- No quantity, expiry or price columns. Those belong to `batch` (spec §9).

**medicine_ingredient**: `(medicine_id, ingredient_id) PK`, `strength VARCHAR(32)` (e.g. "500 mg").
*Why normalised:* AC-012 "search by composition" becomes an indexed join (`ingredient.name % :q`), not a `LIKE` over free text. It also serves AI tools such as "stock of anything containing paracetamol". The AI must still **not** suggest substitutions (spec §17.3).

### 3.4 inventory

**batch**
- `UK(medicine_id, batch_number)`. The spec asks for uniqueness "scoped to medicine and supplier/manufacturer context". A medicine belongs to exactly one manufacturer, so `(medicine, batch_number)` already covers the manufacturer scope. The same manufacturer batch bought from two distributors is the *same physical lot* and is merged (see receiving rules).
- `CHECK (expiry_date > manufacturing_date)`, `CHECK (mrp_per_pack >= 0 AND selling_price_per_pack >= 0 AND avg_unit_cost >= 0)`, `CHECK (selling_price_per_pack <= mrp_per_pack)`, `CHECK (current_quantity >= 0)`.
- `status` CHECK in ('ACTIVE','BLOCKED','WRITTEN_OFF'). "Expired", "expiring" and "depleted" are **derived** from `expiry_date` and `current_quantity` at query time, never trusted from a flag. A sale is rejected when `expiry_date < store_today + block_days`, even if the nightly job hasn't run.
- `supplier_id` (first supplier, informational), `first_received_at`.
- FEFO index: `ix_batch_fefo ON batch(medicine_id, expiry_date, id) WHERE status = 'ACTIVE' AND current_quantity > 0`.
- Expiry index: `ix_batch_expiry ON batch(expiry_date) WHERE current_quantity > 0`.

**stock_movement** (insert-only ledger)
- `movement_type` CHECK in: `PURCHASE`, `SALE`, `CUSTOMER_RETURN`, `SUPPLIER_RETURN`, `DAMAGE`, `EXPIRED`, `ADJUSTMENT`, `OPENING_STOCK`. The spec's single `RETURN` is split by direction. `OPENING_STOCK` is new, needed to load existing shelf stock on day one **[CONFIRM]**.
- `quantity_delta INT CHECK (quantity_delta <> 0)` (signed), `balance_after INT CHECK (balance_after >= 0)`.
- `reference_type` + `reference_id` + `reference_line_id` point at the business document (purchase_receipt_item, bill_item, stock_adjustment, sales_return_item).
- **Idempotency guard:** `UK(reference_type, reference_line_id, movement_type)`. One receipt line or one bill item can never produce two movements, so a double-submitted completion fails at the DB.
- Invariant (tested): `batch.current_quantity = SUM(stock_movement.quantity_delta)` per batch.
- Indexes: `(batch_id, occurred_at DESC)`, `(medicine_id, occurred_at DESC)`, BRIN on `occurred_at`.

**stock_adjustment**: `id`, `batch_id`, `adjustment_type` (DAMAGE / EXPIRED / ADJUSTMENT / OPENING_STOCK), `quantity_delta`, `reason TEXT NOT NULL CHECK (length(trim(reason)) >= 3)`, `created_by`, `created_at`. Shows the "why" for movements not caused by purchases or sales (AC-024.2).

**inventory_alert**: `id`, `alert_type` (LOW_STOCK, OUT_OF_STOCK, EXPIRY_WARNING, EXPIRED), `medicine_id`, `batch_id NULL`, `status` (OPEN, RESOLVED), `first_detected_at`, `last_evaluated_at`, `resolved_at`, `details JSONB`.
- **Dedup:** `UK ON (alert_type, medicine_id, COALESCE(batch_id, 0)) WHERE status = 'OPEN'`. An unresolved condition can only have one open alert (AC-056.3). When stock is replenished the alert resolves, and a later dip opens a new one.

### 3.5 supplier

**supplier**: `id`, `name CITEXT`, `gstin VARCHAR(15) NULL`, `drug_license_no`, `contact_person`, `phone`, `email`, address, `state_code`, `payment_terms_days INT`, `active`, audit, `version`. `UK(gstin) WHERE gstin IS NOT NULL`. `UK(name)`.

### 3.6 purchase

**purchase**: `id`, `purchase_number UK` (PO-FY-seq), `supplier_id FK`, `supplier_invoice_number NULL`, `supplier_invoice_date NULL`, `status` CHECK in ('DRAFT','ORDERED','PARTIALLY_RECEIVED','RECEIVED','CANCELLED'), `short_closed BOOLEAN`, `ordered_total`, `received_total`, `paid_total` (all NUMERIC(14,2)), `notes`, `ordered_at`, `cancelled_at`, `cancel_reason`, audit, `version`.
- `UK(supplier_id, supplier_invoice_number) WHERE supplier_invoice_number IS NOT NULL`, which prevents entering the same supplier bill twice.
- `CHECK (paid_total <= received_total)`. Outstanding = `received_total − paid_total` **[CONFIRM]** (see 00-audit §4, G-9).

**purchase_item**: `id`, `purchase_id`, `line_no`, `medicine_id`, `ordered_units INT > 0`, `free_units INT >= 0` (trade schemes like "10+1", very common in Indian pharma distribution), `pack_cost NUMERIC(14,4) >= 0`, `discount_pct`, `gst_rate`, `hsn_code`, `taxable_amount`, `tax_amount`, `line_total`, `received_units INT DEFAULT 0`, `CHECK (received_units <= ordered_units + free_units)`. `UK(purchase_id, line_no)`.

**purchase_receipt** (GRN; new entity): `id`, `receipt_number UK`, `purchase_id`, `received_at`, `received_by`, `idempotency_key UUID UK`, `notes`.
**purchase_receipt_item**: `id`, `receipt_id`, `purchase_item_id`, `batch_id`, `batch_number`, `manufacturing_date`, `expiry_date`, `mrp_per_pack`, `selling_price_per_pack`, `received_units > 0`, `free_units >= 0`, `unit_cost NUMERIC(14,4)`.

*Why a receipt entity (deviation from spec):* the spec says "PurchaseItem references the received Batch". With **partial receipts**, one purchase line can arrive in two deliveries with two different batch numbers. A single FK on `purchase_item` can't represent that. Receipt lines carry the batch, and each receipt line produces exactly one `PURCHASE` stock movement (guarded by the unique key above). The receipt's `idempotency_key` makes "receive" safe to retry (critical scenario 5).

**Receiving rules** (all in one transaction, purchase row locked `FOR UPDATE`):
1. Status must be ORDERED or PARTIALLY_RECEIVED.
2. For each line, `received_units + new ≤ ordered_units + free_units`.
3. Find or create the batch by `(medicine_id, batch_number)`. If it exists, `expiry_date`, `manufacturing_date` and `mrp_per_pack` must match, else reject with a clear error. `avg_unit_cost` becomes the weighted average.
4. Lock the batch, increase `current_quantity`, insert the movement, update `received_units` and `received_total`, and recompute status.
5. Publish `PurchaseReceived` after commit.

**supplier_payment**: `id`, `supplier_id`, `purchase_id`, `amount NUMERIC(14,2) > 0`, `method` (CASH, UPI, BANK_TRANSFER, CHEQUE, OTHER), `reference_no`, `paid_on DATE`, `status` (RECORDED, VOIDED), `void_reason`, `recorded_by`, `created_at`. Payments are never edited. Mistakes are voided with a reason and audited. Recording locks the purchase row and enforces `paid_total + amount ≤ received_total` (AC-032.2).

### 3.7 customer

**customer**: `id`, `full_name`, `phone VARCHAR(15) NULL`, `email NULL`, `address NULL`, `gstin NULL` (B2B buyers such as clinics), `active`, audit, `version`. `UK(phone) WHERE phone IS NOT NULL` (AC-035.3 duplicate prevention). GIN trigram on `full_name`.
No medical history, diagnosis or allergy fields (spec §13).

### 3.8 billing

**bill**: see diagram. Plus `financial_year VARCHAR(7)` ('2026-27'), `customer_name_snapshot`, `customer_phone_snapshot`, `prescriber_name NULL`, `prescription_ref NULL` (only needed if Schedule H1 capture is confirmed), `notes`, `created_at`, `version`.
- `status` CHECK in ('DRAFT','COMPLETED','CANCELLED','PARTIALLY_RETURNED','RETURNED'). Only DRAFT can be CANCELLED. Completed bills are reversed only through returns.
- `payment_status` CHECK in ('UNPAID','PARTIALLY_PAID','PAID').
- `invoice_number` is NULL while DRAFT and assigned at completion from `invoice_sequence`. `UK(invoice_number)`.
- `completion_key UUID UK NULL`, the client-generated idempotency key for `POST /bills/{id}/complete`.
- `CHECK (grand_total >= 0)` (AC-041.6), `CHECK (paid_total <= grand_total)`.
- Indexes: `(status, completed_at)` for reports, `(customer_id, completed_at DESC)`, `(cashier_id, completed_at DESC)`.

**bill_line** (the cart line the cashier entered): `id`, `bill_id`, `line_no`, `medicine_id`, `quantity_units > 0`, `discount_pct`, `override_batch_id NULL`, `override_reason NULL`. A `CHECK` requires a reason when an override is set.

**bill_item** (what was actually sold): one row **per batch allocation**. A cart line for 30 tablets that FEFO splits across two batches becomes two bill items. Each item references the exact batch (spec §14 rule 8) and snapshots name, batch number, expiry, HSN, GST rate, MRP, selling price and pack size (rules 6, 7, 9).

**bill_payment** (spec "Payment"): `id`, `bill_id`, `method` (CASH, UPI, CARD, OTHER), `amount > 0`, `reference_no NULL` (UPI/card slip ref, recorded only, no gateway), `received_at`, `recorded_by`, `status` (RECORDED, VOIDED). Multiple rows allow split tender (part cash, part UPI).

**invoice_sequence**: `(financial_year, prefix) PK`, `next_value BIGINT`. Locked `FOR UPDATE` at completion, which gives gap-free, sequential numbers per FY. Indian GST rules expect consecutive serial numbers, unique per FY, max 16 chars (e.g. `MA/26-27/000123`).

**sales_return** / **sales_return_item** (Phase 6 stretch / P1): `return_number UK`, `bill_id`, `reason`, `refund_total`, `refund_method`, `created_by`. Items reference `bill_item_id`, `quantity_units`, `restock BOOLEAN` (damaged returns are not restocked), and are guarded by `CHECK`/service logic `returned_units ≤ quantity_units`.

### 3.9 notification, events, audit

**notification**: `id`, `recipient_user_id`, `type` (LOW_STOCK, EXPIRY_WARNING, EXPIRED_BATCH, PURCHASE_RECEIVED, IMPORTANT_BUSINESS_EVENT), `severity`, `title`, `message`, `entity_type`, `entity_id`, `dedupe_key`, `read_at NULL`, `created_at`. `UK(recipient_user_id, dedupe_key)`. Index `(recipient_user_id, read_at, created_at DESC)`.

**event_publication** (if Spring Modulith is adopted, its schema) **or** **outbox_event**: `id UUID`, `aggregate_type`, `aggregate_id`, `event_type`, `payload JSONB`, `created_at`, `published_at NULL`, `attempts`, `last_error`. Partial index on unpublished rows.
**processed_event**: `(consumer, event_id) PK` for idempotent Kafka consumers.

**audit_log** (append-only): `id`, `occurred_at`, `actor_user_id NULL`, `actor_role`, `action` (e.g. `AUTH_LOGIN_FAILED`, `BILL_COMPLETED`, `STOCK_ADJUSTED`, `FEFO_OVERRIDDEN`, `USER_ROLE_CHANGED`, `AI_TOOL_DENIED`), `entity_type`, `entity_id`, `outcome` (SUCCESS / FAILURE / DENIED), `ip`, `user_agent`, `correlation_id`, `details JSONB` (redacted, never passwords/tokens). BRIN on `occurred_at`. A trigger raises an exception on `UPDATE`/`DELETE`, and in production the app DB role only has `INSERT, SELECT` on this table.

### 3.10 ai

**ai_conversation**: `id UUID`, `user_id FK`, `title`, `created_at`, `updated_at`, `archived`. All queries filter by `user_id = current user` (spec §17.5).
**ai_message**: `id`, `conversation_id`, `seq INT`, `role` (USER / ASSISTANT / TOOL), `content TEXT`, `tool_call_id NULL`, `model`, `input_tokens`, `output_tokens`, `created_at`. `UK(conversation_id, seq)`.
**ai_tool_invocation**: `id`, `conversation_id`, `message_id`, `user_id`, `tool_name`, `arguments JSONB` (validated, redacted), `outcome` (SUCCESS / DENIED / INVALID_ARGUMENTS / ERROR), `duration_ms`, `result_row_count`, `created_at`. This is the traceability record (spec §17.6).
**knowledge_document**: `id`, `title`, `source_name`, `source_url`, `licence`, `content_sha256 UK`, `mime_type`, `storage_key`, `doc_version INT`, `status` (UPLOADED, INDEXING, INDEXED, FAILED, ARCHIVED), `visibility` (permission code required to retrieve), `approved_by`, `approved_at`, `uploaded_by`, audit columns.
**knowledge_chunk**: `id`, `document_id FK ON DELETE CASCADE`, `chunk_index`, `content TEXT`, `page_ref`, `token_count`, `embedding VECTOR(:dims)`, `embedding_model VARCHAR(64)`, `created_at`. `UK(document_id, chunk_index)`. HNSW index `USING hnsw (embedding vector_cosine_ops)`.
The dimension is fixed at migration time by the chosen embedding model (768 for `nomic-embed-text`, 1536 for `text-embedding-3-small`) **[CONFIRM provider]**. Switching models means a new migration plus a re-index job.

## 4. Relationship explanations (spec §7 checklist)

| Spec relationship | Design | Comment |
|---|---|---|
| One Medicine → many Batches | `batch.medicine_id` FK, `UK(medicine_id, batch_number)` | ✅ as spec |
| One Supplier → many Purchases | `purchase.supplier_id` FK | ✅ |
| One Purchase → many PurchaseItems | `purchase_item.purchase_id` | ✅ |
| PurchaseItem → Medicine **and received Batch** | Medicine on `purchase_item`. **Batch on `purchase_receipt_item`** | ⚠️ Deviation, needed for partial receipts with multiple batches |
| One Batch → many StockMovements | `stock_movement.batch_id` | ✅ insert-only ledger |
| One Customer → many Bills | `bill.customer_id` NULL-able | ✅ walk-in = NULL plus optional name snapshot |
| One Bill → many BillItems | `bill_item.bill_id`, plus `bill_line` as the cart layer | ➕ Added `bill_line` so one requested line can map to many batch allocations |
| Bill → one or more Payments | `bill_payment.bill_id` | ✅ split tender supported. Partial/credit governed by setting |
| BillItem → actual Batch sold | `bill_item.batch_id NOT NULL` | ✅ |
| One User → many audited operations | `audit_log.actor_user_id`, `stock_movement.performed_by`, `bill.cashier_id` | ✅ |

## 5. Critical transactional flows

### Sale completion (`POST /bills/{id}/complete`), one `@Transactional` method
1. If a bill with this `completion_key` is already COMPLETED, return it (idempotent replay).
2. Lock the bill (`FOR UPDATE`). Status must be DRAFT.
3. Re-validate every line: medicine active, quantity > 0.
4. For each medicine, lock the candidate batches `FOR UPDATE` ordered by `(expiry_date, id)`, filtered to `status='ACTIVE' AND expiry_date >= today + block_days AND current_quantity > 0`. **Always read from the DB, never from cache** (spec §18).
5. Allocate FEFO, or use the override batch (permission `FEFO_OVERRIDE` plus reason, audited). If stock is insufficient, throw `InsufficientStockException` and the whole transaction rolls back.
6. Compute line amounts with `BillingCalculator` (pure function, unit-tested).
7. Insert bill_items, decrement batches, insert SALE movements (unique-key guarded).
8. Validate payments against the policy (full payment required unless credit is enabled), and set payment_status.
9. Allocate `invoice_number` from the locked `invoice_sequence` row. Set COMPLETED and `completed_at`.
10. Write the audit_log row and register the `SaleCompleted` event (outbox / `@TransactionalEventListener(AFTER_COMMIT)`).

Any exception means everything rolls back: no stock change, no invoice number consumed, no payment persisted (AC-044.3/4, critical scenario 4).

### Concurrency guarantees (critical scenario 3)
Two cashiers selling the last 10 units: both lock the same batch rows in the same order, so the second waits, then sees `current_quantity = 0` and fails cleanly. The `CHECK (current_quantity >= 0)` constraint backs this up. This will be tested with a Testcontainers PostgreSQL test firing N parallel completions (see 08-testing-strategy.md).

## 6. Pricing, units and GST model [PROPOSED → CONFIRM with accountant]

- In India MRP is **inclusive of all taxes**, and selling price ≤ MRP. So the default `pricing.tax_inclusive = true`: GST is **back-calculated** from the inclusive price, never added on top. Adding GST on top of an MRP-capped price would overcharge the customer.
  - `gross = round(selling_price_per_pack × quantity_units / pack_size, 2)`
  - `discount = round(gross × discount_pct / 100, 2)`
  - `net_inclusive = gross − discount`
  - `taxable = round(net_inclusive × 100 / (100 + gst_rate), 2)`; `tax = net_inclusive − taxable`; `cgst = round(tax / 2, 2)`; `sgst = tax − cgst` (intra-state counter sale)
  - Bill `round_off` to the nearest rupee if `billing.round_to_rupee` (common practice), stored explicitly so totals are reproducible.
- Rounding mode HALF_UP at 2 dp, applied per line. Every stored figure can be recomputed from stored line inputs (spec §12 "reproducible").
- Purchases: supplier invoices are usually tax-exclusive (`pack_cost` + GST). `purchase_item` stores both taxable and tax amounts.
- Quantity is in base units. `allow_loose_sale = false` forces quantities to be multiples of `pack_size`.

## 7. Migration plan (Flyway)

| Migration | Phase | Content |
|---|---|---|
| `V1__baseline_extensions.sql` ✅ | 1 | `pg_trgm`, `citext` (`vector` comes in the Phase 10 migration). **Implemented.** |
| `V2__store_and_settings.sql` | 2 | store_profile, business_setting, audit_log (+ trigger). Moved from Phase 1 to its first use. |
| `V3__identity.sql` + `V4__seed_roles_permissions.sql` | 2 | role, permission, role_permission, app_user, refresh_token, user_identity |
| `V5__catalog.sql` | 3 | manufacturer, category, ingredient, tax_category, medicine, medicine_ingredient |
| `V6__inventory.sql` | 3–4 | batch, stock_adjustment, stock_movement, inventory_alert |
| `V7__supplier_purchase.sql` | 5 | supplier, purchase, purchase_item, purchase_receipt(+item), supplier_payment |
| `V8__customer_billing.sql` | 6 | customer, bill, bill_line, bill_item, bill_payment, invoice_sequence |
| `V9__sales_returns.sql` | 6 | sales_return(+item) |
| `V10__notifications.sql` | 7 | notification |
| `V11__outbox.sql` | 8 | outbox / event_publication, processed_event |
| `V12__ai.sql` | 9 | ai_conversation, ai_message, ai_tool_invocation |
| `V13__rag.sql` | 10 | `CREATE EXTENSION vector`, knowledge_document, knowledge_chunk + HNSW |

Rules: migrations are immutable once merged to `develop`. `spring.jpa.hibernate.ddl-auto=validate` everywhere except tests' `none`. Demo/seed data goes in a separate `db/demo` location, enabled only by the `demo` profile.
