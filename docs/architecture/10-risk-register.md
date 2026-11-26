# 10 — Risk Register

Likelihood (L) / Impact (I): H / M / L. Reviewed at the end of every phase.

| ID | Category | Risk | L | I | Mitigation | Owner | Phase |
|---|---|---|:-:|:-:|---|---|---|
| R-01 | Environment | Dev machine has ~7.5 GB RAM (~650 MB free at audit). The JVM failed to start once, and Maven tests needed `-Xmx320m`. The full stack plus a local LLM won't fit. | H | H | Compose profiles (core/events/ai-local). Hosted LLM for dev if needed. Close other apps / raise the Windows page file. CI does the heavy runs. | D1 | 1 |
| R-02 | Data consistency | Oversell under concurrent sales | M | H | `FOR UPDATE` in id order, `CHECK (qty >= 0)`, concurrency test suite | D1 | 4, 6 |
| R-03 | Data consistency | Double submission (double click / retry) creates duplicate bills, receipts or payments | H | H | Idempotency keys + unique constraints on movement references | D1 | 5, 6 |
| R-04 | Compatibility | LangChain4j 1.18 (Jackson 2.22) vs Boot-managed Jackson 2.21.4. Beta Spring starters. | M | M | No starters, manual config. Spike at the start of Phase 9. Override the BOM version if needed. | D1 | 9 |
| R-05 | Compatibility | Boot 4 is recent, Boot-3-era snippets break, some libs lag (springdoc, Modulith) | M | M | Pin versions. Phase 1 spike builds each new dependency before use. Fallbacks documented in 07. | D1 | 1 |
| R-06 | Regulatory / tax | Wrong GST treatment (tax-inclusive MRP, rounding, HSN, CGST/SGST split). Invoice numbering rules. | M | H | Configurable tax categories, line-level snapshots, calculator unit tests. **Accountant sign-off required** before real use. | Owner + D1 | 6 |
| R-07 | Regulatory | Schedule H/H1/X record-keeping obligations not modelled | M | H | `schedule` field now. Prescriber capture behind a setting. Business confirmation needed. | Owner | 3, 6 |
| R-08 | AI safety | Model gives dosage/diagnosis/substitution advice | M | H | Input/output guardrails, disclaimer, RAG-only knowledge workflow, refusal tests | D1 | 9–10 |
| R-09 | AI security | Prompt injection triggers data access beyond the user's role | M | H | Permission-filtered tool set + `@PreAuthorize` in services. No write tools. Injection regression suite. | D1 | 9–10 |
| R-10 | AI quality | Hallucinated figures | M | M | Numbers only from tools. Tool trace shown in UI. "No data" fallback. | D1/D2 | 9 |
| R-11 | Licensing | Medicine reference content not licensed for RAG use | M | H | Store supplies approved docs. Licence field mandatory. Approval workflow. No bundled third-party content. | Owner | 10 |
| R-12 | Security | Token theft / XSS | L | H | In-memory access token, HttpOnly refresh cookie, rotation + reuse detection, CSP, sanitised markdown | D1/D2 | 2 |
| R-13 | Security | Public self-registration abuse | M | H | Setup-once owner bootstrap. Employees onboarded by OWNER only. | D1 | 2 |
| R-14 | Performance | Dashboard/report queries slow as data grows | M | M | SQL aggregation, covering indexes, BRIN on timestamps, 1-year synthetic-data perf test, Redis cache (Phase 8) | D1 | 7, 11 |
| R-15 | Performance | POS search latency at the counter | M | H | Trigram index, single aggregate query, debounce, p95 < 300 ms target tested | D1/D2 | 6 |
| R-16 | Cost | Kafka/MSK, ElastiCache and a hosted LLM cost more than a small store can justify | H | M | Kafka optional, Redis optional in prod, cost estimate in Phase 11, AI provider configurable/disable-able | D1 | 8, 11 |
| R-17 | Scope | Spec breadth (23 pages, AI, RAG, Kafka, AWS) vs a 2-person team leads to shallow features | H | H | Strict phase gates. Release 1 = Phases 1–7 only. No "done" without tests (spec §29). | Both | all |
| R-18 | Integration | FE/BE contract drift | M | M | OpenAPI-generated TS types plus a CI drift check | Both | 1+ |
| R-19 | Data | Opening-stock migration from paper/other software is error-prone | M | M | `OPENING_STOCK` movement + CSV import (P1 enhancement) with a validation report | D1 | 4 |
| R-20 | Ops | Backups not tested, so no real recovery | M | H | Automated backups plus a scheduled restore drill documented in the runbook | D1 | 11 |
| R-21 | Process | Package rename / properties→YAML done later becomes costly | L | M | Decide at Phase 0 approval, execute at the start of Phase 1 | D1 | 1 |
| R-22 | Timezone | "Today's sales" wrong around midnight IST if computed in UTC | M | M | StoreClock + range conversion. Tests at 23:59/00:01 IST. | D1 | 7 |

## Known issues / technical debt
| ID | Item | Proposed fix | Phase | Status |
|---|---|---|---|---|
| TD-1 | `contextLoads` test fails (no datasource) | Testcontainers test configuration | 1 | ✅ Resolved in Phase 1 |
| TD-2 | Config is `application.properties`; spec mandates YAML | Convert | 1 | ✅ Resolved (`application.yml` + `-dev`/`-prod`) |
| TD-3 | Base package `com.medassist.medassist` (duplicated segment) | Rename to `com.medassist` | 1 | ✅ Resolved |
| TD-4 | Spring Security default auto-config (generated password) is active | Explicit `SecurityFilterChain` | 1–2 | ✅ Resolved (deny-by-default chain, default user disabled). Real auth in Phase 2. |
| TD-5 | `pom.xml` has empty `<url/>`, `<licenses>`, `<scm>` placeholders | Fill in or keep (harmless) | — | Open (harmless) |
| TD-6 | Two JDKs on the machine (PATH 22, JAVA_HOME 17) | Pin 17 in CI | CI | Open |
| TD-7 | Spring Boot is 4.1.0, while Spring Modulith 2.1.3 is built on Boot 4.1.3, so 4.1.x patch releases exist | Patch upgrade 4.1.0 → latest 4.1.x (same minor, no API change) once approved | 2 | Open, needs approval (Boot version is frozen by instruction) |
| TD-8 | Node 22.14.0 locally: blocks jsdom ≥ 31 (needs 22.22.2) and React Router 8 (needs 22.22.0) | Pinned jsdom ^28, react-router ^7. Upgrade Node to 22.22+ or 24 LTS, then lift pins. | any | Open |
| TD-9 | No CI workflow yet (not in the authorised Phase 1 scope list) | Add `.github/workflows/ci.yml` (backend verify + frontend lint/typecheck/test/build) | 1b/2 | Open, needs approval |
| TD-10 | OpenAPI → TypeScript type generation not wired (no API endpoints exist yet) | Add `openapi-typescript` script + drift check with the first real endpoints | 2 | Open |
| TD-11 | Logs are not shipped anywhere (JSON/ECS format is ready in `prod`) | Choose a log sink (CloudWatch) in Phase 11 | 11 | Open |
