# MedAssist AI - Project Scope

## 1. Scope Strategy

MedAssist AI will be developed incrementally.

The project will first deliver a complete core pharmacy management
workflow and then introduce advanced engineering, AI and DevOps
capabilities.

Features are categorized into three priorities:

- P0 - Must Have
- P1 - Important
- P2 - Advanced

---

# 2. P0 - Must Have

These features are required for the core product.

## Authentication & Authorization

- User registration
- User login
- JWT authentication
- Refresh token
- Role-based authorization

## User Management

- Employee creation
- Employee activation/deactivation
- Role management

## Medicine Management

- Add medicine
- Update medicine
- Deactivate medicine
- Search medicine
- Filter medicine
- Pagination

## Batch Management

- Batch number
- Manufacturing date
- Expiry date
- MRP
- Purchase price
- Selling price
- Batch quantity

## Inventory

- Stock in
- Stock out
- Current stock
- Low-stock detection
- Expiry detection
- Stock adjustment
- Stock movement history

## Supplier

- Supplier management
- Supplier search
- Supplier activation/deactivation

## Purchase

- Create purchase
- Purchase items
- Purchase amount
- Supplier payment
- Outstanding amount
- Purchase history

## Customer

- Customer creation
- Customer update
- Customer search
- Purchase history

## Billing

- Medicine search
- Cart
- Bill calculation
- Discount
- GST
- Payment
- Invoice generation
- Inventory update after sale
- Sales history

## Dashboard

- Today's sales
- Monthly sales
- Transaction count
- Low-stock medicines
- Expiring medicines
- Top-selling medicines

---

# 3. P1 - Important

These features will be implemented after the core MVP.

## AI Store Assistant

- Natural language queries
- Inventory queries
- Expiry queries
- Sales queries
- Tool calling
- Controlled database access

## AI Purchase Assistant

- Stock analysis
- Historical sales analysis
- Reorder recommendations

## AI Medicine Knowledge

- Medicine knowledge base
- RAG
- Vector database
- AI-powered knowledge search

## Notifications

- Low-stock notification
- Expiry notification
- Purchase notification

## Engineering

- Redis caching
- Kafka event processing
- Centralized logging
- Integration testing
- Dockerized development environment

---

# 4. P2 - Advanced / Future

These features are intentionally outside the initial release.

- Prescription OCR
- WhatsApp integration
- Advanced demand forecasting
- Multi-store management
- Mobile application
- Kubernetes
- Advanced multi-agent workflows
- Advanced analytics
- Terraform infrastructure
- Full observability stack

---

# 5. Initial Architecture Strategy

The application will initially be developed as a modular monolith.

The system will be designed so that selected modules can later
be extracted into independent microservices if required.

Initial architecture:

React Frontend
|
v
Spring Boot Backend
|
+---- PostgreSQL
|
+---- Redis
|
+---- AI Layer
|
+---- Kafka (later)

---

# 6. Release Strategy

## Release 1 - Core MVP

Target:
Complete core pharmacy management workflow.

Includes:

- Authentication
- Users
- Medicines
- Batches
- Inventory
- Suppliers
- Purchases
- Customers
- Billing
- Dashboard

## Release 2 - Intelligent Platform

Includes:

- AI Assistant
- Tool Calling
- RAG
- Redis
- Kafka
- Notifications

## Release 3 - Production Expansion

Includes:

- Cloud deployment
- Advanced monitoring
- OCR
- Advanced AI agents
- Microservices
- Infrastructure as Code