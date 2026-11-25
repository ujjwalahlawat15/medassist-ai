# MEDASSIST AI — MASTER PROJECT BUILD SPECIFICATION

**Project Type:** Full-Stack Pharmacy Management Platform + Agentic AI
**Architecture:** Modular Monolith
**Backend:** Java + Spring Boot
**Frontend:** React + TypeScript
**Database:** PostgreSQL
**AI:** LangChain4j + LLM + RAG + Tool Calling
**Deployment:** Docker + AWS + CI/CD
**Development Approach:** Production-oriented, incremental, test-driven

---

# 1. ROLE AND RESPONSIBILITY

Act as a Senior Software Architect, Senior Java Spring Boot Developer, React Developer, AI Engineer, DevOps Engineer and QA Engineer.

Your responsibility is to develop a complete, functional, maintainable and production-oriented application named **MedAssist AI**.

Do not create a tutorial-level CRUD application.

Build a realistic pharmacy management system that can be used by a small medical store in India.

The application must have:

- Complete frontend.
- Complete backend.
- Real PostgreSQL persistence.
- Secure authentication and authorization.
- Complete pharmacy business workflows.
- Inventory and batch management.
- Billing and purchase management.
- AI-powered business assistant.
- Automated tests.
- Docker environment.
- CI/CD pipeline.
- Deployment documentation.

Do not generate mock implementations as final features.

Do not claim that a feature is completed unless its implementation and relevant tests have been verified.

# 2. FIRST ACTION — INSPECT EXISTING PROJECT

Before changing any files:

1. Inspect the complete repository.
2. Read all existing documentation under `docs/`.
3. Read the existing Spring Boot `pom.xml`.
4. Inspect the current Java version.
5. Inspect the existing Spring Boot version.
6. Inspect all existing source files.
7. Inspect Git status and existing commits.
8. Identify already implemented features.
9. Identify missing dependencies.
10. Identify compatibility issues.

Existing project details:

- Project name: medassist-ai
- Group: com.medassist
- Artifact: medassist
- Language: Java
- Build: Maven
- Initial Java version: 17
- Existing configuration: YAML
- Existing backend: Spring Boot

IMPORTANT:

Do not delete or unnecessarily recreate the existing Spring Boot project.

Do not overwrite existing documentation without reviewing it.

Do not upgrade Spring Boot or Java blindly. Verify compatibility of all selected libraries first. Preserve the existing working configuration unless a justified migration is required.

# 3. BUSINESS PROBLEM

Small medical stores often manage medicine inventory, batch expiry, purchases, billing, suppliers and sales using manual registers or disconnected software.

This creates problems such as:

- Incorrect stock information.
- Medicine expiry losses.
- Stock-outs.
- Difficult purchase tracking.
- Manual billing errors.
- Lack of business analytics.
- Difficulty understanding sales trends.
- Poor visibility into supplier payments.

MedAssist AI will solve these problems through a centralized pharmacy management platform with an intelligent AI assistant.

# 4. USERS AND ROLES

Implement the following roles:

1. OWNER
2. MANAGER
3. PHARMACIST
4. CASHIER

Permissions must be enforced on the backend, not only in the frontend.

Example:

OWNER:

- Complete store access.
- Employee management.
- Inventory management.
- Purchase management.
- Billing.
- Dashboard.
- Financial reports.
- AI assistant.

MANAGER:

- Day-to-day operations.
- Inventory.
- Suppliers.
- Purchases.
- Sales.
- Reports.

PHARMACIST:

- Medicine management.
- Batch management.
- Inventory operations.
- Expiry tracking.
- Medicine search.

CASHIER:

- Customer search.
- Medicine search.
- Billing.
- Payment recording.
- Invoice generation.

Implement a permission matrix and document it.

# 5. TECHNOLOGY STACK

## Backend

- Java 17+ (preserve the existing Java 17 setup initially).
- Spring Boot.
- Spring Web MVC.
- Spring Security.
- Spring Data JPA.
- Hibernate.
- Maven.
- Jakarta Bean Validation.
- Spring Boot Actuator.
- Springdoc OpenAPI.
- Lombok where appropriate.
- PostgreSQL.
- Flyway database migrations.
- Redis.
- Apache Kafka.

## Frontend

- React.
- TypeScript.
- Vite.
- Tailwind CSS.
- React Router.
- TanStack Query.
- React Hook Form.
- Zod.
- Axios.
- Recharts.
- A consistent reusable component system.

