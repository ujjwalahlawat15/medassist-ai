# MedAssist AI - Functional Requirements

## FR-001: User Authentication

The system shall allow users to securely register and log in.

### Requirements
- User registration
- User login
- Password hashing
- JWT-based authentication
- Refresh token
- Logout
- Role-based authorization

---

## FR-002: User and Role Management

The system shall allow the owner to manage users and their roles.

### Roles
- OWNER
- MANAGER
- PHARMACIST
- CASHIER

### Requirements
- Create user
- Update user
- Disable user
- Assign role
- View users

---

## FR-003: Medicine Management

The system shall allow authorized users to manage medicines.

### Requirements
- Add medicine
- Update medicine
- Delete/deactivate medicine
- Search medicine
- Filter medicine
- Pagination
- Category management
- Manufacturer information
- Composition information

---

## FR-004: Batch Management

The system shall maintain medicine inventory at batch level.

### Requirements
- Batch number
- Manufacturing date
- Expiry date
- Purchase price
- Selling price
- MRP
- Quantity

---

## FR-005: Inventory Management

The system shall track medicine stock and stock movements.

### Requirements
- Add stock
- Remove stock
- Stock adjustment
- View current stock
- Low-stock detection
- Expiry detection
- Stock movement history

---

## FR-006: Supplier Management

The system shall allow authorized users to manage suppliers.

### Requirements
- Add supplier
- Update supplier
- Deactivate supplier
- View supplier details
- Search suppliers

---

## FR-007: Purchase Management

The system shall allow users to record medicine purchases from suppliers.

### Requirements
- Create purchase
- Add purchase items
- Update inventory after purchase
- Track purchase amount
- Track supplier payment
- Track outstanding amount
- View purchase history

---

## FR-008: Customer Management

The system shall maintain customer information and purchase history.

### Requirements
- Add customer
- Update customer
- Search customer
- View purchase history
- View customer details

---

## FR-009: Billing and Sales

The system shall allow authorized users to create customer bills.

### Requirements
- Search medicine
- Add medicine to cart
- Calculate quantity
- Calculate subtotal
- Apply discount
- Calculate GST
- Calculate final amount
- Record payment
- Generate invoice
- Update inventory after sale

---

## FR-010: Dashboard

The system shall provide business insights through a dashboard.

### Dashboard Metrics
- Today's sales
- Monthly sales
- Number of transactions
- Low-stock medicines
- Expiring medicines
- Top-selling medicines
- Purchase summary

---

## FR-011: AI Store Assistant

The system shall provide an AI-powered assistant for store operations.

### Example Queries

- Which medicines are low in stock?
- Which medicines expire within 30 days?
- What were today's sales?
- Which medicines should be reordered?
- Show me the top-selling medicines.
- Tell me about a medicine.

The AI assistant shall access business data only through
controlled application tools.

---

## FR-012: Notifications

The system shall generate notifications for important events.

### Notifications
- Low stock
- Medicine expiry
- Purchase updates
- Important system events