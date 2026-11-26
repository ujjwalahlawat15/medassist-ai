# 07 — Dependency Compatibility Report

> Status legend used across all Phase 0 docs:
> **[VERIFIED]** checked in this repository or the local Maven cache during the audit ·
> **[RESEARCHED]** confirmed from public release sources (Maven Central / official blogs) but not yet built in this project ·
> **[PROPOSED]** design recommendation, not implemented ·
> **[CONFIRM]** assumption that needs a human decision.

Audit date: 2026-11-26.

## 1. Current baseline [VERIFIED]

| Item | Value | Source |
|---|---|---|
| Spring Boot parent | **4.1.0** | `pom.xml` |
| Java release | **17** (`<java.version>17</java.version>`, compiler ran with `release 17`) | `pom.xml`, Maven output |
| JDK used by `mvnw` | Temurin 17.0.10 (`JAVA_HOME`) | environment |
| JDK on `PATH` | Oracle JDK 22 | `java -version` |
| Maven (wrapper) | 3.9.16 | `.mvn/wrapper/maven-wrapper.properties` |
| Node / npm | 22.14.0 / 11.4.2 | environment |
| Docker / Compose | 29.0.1 / v2.40.3 | environment |
| PostgreSQL client, Ollama | not installed locally | environment |

Versions managed by `spring-boot-dependencies:4.1.0` (read from the BOM in `~/.m2`) **[VERIFIED]**:

| Library | Managed version | Notes |
|---|---|---|
| Spring Framework | 7.0.8 | Jakarta EE 11 baseline |
| Spring Security | 7.1.0 | |
| Spring Data | 2026.0.0 | |
| Hibernate ORM | 7.4.1.Final | JPA 3.2 |
| Hibernate Validator | 9.1.0.Final | |
| Jackson (primary) | **3.1.4** (`tools.jackson.*`) | Boot 4 defaults to Jackson 3 |
| Jackson 2 BOM | 2.21.4 (`com.fasterxml.jackson.*`) | still managed for libraries that need it |
| Flyway | 12.4.0 | |
| PostgreSQL JDBC | 42.7.11 | |
| Testcontainers | 2.0.5 | 2.x artifact names changed (`testcontainers-postgresql`, etc.) |
| JUnit Jupiter | 6.0.3 | |
| Mockito | 5.23.0 | |
| Spring Kafka / Kafka clients | 4.1.0 / 4.2.1 | Kafka 4.x = KRaft only (no ZooKeeper) |
| Lettuce (Redis) | 7.5.2 | |
| Micrometer | 1.17.0 | |
| Lombok | 1.18.46 | |
| Tomcat | 11.0.22 | |

### Important observations about the baseline

1. **The project is on Spring Boot 4.x, not 3.x.** The master spec says "Java 17+, Spring Boot" without a version and asks not to upgrade blindly. No upgrade is required. Boot 4.1 supports Java 17 as its minimum. **Recommendation: keep Boot 4.1.0 + Java 17.** Boot 3.5 reached end of OSS support on 2026-06-30, so downgrading would be a regression.
2. **Boot 4 is modularised.** Auto-configuration now lives in per-technology modules. For example, Flyway needs `spring-boot-starter-flyway`; `flyway-core` alone no longer auto-configures. Phase 1 must use the Boot 4 starters, not Boot 3 tutorials.
3. **Jackson 3 is the default.** Package names are `tools.jackson.*`, and some annotations remain in `com.fasterxml.jackson.annotation`. Third-party libraries that still use Jackson 2 (LangChain4j, see below) can coexist because the packages differ.
4. **Two JDKs are on the machine.** `mvnw` uses JAVA_HOME (17), and IDE/CLI `java` is 22. CI must pin 17 so behaviour is reproducible.
5. **Local machine has ~7.5 GB RAM with ~650 MB free at audit time.** The first JVM launch failed with "paging file too small", and Maven tests only ran with `-Xmx320m`. This strongly affects the local Docker stack (see §5 and risk R-01).

## 2. Existing build verification [VERIFIED]

Command: `mvnw test` (with reduced heap because of memory pressure).