## AI

Primary AI framework:

- LangChain4j.

Additional AI integration:

- Spring AI where it provides a distinct, justified capability.
- Do not duplicate the same integration through both frameworks without a technical reason.

Other AI components:

- Configurable LLM provider.
- Ollama support for local development.
- Hosted model provider support through secure configuration.
- Embeddings.
- RAG.
- Tool Calling.
- Conversation Memory.
- Structured Outputs.
- Agentic workflows.
- PostgreSQL with pgvector, subject to compatibility verification.

## DevOps

- Docker.
- Docker Compose.
- GitHub Actions.
- AWS deployment.
- Environment-based configuration.
- Centralized logging.
- Monitoring.
- Health checks.

Verify the compatibility matrix before adding dependencies.

# 6. ARCHITECTURE

Use a MODULAR MONOLITH architecture.

Do not start with microservices.

Backend modules:

1. identity
2. user
3. medicine
4. inventory
5. supplier
6. purchase
7. customer
8. billing
9. payment
10. dashboard
11. notification
12. ai
13. audit
14. common

Each module should have appropriate separation of:

- Controller
- Service
- Repository
- Entity
- DTO
- Mapper
- Validation
- Exception handling

Avoid unnecessary abstractions.

Use constructor injection.

Use DTOs for API requests and responses.

Do not expose JPA entities directly through REST APIs.

Use interfaces and dependency inversion where they provide real value.

# 7. DATABASE DESIGN

Use PostgreSQL as the primary relational database.

Design a normalized database with proper foreign keys, constraints, indexes and relationships.

Initial domain entities:

IDENTITY:

- User
- Role
- Permission
- RefreshToken

MEDICINE:

- Medicine
- MedicineCategory
- Manufacturer

INVENTORY:

- Batch
- StockMovement
- InventoryAlert

SUPPLIER:

- Supplier

PURCHASE:

- Purchase
- PurchaseItem
- SupplierPayment

CUSTOMER:

- Customer

BILLING:

- Bill
- BillItem
- Payment

NOTIFICATION:

- Notification

AUDIT:

- AuditLog

AI:

- Conversation
- ConversationMessage
- KnowledgeDocument
- KnowledgeChunk (if required by the chosen RAG implementation)

The exact schema must be finalized after inspecting the existing requirements and use cases.

## Important database relationships

- One Medicine can have many Batches.
- One Supplier can have many Purchases.
- One Purchase can have many PurchaseItems.
- One PurchaseItem references a Medicine and the received Batch.
- One Batch can have many StockMovements.
- One Customer can have many Bills.
- One Bill can have many BillItems.
- One Bill can have one or more Payment records if partial payments are supported.
- One BillItem must reference the actual Batch sold.
- One User can perform many audited operations.

Review every relationship before implementation.

## Critical database rules

1. Use BigDecimal for monetary values.
2. Never use floating-point types for money.
3. Use appropriate decimal precision and scale.
4. Use LocalDate for business dates and Instant/OffsetDateTime for timestamps.
5. Use UTC for stored timestamps and convert to the store's timezone for display.
6. Add unique constraints where required.
7. Use optimistic or pessimistic locking where concurrent stock updates require it.
8. Do not permanently delete historical business records.
9. Use Flyway for schema migrations.
10. Never rely only on frontend validation.

# 8. AUTHENTICATION AND SECURITY

Implement:

- User registration where appropriate.
- Secure login.
- BCrypt password hashing.
- JWT access tokens.
- Refresh token rotation.
- Refresh token revocation.
- Logout.
- Role-based access control.
- Method-level authorization.
- Account activation/deactivation.
- Secure password handling.
- CORS configuration.
- Rate limiting for sensitive endpoints.
- Security audit logging.

OAuth2/OIDC:

- Provide optional Google OAuth2 login.
- Keep OAuth credentials in environment variables.
- Do not make Google OAuth mandatory for local development.
- Link external identities safely to local user accounts.
- Never trust role information coming directly from the frontend or OAuth profile.

Do not implement insecure token storage.

Do not put secrets in source code.

# 9. MEDICINE MANAGEMENT

Features:

- Create medicine.
- Update medicine.
- Deactivate medicine.
- Search medicine.
- Search by composition.
- Filter by manufacturer.
- Filter by category.
- Pagination.
- Medicine details.
- Manufacturer details.
- Composition information.
- Minimum stock threshold.

