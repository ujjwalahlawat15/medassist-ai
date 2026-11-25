# 00 — Phase 0 Repository Audit Report

**Date:** 2026-11-26 · **Branch:** `main` @ `0da7183` · **Scope:** inspection and architecture documentation only. No source, POM, config or existing doc was modified.

Legend: **[VERIFIED]** observed or executed during the audit · **[PROPOSED]** design, not implemented · **[PENDING]** future phase work · **[CONFIRM]** needs a human decision.

---

## 1. Repository audit [VERIFIED]

### Git
| Commit | Date | Content |
|---|---|---|
| `de4abeb` chore: initialize MedAssist project | 2026-08-08 | Spring Initializr skeleton + `docs/01-project-vision.md` (+ empty 02–04 placeholders) |
| `32089a0` docs: define MedAssist product requirements | 2026-08-08 | `docs/02`–`06` |
| `0da7183` final docss | 2026-11-26 | `docs/MEDASSIST_MASTER_BUILD_PLAN.md` |

Single branch `main`, tracking `origin/main` (`github.com/ujjwalahlawat15/medassist-ai`). Working tree clean at audit start. There is no `develop` branch yet (the spec requires main/develop/feature).

### Tracked files (16)
`.gitattributes`, `.gitignore`, `.mvn/wrapper/maven-wrapper.properties`, `mvnw`, `mvnw.cmd`, `pom.xml`, `src/main/java/com/medassist/medassist/MedassistAiApplication.java`, `src/main/resources/application.properties`, `src/test/java/com/medassist/medassist/MedassistAiApplicationTests.java`, and `docs/01`–`06`, `docs/MEDASSIST_MASTER_BUILD_PLAN.md`.
Untracked but ignored: `.idea/`, `HELP.md`, `target/`.

### Build configuration
- Spring Boot **4.1.0** parent, Java **17**, Maven wrapper 3.9.16, group `com.medassist`, artifact `medassist`.
- Starters: actuator, data-jpa, security, validation, webmvc, devtools (runtime), PostgreSQL driver (runtime), Lombok (+ annotation processor), and the matching Boot 4 `*-test` starters.
- `application.properties` has a single line: `spring.application.name=medassist-ai`.

### Build & test execution
| Check | Result |
|---|---|
| `mvnw test` compile main/test | ✅ compiles with `release 17` |
| `contextLoads` | ❌ **fails**: `Failed to determine a suitable driver class` (no datasource configured) |
| Machine | ~7.5 GB RAM, ~650 MB free. The first JVM start failed with "paging file too small", and tests only ran with a reduced heap. |

The failing test is the normal state of a fresh Initializr project with JPA + PostgreSQL. It is not a regression, and Phase 1 fixes it (TD-1).

## 2. Existing implementation inventory