| Step | Result |
|---|---|
| Compile main (1 file) | ✅ success (`release 17`) |
| Compile test (1 file) | ✅ success |
| `MedassistAiApplicationTests.contextLoads` | ❌ **FAILS**: `Failed to determine a suitable driver class` (JPA + PostgreSQL on the classpath, no datasource configured) |

This failure is expected for a fresh Initializr project and is not a regression. Phase 1 fixes it by adding datasource configuration plus a Testcontainers-backed test configuration.

## 3. Proposed dependencies and compatibility status

| Concern | Proposed dependency | Status | Notes / decision |
|---|---|---|---|
| DB migrations | `spring-boot-starter-flyway` + `org.flywaydb:flyway-database-postgresql` (BOM-managed 12.4.0) | BOM-managed ✅ | Boot 4 starter required. |
| OpenAPI | `org.springdoc:springdoc-openapi-starter-webmvc-ui` **3.x** | [RESEARCHED] | springdoc 3.x targets Boot 4; 2.x is Boot 3 only. Pin the exact 3.x patch after a test build in Phase 1. |
| JWT | `spring-boot-starter-oauth2-resource-server` (Nimbus JOSE, BOM-managed) | BOM-managed ✅ | **Preferred over JJWT.** Native to Spring Security 7.1, no third-party version drift. `NimbusJwtEncoder` issues tokens. |
| OAuth2 login (Google, optional) | `spring-boot-starter-oauth2-client` | BOM-managed ✅ | Off by default (profile/property gated). |
| Redis | `spring-boot-starter-data-redis` (Lettuce 7.5.2) + `spring-boot-starter-cache` | BOM-managed ✅ | Phase 8. |
| Kafka | `spring-boot-starter-kafka` (Spring Kafka 4.1.0) | BOM-managed ✅ | Phase 8, optional profile. |
| Module boundaries / outbox | `org.springframework.modulith:spring-modulith-*` **2.1.x** | [RESEARCHED] | 2.1 GA on 2026-06-11 (Boot 4 line). Gives `ApplicationModules.verify()` boundary tests and a JPA Event Publication Registry (transactional outbox for in-process events, Kafka externalisation). Exact Boot 4.1 alignment to be confirmed in a Phase 1 spike. **[CONFIRM]** adopt or not. |
| AI core | `dev.langchain4j:langchain4j` **1.18.1** (stable) | [RESEARCHED] | Stable BOM line is 1.18.1. Uses Jackson **2.22**, while Boot manages Jackson 2 at **2.21.4** (see risk R-04). |
| AI Spring Boot starter | `dev.langchain4j:langchain4j-spring-boot4-starter` 1.18.1-**beta28** | [RESEARCHED] ⚠️ | **Beta**, and its published POM depends on Boot **4.0.5**, while we are on 4.1.0. **Recommendation: do not use the starter.** Wire LangChain4j beans manually in a `@Configuration`. That is ~50 lines and removes the beta dependency. |
| LLM providers | `langchain4j-ollama`, `langchain4j-open-ai` (or `-anthropic` / `-google-ai-gemini`) | [RESEARCHED] | Provider chosen by configuration. Hosted provider is **[CONFIRM]**. |
| Vector store adapter | `dev.langchain4j:langchain4j-pgvector` 1.16.3-**beta26** | [RESEARCHED] ⚠️ | **Beta**, and it owns its own table DDL. **Recommendation: do not use it.** Implement a small `EmbeddingStore<TextSegment>` adapter over our Flyway-managed `knowledge_chunk` table (`com.pgvector:pgvector` 0.1.x for the JDBC type, or plain SQL casts). Rationale in 06-ai-architecture.md §6. |
| Spring AI | `org.springframework.ai` 2.0.x (GA 2026-06-12, supports Boot 4.0/4.1) | [RESEARCHED] | **Not added initially.** It would duplicate LangChain4j. Re-evaluate only for a distinct capability (e.g. exposing an MCP server). This follows spec §5. |
| pgvector (DB) | `pgvector/pgvector:pg17` image locally; RDS PostgreSQL 17 supports the `vector` extension | [RESEARCHED] | Verify the extension version on the chosen AWS target in Phase 11. |
| Fuzzy search | PostgreSQL `pg_trgm` extension | built-in contrib | Medicine and customer name search. |
| Rate limiting | `com.bucket4j:bucket4j_jdk17-core` (in-memory, Phase 2), then `bucket4j_jdk17-lettuce` (Redis, Phase 8) | [CONFIRM] at Phase 2 | Or a ~40-line fixed-window limiter. Verify the Java 17 artifact line before adding. |
| PDF invoices | OpenPDF (LGPL/MPL) **or** OpenHTMLtoPDF + Thymeleaf template | to verify in Phase 6 | Licence must be compatible. Avoid iText (AGPL). |
| Mapping | MapStruct 1.6.x | [CONFIRM] | Optional. Hand-written mappers are acceptable at this size. Decide in Phase 1. |
| Architecture tests | Spring Modulith test **or** ArchUnit 1.4.x | [CONFIRM] | Pick one. Modulith preferred if adopted above. |
| Testcontainers | `org.testcontainers:testcontainers-postgresql`, `-kafka`, `com.redis:testcontainers-redis` (all BOM-managed) | BOM-managed ✅ | 2.x naming. |
| Logging | Logback (BOM) + `logstash-logback-encoder` for JSON logs | to verify in Phase 1 | Structured logging. Boot 4 also has built-in structured logging (`logging.structured.format.console=ecs`). **Prefer built-in, no extra dependency.** |