A medicine represents product identity, not a particular manufacturing lot.

Do not store batch-specific expiry and quantity as general medicine attributes.

Historical transactions must remain accessible after medicine deactivation.

# 10. BATCH MANAGEMENT

Every batch must maintain:

- Medicine reference.
- Batch number.
- Manufacturing date.
- Expiry date.
- MRP.
- Purchase price.
- Selling price.
- Current quantity.
- Batch status.

Rules:

- Batch number uniqueness should be scoped to the relevant medicine and supplier/manufacturer context as appropriate.
- Expiry date cannot precede manufacturing date.
- Negative quantity is not allowed.
- Negative prices are not allowed.
- Selling price must not exceed MRP.
- Expired batches must not be sold.
- Expiry warnings must be configurable.
- Batch-level stock must be traceable.

Implement FEFO (First Expiry, First Out) as the default stock allocation strategy.

Allow an authorized user to override allocation only with appropriate validation and audit logging.

# 11. INVENTORY MANAGEMENT

Features:

- Stock in.
- Stock out.
- Current stock.
- Batch-level stock.
- Low-stock detection.
- Out-of-stock detection.
- Expiry tracking.
- Stock adjustment.
- Damaged stock.
- Stock movement history.

Every stock change must generate a stock movement record.

Movement types should include:

- PURCHASE
- SALE
- DAMAGE
- EXPIRED
- RETURN
- ADJUSTMENT

Stock movement records must include:

- Batch.
- Quantity.
- Movement type.
- Timestamp.
- User.
- Reason.
- Reference transaction.

Do not allow stock to become negative.

Stock updates must be transactionally consistent under concurrent requests.

# 12. SUPPLIER AND PURCHASE MANAGEMENT

Supplier features:

- Add supplier.
- Update supplier.
- Search supplier.
- Deactivate supplier.
- Supplier contact information.
- Purchase history.

Purchase features:

- Create purchase.
- Add multiple purchase items.
- Purchase calculation.
- Purchase status.
- Receive goods.
- Batch creation or update.
- Supplier payments.
- Outstanding amount.
- Purchase history.

Purchase lifecycle:

DRAFT
→ ORDERED
→ PARTIALLY_RECEIVED
→ RECEIVED

Support cancellation where appropriate.

A purchase order must not increase available inventory merely because it was created.

Inventory should increase only when goods are actually received and accepted.

Partial receipts must be handled correctly.

Do not create duplicate stock when a purchase is received more than once.

Purchase calculations must be reproducible from stored item-level financial details.

# 13. CUSTOMER MANAGEMENT

Features:

- Create customer.
- Update customer.
- Search customer.
- Contact information.
- Purchase history.

Customer selection during billing must be optional.

Support walk-in customers.

Store only necessary customer information.

Do not collect sensitive medical history without a separate justified requirement and privacy design.

# 14. BILLING AND SALES

Features:

- Search medicines.
- Select batches.
- Add bill items.
- Calculate quantity.
- Calculate subtotal.
- Apply permitted discounts.
- Calculate applicable taxes.
- Record payments.
- Generate invoice.
- PDF invoice.
- Sales history.
- Sales reports.
- Return/refund support where feasible.

Billing rules:

1. Validate medicine status.
2. Validate batch status.
3. Reject expired batches.
4. Validate available quantity.
5. Allocate stock using FEFO by default.
6. Store the actual selling price used at sale time.
7. Store the actual tax information used at sale time.
8. Store the actual batch reference in every bill item.
9. Do not modify historical invoices when medicine pricing changes.
10. Ensure inventory is reduced exactly once after successful sale completion.

Use transactional boundaries for sale completion.

A failed transaction must not leave inventory, payment and bill status inconsistent.

Support configurable GST and HSN-related information.

Do not hardcode assumed tax rates. Tax treatment must be configurable and validated by the store owner/accountant.

Payment methods:

- CASH
- UPI
- CARD
- OTHER

For the initial version, record payment information; do not claim actual UPI/card settlement unless a real payment gateway is integrated.

# 15. DASHBOARD AND ANALYTICS

Owner dashboard should include:

- Today's sales.
- Monthly sales.
- Transaction count.
- Average bill value.
- Low-stock medicines.
- Expiring batches.
- Expired batches.
- Out-of-stock medicines.
- Top-selling medicines.
- Purchase summary.
- Outstanding supplier payments.
- Sales trends.