| Area | Status |
|---|---|
| Spring Boot application bootstrap class | ✅ exists (Initializr default) |
| Any domain entity, repository, service, controller, DTO | ❌ none |
| Database schema / Flyway migrations | ❌ none (Flyway not on classpath) |
| Security configuration | ❌ none (Boot's default generated-password config is active) |
| Frontend | ❌ no `frontend/` directory |
| Docker / Compose / CI / `.env.example` / README / CLAUDE.md | ❌ none |
| Tests | 1 Initializr test, currently failing |
| Documentation | ✅ vision, functional requirements, 60 user stories, scope/priorities, acceptance criteria (AC-001…AC-058), 30 use cases, master build spec |

**Conclusion:** the project is a clean skeleton. Nothing is implemented functionally, so nothing working is at risk of being broken. The only things to preserve are the Maven/Boot/Java setup and the documentation.

## 3. Requirements gap analysis

Gaps found while reconciling the docs with a realistic Indian pharmacy workflow. Each is resolved by a proposal in the architecture docs.

| ID | Gap | Proposal | Where |
|---|---|---|---|
| G-1 | No **store profile** (name, address, GSTIN, drug-licence no., state, timezone), yet the invoice must show store information (AC-043.3) | `store` module, `store_profile`, `business_setting` | 03 §3.2 |
| G-2 | **GST model unspecified.** In India MRP is tax-inclusive, so adding GST on top of selling price ≤ MRP would overcharge | Tax-inclusive pricing with back-calculated CGST/SGST, configurable `tax_category` (HSN + rate), per-line snapshots, rupee round-off | 03 §6, ADR-009 |
| G-3 | **Invoice numbering rules** absent (GST: unique, consecutive per financial year, ≤ 16 chars) | `invoice_sequence` per FY locked at completion | 03 §3.8 |
| G-4 | **Units / loose sale.** Strips are cut and tablets sold loose, but the docs have only "quantity" | Quantity in base units, `pack_size`, `allow_loose_sale` | 03 §6 [CONFIRM] |
| G-5 | **Partial receipts with different batches** can't be modelled by "PurchaseItem → Batch" | `purchase_receipt` (GRN) + receipt items carrying the batch | 03 §3.6 |
| G-6 | **Free goods / trade schemes** ("10+1") common in pharma purchases | `free_units` on purchase/receipt lines | 03 §3.6 |
| G-7 | **Opening stock** on day one has no movement type | `OPENING_STOCK` movement | 03 §3.4 [CONFIRM] |
| G-8 | `RETURN` movement type ambiguous (customer vs supplier return) | `CUSTOMER_RETURN` / `SUPPLIER_RETURN` | 03 §3.4 [CONFIRM] |
| G-9 | **Outstanding on unreceived goods.** AC-033.1 says outstanding = purchase total − paid, but you don't owe for goods not yet received | Outstanding = received value − paid. Equal once fully received. | 03 §3.6 [CONFIRM] |
| G-10 | **Short-closing** a partially received PO (supplier will never ship the rest) | Cancel remainder → RECEIVED + `short_closed` | 03 §3.6 |
| G-11 | **Credit (udhaar) sales.** AC-042.4 implies partial payment, but there's no policy | Setting `billing.allow_credit_sales` (default off). Credit only for registered customers. | 03 §3.8 [CONFIRM] |
| G-12 | **Schedule H/H1/X drugs.** H1 legally needs a prescription register | `medicine.schedule`. Optional prescriber/Rx ref on bill behind a setting. | 03 §3.3 [CONFIRM] |
| G-13 | **Discount limits** per role ("permitted discounts") undefined | `billing.max_discount_pct.<ROLE>` + `BILL_DISCOUNT_ELEVATED` | 05 §2.1 |
| G-14 | **Near-expiry sale blocking** ("don't sell if it expires within N days") | `billing.block_sale_within_days_of_expiry` | 03 §3.4 |
| G-15 | **Idempotency / double-submit** not addressed | Idempotency keys + unique movement references | 04 §1 |
| G-16 | **Batch recall / quality block** | `batch.status = BLOCKED` + permission | 03 §3.4 |
| G-17 | **Missing acceptance criteria** for US-005–007 (employees), US-050–055 (AI), US-059–060 (audit/security) | Addendum file at Phases 2 and 9 (existing file untouched) | 08 §3 |
| G-18 | **Single vs multi-store.** Multi-store is P2, but the schema choice is made now | Single-store schema, no `store_id` | [CONFIRM] |
| G-19 | **RAG content source and licence** undefined | Store-supplied, approved, licence-tagged documents. Nothing third-party bundled. | 06 §6 [CONFIRM] |
| G-20 | **Data retention** for AI conversations and audit logs | AI 180 days (setting). Audit retained (≥ 8 years, matching GST record retention) **[CONFIRM]** | 06 §8 |
| G-21 | **Supplier GSTIN / drug licence** for purchase compliance | Fields on `supplier` | 03 §3.5 |
| G-22 | **Direct purchase entry.** Most small stores enter the supplier invoice when goods arrive, with no prior PO | UI shortcut "Record supplier invoice" = create + order + full receipt in one confirmed flow, still producing proper status transitions and receipt records | 09 Phase 5 |

## 4. Conflicts between existing documentation and the proposed design

| # | Existing statement | Conflict | Proposed resolution |
|---|---|---|---|
| X-1 | Master spec §2: "Existing configuration: YAML" | Repo has `application.properties` | Convert to `application.yml` in Phase 1 **[CONFIRM]** |
| X-2 | Master spec §24 layout `java/com/medassist/` | Repo package is `com.medassist.medassist` | Move the single class to `com.medassist` in Phase 1 **[CONFIRM]** |
| X-3 | Master spec says "Spring Boot" (no version) and "preserve Java 17" | Repo is already **Boot 4.1.0** | Keep 4.1.0 + Java 17. Boot 3.5 is EOL. All library choices validated for Boot 4 (07). |
| X-4 | FR-001 / US-001 / UC-001 "User registration", spec API `POST /auth/register` | Open self-registration is unsafe for a pharmacy staff system and contradicts US-005 (owner creates employees) | One-time `/setup` for the first OWNER, then owner-driven onboarding only **[CONFIRM]** |
| X-5 | Vision §3 lists **Customer** as a target user | No customer-facing features anywhere else | Customer is a non-login actor (as in UC §1.5). No customer portal in scope. |
| X-6 | Spec §7 "One PurchaseItem references a Medicine and the received Batch" | Fails with partial receipts in multiple batches | Batch reference moves to `purchase_receipt_item` (ADR-006) |
| X-7 | Spec §11 movement types (PURCHASE, SALE, DAMAGE, EXPIRED, RETURN, ADJUSTMENT) | Missing opening stock. RETURN ambiguous. | Add OPENING_STOCK, split RETURN **[CONFIRM]** |
| X-8 | AC-033.1 Outstanding = Purchase Total − Paid | Owing for unreceived goods | Based on received value **[CONFIRM]** |
| X-9 | US-029 "record a purchase so incoming stock is reflected in inventory" | Spec §12: creating a PO must **not** increase stock | Stock increases only on receipt. The direct-entry UI (G-22) covers the user's intent. |
| X-10 | FR-009 / US-041 "calculate subtotal, discount, GST and final amount" (reads as additive) | MRP is tax-inclusive | Tax-inclusive back-calculation by default, configurable **[CONFIRM with accountant]** |
| X-11 | Spec §7 entity list | Lacks store profile, settings, tax category, receipt, bill line, invoice sequence, sales return, outbox, tool-invocation trace | Added with justification (03) |
| X-12 | Spec §5 lists Spring AI alongside LangChain4j | Duplication risk | LangChain4j only. Spring AI not added unless a distinct capability is needed (ADR-008). |
| X-13 | Scope doc puts Terraform/IaC in P2. Spec §23 requires AWS deployment. | Not a hard conflict | Phase 11 delivers the deployment architecture, runbooks and container images. IaC is optional/P2. Real deployment only with approval. |
| X-14 | Spec API `POST /purchases/{id}/receive` | Receipts are now resources | `POST /purchases/{id}/receipts`, with `/receive` kept as an alias |

## 5. Summary of proposed architecture (see detailed docs)

| Doc | Content |
|---|---|
| [01-backend-architecture.md](01-backend-architecture.md) | Modular monolith (15 modules incl. new `store`), package layout, module rules, cross-cutting concerns, ADR-001…011 |
| [02-frontend-architecture.md](02-frontend-architecture.md) | React/Vite structure, auth token handling, POS design, routes ↔ permissions, testing |
| [03-database-design.md](03-database-design.md) | Conventions, Mermaid ER diagrams, every table with constraints/indexes, relationship explanations, sale/receipt transaction flows, GST model, migration plan |
| [04-api-contracts.md](04-api-contracts.md) | REST conventions, error format, pagination, idempotency, complete endpoint plan with permissions |
| [05-security-design.md](05-security-design.md) | JWT + rotating refresh tokens, optional Google OIDC, permission matrix, audit, threat model |
| [06-ai-architecture.md](06-ai-architecture.md) | LangChain4j tool-calling assistant, intent router, tools ↔ permissions, deterministic reorder engine, RAG on pgvector, safety controls, AI testing |
| [07-dependency-compatibility.md](07-dependency-compatibility.md) | Verified BOM versions, proposed libraries with compatibility status, risks |
| [08-testing-strategy.md](08-testing-strategy.md) | Test pyramid, critical scenarios → concrete tests, AC traceability, CI gates |
| [09-implementation-roadmap.md](09-implementation-roadmap.md) | Phases 1–11 with D1/D2 split, acceptance per phase, working agreement |
| [10-risk-register.md](10-risk-register.md) | 22 risks + current technical debt |

## 6. Decisions needed before Phase 1 [CONFIRM]

**Blocking for Phase 1:**
1. **Base package:** move to `com.medassist` (recommended) or keep `com.medassist.medassist`?
2. **Config format:** convert `application.properties` → `application.yml` (recommended, spec says YAML)?
3. **Git workflow:** may I create a `develop` branch and work on `feature/*` branches? Should these Phase 0 docs be committed (I have not committed anything)?
4. **Spring Modulith:** adopt for module verification and the outbox (recommended, after a build spike), or use ArchUnit + a hand-rolled outbox?

**Needed by the phase noted (non-blocking now, defaults proposed):**
5. Registration model: one-time owner setup + owner-only onboarding (Phase 2).
6. Permission matrix in 05 §2.1, especially: Cashier has no AI, Manager has no financial reports or employee management, Pharmacist may receive goods and override FEFO (Phase 2).
7. Quantity in base units with optional loose sale (Phase 3).
8. Movement types: add OPENING_STOCK and split RETURN (Phase 3–4).
9. Schedule H1 prescriber capture: in scope or not (Phase 3/6).
10. Outstanding based on received value (Phase 5).
11. Tax-inclusive GST back-calculation, rupee round-off, invoice number format. **Ideally reviewed by the store's accountant** (Phase 6).
12. Credit sales allowed? Default off (Phase 6).
13. Single-store schema, with multi-store remaining P2 (now, cheap to change before Phase 3).
14. Hosted LLM provider and embedding model. This fixes the vector dimension (Phase 9–10).
15. RAG content: which approved documents the store can supply (Phase 10).
16. Production: Kafka and Redis optional in prod. AWS baseline in 09 Phase 11 (Phase 11).

## 7. What was *not* done (by design)
- No application code, `pom.xml`, configuration, migration or frontend changes.
- Existing docs (`docs/01`–`06`, master plan) untouched.
- No commits, branches or pushes.
- Third-party library compatibility is **researched** (Maven Central / official release notes), not yet proven by a build in this project. Each library gets a build spike before use (07 §3).