### Frontend (to pin in Phase 1) [PROPOSED]

React 19 + TypeScript 5.x + Vite (current major) + Tailwind CSS 4 + React Router 7 + TanStack Query 5 + React Hook Form 7 + Zod 4 + Axios 1.x + Recharts 3. Testing: Vitest + React Testing Library + MSW 2 + Playwright. Node 22.14 is installed and meets current Vite's Node requirement (≥ 20.19 / ≥ 22.12). Exact versions get pinned in `package.json` and verified with `npm run build && npm test` in Phase 1. None are installed yet.

## 4. Known compatibility risks

| ID | Risk | Mitigation |
|---|---|---|
| C-1 | LangChain4j 1.18 compiled against Jackson 2.22, Boot pins Jackson 2.21.4 | Phase 9 spike: run LangChain4j tool-calling tests with Boot's version. If they fail, override `jackson-2-bom.version` to 2.22.x (Jackson minor versions within 2.x are backward compatible). Document the override. |
| C-2 | LangChain4j Spring starters are beta and lag Boot minors | Manual bean configuration (decided above). |
| C-3 | springdoc minor versions bump Boot version | Pin exact version. Add an OpenAPI smoke test (`/v3/api-docs` returns 200) to CI. |
| C-4 | Spring Modulith ↔ Boot 4.1 alignment unconfirmed | Phase 1 spike. Fall back to ArchUnit + a hand-rolled outbox table if misaligned. |
| C-5 | Testcontainers needs Docker on CI and dev machines | GitHub Actions Ubuntu runners have Docker. Locally, Docker Desktop is present. |
| C-6 | Boot 4 tutorials online are scarce, and Boot 3 snippets break (`WebSecurityConfigurerAdapter`, `javax.*`, Jackson 2 `ObjectMapper` bean) | Code review checklist item. Use Boot 4 reference docs only. |

## 5. Local environment constraints

With ~7.5 GB RAM, running PostgreSQL + Redis + Kafka + Ollama (LLM) + backend + Vite dev server at once is **not realistic**. A 3B-parameter Ollama model alone needs ~2–4 GB. **[PROPOSED]** Docker Compose **profiles**:

| Profile | Services | When |
|---|---|---|
| (default) `core` | postgres (pgvector image), redis | Phases 1–7 daily development |
| `events` | + kafka (single KRaft broker, ~512 MB heap) | Phase 8 work only |
| `ai-local` | + ollama | Only if RAM allows. Otherwise use a hosted LLM via env var. |
| `full` | everything + backend + frontend containers | CI / demo machines |

## 6. Phase 1: dependencies added and verified (2026-11-26) [VERIFIED]