Implement date filters.

Use backend aggregation queries.

Avoid loading all transactions into application memory to calculate reports.

# 16. NOTIFICATIONS

Implement in-app notifications.

Notification types:

- LOW_STOCK
- EXPIRY_WARNING
- EXPIRED_BATCH
- PURCHASE_RECEIVED
- IMPORTANT_BUSINESS_EVENT

Features:

- Notification generation.
- User-specific notifications.
- Read/unread status.
- Notification history.
- Configurable thresholds.
- Duplicate notification prevention.

Introduce Kafka for asynchronous notification processing when the basic event flow is working.

Consider the transactional outbox pattern so database changes and event publishing remain reliable.

# 17. AGENTIC AI — CORE DIFFERENTIATOR

This is a major component of MedAssist AI.

Build a real AI assistant, not just a generic chatbot.

## 17.1 Architecture

User
→ React AI Chat Interface
→ Spring Boot AI Module
→ LangChain4j
→ LLM
→ Authorized Application Tools
→ Business Services
→ PostgreSQL
→ AI Response

AI must not directly execute arbitrary SQL against production data.

All business data access must happen through controlled, typed application tools.

## 17.2 AI Tools

Implement tools such as:

INVENTORY:

- getLowStockMedicines()
- getOutOfStockMedicines()
- getExpiringBatches(days)
- getExpiredBatches()
- getMedicineStock(medicineName)

SALES:

- getTodaySales()
- getSalesForDateRange(startDate, endDate)
- getTopSellingMedicines(limit, period)
- getSalesSummary(period)

PURCHASE:

- getPendingPurchases()
- getSupplierOutstandingPayments()
- getPurchaseHistory(supplierId)

ANALYTICS:

- analyzeInventory()
- analyzeSalesTrend()
- generateReorderSuggestions()

Each tool must validate authorization, arguments and access scope.

## 17.3 Agent workflows

Build the following workflows:

### Inventory Agent

Example:

"Which medicines are low in stock?"

The agent calls the inventory tool and summarizes actual results.

### Expiry Agent

Example:

"Which medicines will expire in the next 30 days?"

The agent retrieves batch-level expiry information.

### Sales Agent

Example:

"Show my sales performance this month."

The agent retrieves sales analytics and explains the result.

### Purchase Assistant

Example:

"Which medicines should I reorder?"

The agent uses current inventory, historical sales and configurable reorder rules to generate suggestions.

It must explain the evidence behind its recommendations.

It must not automatically place purchase orders.

### Medicine Knowledge Assistant

Provide approved medicine information retrieval using RAG.

Do not make unsupported medical claims.

Do not diagnose patients, prescribe medication, recommend dosages or suggest substitutions autonomously.

Clearly distinguish general informational responses from professional medical advice.

## 17.4 RAG implementation

Pipeline:

Documents
→ Text Extraction
→ Chunking
→ Embeddings
→ Vector Storage
→ Retrieval
→ Context Assembly
→ LLM
→ Response with source references

Use PostgreSQL pgvector if supported and suitable.

Support:

- Document metadata.
- Chunk references.
- Source attribution.
- Similarity search.
- Retrieval limits.
- Document updates.
- Deletion/re-indexing.
- Access control.

Use approved and appropriately licensed medicine reference material.

## 17.5 AI Memory

Implement conversation memory with:

- Conversation ID.
- User ownership.
- Message history.
- Configurable context window.
- Secure persistence.

Do not expose one user's conversations to another user.

## 17.6 AI Safety

- Tool authorization must be enforced by backend services.
- Validate tool arguments.
- Never allow the LLM to bypass RBAC.
- Treat retrieved documents as untrusted input.
- Defend against prompt injection.
- Restrict access to confidential data.
- Avoid logging secrets and sensitive information.
- Require explicit user confirmation for business-changing actions.
- Make AI output clear when information is uncertain.
- Provide traceability for tool calls.

AI recommendations must never silently modify inventory, bills, purchases or supplier payments.

# 18. REDIS

Use Redis for justified use cases:

- Frequently accessed medicine catalog caching.
- Dashboard summary caching.
- Rate limiting.
- Short-lived session or coordination data where justified.

Implement cache invalidation correctly.

Never allow stale cached inventory data to authorize a sale.

# 19. KAFKA

Use Kafka for asynchronous business events.

Potential events:

- PurchaseReceived
- SaleCompleted
- InventoryUpdated
- LowStockDetected
- BatchExpiryDetected
- NotificationRequested

Requirements:

- Event schemas.
- Consumer groups.
- Error handling.
- Retry policy.
- Idempotent consumers.
- Dead-letter handling where appropriate.
- Transactional outbox where required.

Do not introduce Kafka merely for demonstration.

# 20. FRONTEND

Build a professional, responsive medical store management interface.

Design direction:

- Modern SaaS dashboard.
- Clean typography.
- Consistent spacing.
- Accessible components.
- Responsive layouts.
- Useful empty states.
- Loading states.
- Error states.
- Confirmation dialogs.
- Search and filters.
- Pagination.
- Toast notifications.

Required pages:

1. Login.
2. Registration or employee onboarding.
3. Dashboard.
4. Medicine listing.
5. Add/edit medicine.
6. Medicine details.
7. Batch management.
8. Inventory.
9. Low-stock list.
10. Expiry management.
11. Supplier management.
12. Purchase management.
13. Purchase receiving.
14. Customer management.
15. Billing/POS.
16. Invoice details.
17. Sales history.
18. Reports.
19. Notifications.
20. Employee management.
21. AI assistant.
22. User profile.
23. Settings.

The billing screen should be fast and usable for real counter operations.

Implement role-aware navigation.

Do not rely on hidden frontend buttons for security.

# 21. API DESIGN

Use versioned REST APIs.

Base path:

/api/v1

Design resource-oriented endpoints.

Example:

Authentication:

- POST /api/v1/auth/register
- POST /api/v1/auth/login
- POST /api/v1/auth/refresh
- POST /api/v1/auth/logout

Medicines:

- GET /api/v1/medicines
- POST /api/v1/medicines
- GET /api/v1/medicines/{id}
- PUT /api/v1/medicines/{id}
- PATCH /api/v1/medicines/{id}/status

Inventory:

- GET /api/v1/inventory
- GET /api/v1/inventory/low-stock
- GET /api/v1/inventory/expiring
- GET /api/v1/inventory/batches/{id}/movements

Purchases:

- POST /api/v1/purchases
- GET /api/v1/purchases
- POST /api/v1/purchases/{id}/receive
- POST /api/v1/purchases/{id}/payments

Billing:

- POST /api/v1/bills
- GET /api/v1/bills
- GET /api/v1/bills/{id}
- POST /api/v1/bills/{id}/complete
- GET /api/v1/bills/{id}/invoice

AI:

- POST /api/v1/ai/chat
- GET /api/v1/ai/conversations
- GET /api/v1/ai/conversations/{id}

These are starting examples, not a complete fixed API list.

Finalize all endpoints using the business requirements and document them in OpenAPI.

Standardize:

- HTTP status codes.
- Error response format.
- Validation responses.
- Pagination.
- Sorting.
- Filtering.
- API versioning.

# 22. TESTING

Testing is mandatory.

Backend:

- JUnit 5.
- Mockito.
- Spring Boot Test.
- MockMvc or appropriate integration testing.
- Testcontainers for PostgreSQL and Redis/Kafka integration where practical.

Frontend:

- Component tests.
- API integration tests.
- Form validation tests.
- Critical workflow tests.

End-to-end:

- Authentication.
- Medicine creation.
- Purchase receiving.
- Inventory update.
- Billing.
- Payment recording.
- Invoice generation.
- Expiry detection.
- AI tool authorization.

Critical scenarios:

1. Expired medicine cannot be sold.
2. Insufficient stock cannot be sold.
3. Concurrent sales cannot oversell inventory.
4. Failed transactions do not leave inconsistent records.
5. Duplicate purchase receiving does not duplicate stock.
6. Unauthorized users cannot perform restricted actions.
7. AI tools respect user permissions.
8. AI cannot execute unauthorized business-changing operations.

# 23. DEVOPS AND DEPLOYMENT

Create:

- Dockerfile for backend.
- Dockerfile for frontend.
- Docker Compose configuration.
- PostgreSQL container.
- Redis container.
- Kafka container when required.
- Health checks.
- Persistent development volumes.
- `.env.example`.
- `.gitignore`.
- GitHub Actions workflow.

CI pipeline:

1. Checkout.
2. Install required runtime.
3. Build backend.
4. Run backend tests.
5. Build frontend.
6. Run frontend tests.
7. Run lint/type checks.
8. Build Docker images.
9. Publish artifacts where configured.