| Dependency | Version | Compatibility evidence | Verified by |
|---|---|---|---|
| `spring-boot-starter-flyway` + `flyway-database-postgresql` | 12.4.0 (Boot BOM) | Managed by Boot 4.1.0 | V1 migration on Testcontainers and Compose PostgreSQL 17.12 |
| `springdoc-openapi-starter-webmvc-ui` | **3.1.1** | Its parent POM is `spring-boot-starter-parent:4.1.0`. 3.2.x moved to Boot 4.2.0, so it was not chosen. | `/v3/api-docs` returns OpenAPI 3.1.0. Swagger UI 200. |
| `spring-modulith-api` / `spring-modulith-starter-test` | **2.1.3** | Built on Spring Framework 7.0.9 and Boot 4.1.3 (same 4.1 line; we run 4.1.0 / 7.0.8). Bytecode major version 61 = Java 17. 2.2.x targets Framework 7.1 / Boot 4.2. | `ModularityTests`: boundaries verified, and a deliberate violation fixture **is detected**. ArchUnit fallback not needed. |
| `testcontainers-postgresql`, `testcontainers-junit-jupiter` | 2.0.5 (Boot BOM) | Uses the 2.x package `org.testcontainers.postgresql` | 29 integration tests against Docker Engine 29.9.3 |
| `spring-boot-testcontainers` | 4.1.0 | `@ServiceConnection` | same |

Frontend (Node 22.14.0, npm 11.4.2):

| Package | Version | Note |
|---|---|---|
| vite / @vitejs/plugin-react | 8.3.8 / 6.3.0 | Vite needs Node ^20.19 or ≥ 22.12 ✅ |
| react / react-dom | 19.3.1 | |
| typescript | 7.0.2 | Template default (native compiler). `strict` + `noUncheckedIndexedAccess` enabled. |
| tailwindcss / @tailwindcss/vite | 4.3.5 | Peer vite ^8 ✅ |
| react-router | **^7.18** | 8.x requires Node ≥ 22.22.0 ✗ (TD-8) |
| @tanstack/react-query / axios | 5.108.4 / 1.21.1 | |
| vitest | 5.1.2 | Node ^22.12, vite ^8 ✅ |
| jsdom | **^28.1** | 31.x requires Node ≥ 22.22.2 ✗ (TD-8) |
| msw | 3.0.7 | Node ≥ 22.12 ✅. v3 renamed `onUnhandledRequest` to `onUnhandledFrame`. |
| @testing-library/react / dom / user-event / jest-dom | 16.3.3 / 10.4.2 / 14.6.13 / 7.0.1 | jest-dom 6.10.0 is deprecated upstream, so 7.x is used |
| oxlint | 1.95.0 | Template default linter |

Issues found and fixed during verification:
1. `spring.datasource.hikari.connection-timeout` binds to `long` (ms), so `10s` failed. Changed to `10000`.
2. The PostgreSQL JDBC session time zone defaulted to the JVM zone (`Asia/Calcutta`). Forced `SET TIME ZONE 'UTC'` via Hikari `connection-init-sql`. A test guards this.
3. Spring's built-in handlers (405, 404 no-resource, …) pass a `null` body to `handleExceptionInternal`, so `code`/`traceId` were missing. The body is now built from `ErrorResponse` before enrichment. Tests guard this.
4. Stale `target/` classes from the old package caused a duplicate `@SpringBootApplication`. Fixed by `mvnw clean`. No source change needed.

## Sources

- [langchain4j-spring-boot4-starter on Maven Central](https://central.sonatype.com/artifact/dev.langchain4j/langchain4j-spring-boot4-starter/1.18.1-beta28)
- [langchain4j 1.18.1 on Maven Central](https://central.sonatype.com/artifact/dev.langchain4j/langchain4j/1.18.1)
- [langchain4j-bom](https://central.sonatype.com/artifact/dev.langchain4j/langchain4j-bom/)
- [langchain4j-pgvector 1.16.3-beta26](https://central.sonatype.com/artifact/dev.langchain4j/langchain4j-pgvector/1.16.3-beta26)
- [springdoc-openapi GitHub](https://github.com/springdoc/springdoc-openapi) and [v3.0.1 release notes](https://newreleases.io/project/github/springdoc/springdoc-openapi/release/v3.0.1)
- [Spring AI 2.0.0 GA announcement](https://spring.io/blog/2026/06/12/spring-ai-2-0-0-GA-available-now/)
- [Spring Modulith 2.1 GA announcement](https://spring.io/blog/2026/06/11/spring-modulith-2-1-ga-2-0-7-and-1-4-12-released/)