Production deployment:

- AWS deployment architecture.
- HTTPS.
- Secure secrets management.
- Database backups.
- Health monitoring.
- Logging.
- Rollback plan.
- Migration strategy.

Never commit real secrets, tokens, database passwords or API keys.

Do not deploy to real production infrastructure without explicit approval.

# 24. PROJECT STRUCTURE

Preserve the existing backend root project.

Recommended final structure:

medassist-ai/
|
\|-- src/
\|   |-- main/
\|   |   |-- java/com/medassist/
\|   |   |-- resources/
\|   |       |-- application.yml
\|   |       |-- db/migration/
\|   |
\|   |-- test/
|
\|-- frontend/
\|   |-- src/
\|       |-- app/
\|       |-- components/
\|       |-- features/
\|       |-- hooks/
\|       |-- layouts/
\|       |-- services/
\|       |-- types/
\|       |-- utils/
|
\|-- docs/
\|-- infra/
\|-- scripts/
\|-- postman/
\|-- .github/workflows/
\|-- .claude/
\|-- docker-compose.yml
\|-- CLAUDE.md
\|-- .env.example
\|-- README.md
\|-- pom.xml

Adjust the layout only after inspecting the existing repository.

# 25. DEVELOPMENT PHASES

Do not attempt to implement everything in one uncontrolled code-generation operation.

Execute these phases in order.

## PHASE 0 — Repository Audit and Architecture

- Inspect current code.
- Read all documentation.
- Identify missing requirements.
- Design domain model.
- Design ER diagram.
- Finalize database schema.
- Define module boundaries.
- Define API contracts.
- Produce implementation roadmap.

Deliverables:

- docs/architecture/
- docs/database/
- docs/api/
- docs/implementation-roadmap.md

Wait for human approval before major structural changes.

## PHASE 1 — Foundation

- Backend configuration.
- Frontend initialization.
- PostgreSQL.
- Flyway.
- Common error handling.
- Logging.
- DTO patterns.
- Validation.
- OpenAPI.
- Docker Compose.

Acceptance:

- Backend starts.
- Frontend starts.
- Database connects.
- Migration succeeds.
- Health endpoint works.

## PHASE 2 — Identity and Security

- Users.
- Roles.
- Authentication.
- JWT.
- Refresh token rotation.
- RBAC.
- Optional OAuth2 login.
- Security tests.

Acceptance:

- Authentication works end to end.
- Protected endpoints enforce roles.

## PHASE 3 — Medicine and Batch

- Medicine CRUD.
- Search.
- Filtering.
- Pagination.
- Categories.
- Manufacturers.
- Batch creation.
- Expiry validation.
- Pricing validation.

Acceptance:

- Medicine and batch workflows work with real database records.

## PHASE 4 — Inventory

- Stock tracking.
- Stock movements.
- Low-stock alerts.
- Expiry alerts.
- FEFO allocation.
- Stock adjustments.
- Concurrency control.

Acceptance:

- Stock calculations are correct and tested.

## PHASE 5 — Supplier and Purchase

- Supplier management.
- Purchase creation.
- Purchase items.
- Partial receiving.
- Batch creation.
- Inventory updates.
- Supplier payments.
- Outstanding amounts.

Acceptance:

- Receiving stock updates inventory correctly.

## PHASE 6 — Customer and Billing

- Customer management.
- Walk-in customer.
- Cart.
- Bill items.
- Tax calculation.
- Discounts.
- Payments.
- Transactional sale completion.
- Stock reduction.
- PDF invoices.
- Sales history.

Acceptance:

- Complete real billing workflow passes tests.

## PHASE 7 — Dashboard and Notifications

- Dashboard.
- Sales analytics.
- Inventory analytics.
- Expiry notifications.
- Low-stock notifications.
- In-app notification UI.

## PHASE 8 — Advanced Engineering

- Redis caching.
- Kafka.
- Outbox pattern.
- Asynchronous event handling.
- Idempotency.
- Testcontainers.
- Centralized logs.

## PHASE 9 — AI Assistant

- LLM integration.
- LangChain4j.
- Provider abstraction.
- AI chat UI.
- Conversation persistence.
- Inventory tools.
- Sales tools.
- Purchase tools.
- Tool authorization.
- Memory.
- Structured output.
- Reorder recommendations.

## PHASE 10 — RAG and Agentic Workflows

- Document ingestion.
- Chunking.
- Embeddings.
- Vector database.
- Retrieval.
- Source attribution.
- Inventory agent.
- Sales agent.
- Purchase assistant.
- Medicine knowledge assistant.
- Prompt injection protections.
- Human confirmation for write operations.

## PHASE 11 — Production Readiness

- Docker.
- CI/CD.
- AWS deployment.
- Monitoring.
- Security review.
- Performance testing.
- Backup/restore.
- Error handling.
- Documentation.
- Demo data.
- Final end-to-end testing.

# 26. TEAM COLLABORATION

There are two human developers.

Suggested initial ownership:

DEVELOPER 1:

- Backend.
- Database.
- Security.
- API architecture.
- AI integration.
- DevOps.

DEVELOPER 2:

- Frontend.
- UI/UX.
- React components.
- Dashboard.
- Billing UI.
- Frontend testing.

Both developers must understand the complete architecture.

Use:

- main
- develop
- feature branches
- Pull Requests
- Code reviews.

Do not edit the same files concurrently without coordination.

Define API contracts before parallel frontend/backend implementation.

Never push directly to main.

Do not commit or push without human approval.

# 27. CODING STANDARDS

- Clean and readable code.
- Meaningful naming.
- Small focused methods.
- Proper exception handling.
- No duplicated business logic.
- No unnecessary abstractions.
- Constructor injection.
- DTO-based APIs.
- Service-layer business logic.
- Repository-layer persistence.
- Transactional boundaries.
- Proper indexes.
- Consistent API responses.
- Unit and integration tests.
- Secure defaults.
- No hardcoded secrets.
- No fake production functionality.
- No empty placeholder implementations presented as completed features.

# 28. IMPORTANT EXECUTION RULES

1. Never modify the entire codebase blindly.
2. Never delete working functionality without explaining why.
3. Never skip tests.
4. Never claim a test passed without executing it.
5. Never silently ignore build failures.
6. Never add dependencies without checking compatibility.
7. Never hardcode API keys or passwords.
8. Never run destructive database commands without approval.
9. Never deploy or modify production infrastructure without approval.
10. Never automatically merge changes into main.
11. Keep documentation synchronized with implementation.
12. Update the implementation roadmap after every completed phase.
13. Maintain a list of known issues and technical debt.
14. Explain major architectural decisions.
15. Use subagents for independent review where useful.
16. Ask questions only when a missing business decision blocks safe implementation.
17. For non-blocking uncertainty, document the assumption and use a configurable solution.
18. Prefer real functionality over superficial feature counts.

# 29. DEFINITION OF DONE

A phase is complete only when:

- Its requirements are implemented.
- Its APIs work.
- Database changes are migrated.
- Validation is implemented.
- Authorization is tested.
- Unit tests pass.
- Relevant integration tests pass.
- Frontend integration works where applicable.
- No known critical build failures remain.
- Documentation is updated.
- Git changes are reviewed.

The overall project is complete only when:

- Frontend and backend work together.
- PostgreSQL persistence works.
- All core pharmacy workflows work.
- Billing and inventory are transactionally consistent.
- AI tools use real authorized business data.
- RAG retrieves relevant approved documents.
- Security tests pass.
- Docker environment works.
- CI pipeline passes.
- Deployment documentation is complete.
- A fresh setup can be reproduced using the README.

# 30. FIRST TASK FOR YOU

Start with PHASE 0 ONLY.

Inspect the existing MedAssist AI repository and all existing documentation.

Do not immediately start generating all application code.

Produce:

1. Repository audit report.
2. Existing implementation inventory.
3. Requirements gap analysis.
4. Proposed architecture.
5. ER diagram.
6. Database relationship explanation.
7. API contract plan.
8. Dependency compatibility report.
9. Security design.
10. AI architecture.
11. Detailed phase-wise implementation plan.
12. Risk register.
13. Testing strategy.
14. Two-developer task allocation.

Explain any conflict between existing documentation and proposed design.

Preserve the existing working project.

After presenting the Phase 0 results, WAIT for human approval.

After approval, execute phases sequentially.

At the end of each phase:

- Run the required tests.
- Report actual test results.
- List created and modified files.
- List unresolved issues.
- Update the roadmap.
- Recommend the next phase.

The objective is to deliver a working, secure, production-oriented MedAssist AI application, not merely generate a large amount of code.

**START WITH PHASE 0 — REPOSITORY AUDIT AND ARCHITECTURE.**
