# MedAssist AI - User Stories

## 1. Authentication & Authorization

### US-001 - User Registration
**As a** user,  
**I want to** register an account,  
**so that** I can access the MedAssist platform.

### US-002 - User Login
**As a** user,  
**I want to** securely log in,  
**so that** I can access features according to my role.

### US-003 - Token Refresh
**As a** logged-in user,  
**I want to** refresh my authentication token,  
**so that** I can continue using the application without logging in repeatedly.

### US-004 - Role-Based Access
**As an** owner,  
**I want to** assign roles to employees,  
**so that** users can access only the features permitted to their roles.


---

## 2. User Management

### US-005 - Create Employee
**As an** owner,  
**I want to** create employee accounts,  
**so that** employees can access the system.

### US-006 - Disable Employee
**As an** owner,  
**I want to** disable an employee account,  
**so that** former or inactive employees cannot access the system.

### US-007 - View Employees
**As an** owner,  
**I want to** view employees and their assigned roles,  
**so that** I can manage store access.


---

## 3. Medicine Management

### US-008 - Add Medicine
**As a** pharmacist,  
**I want to** add a medicine to the system,  
**so that** it can be managed in the store inventory.

### US-009 - Update Medicine
**As a** pharmacist,  
**I want to** update medicine information,  
**so that** the medicine catalog remains accurate.

### US-010 - Deactivate Medicine
**As a** pharmacist,  
**I want to** deactivate a medicine,  
**so that** discontinued medicines are no longer available for new transactions.

### US-011 - Search Medicine
**As a** pharmacist,  
**I want to** search medicines by name,  
**so that** I can quickly find a medicine.

### US-012 - Search by Composition
**As a** pharmacist,  
**I want to** search medicines by composition,  
**so that** I can find medicines containing a particular composition.

### US-013 - Filter Medicines
**As a** pharmacist,  
**I want to** filter medicines by category or manufacturer,  
**so that** I can find relevant medicines quickly.

### US-014 - Paginate Medicines
**As a** user,  
**I want to** view medicines in paginated results,  
**so that** large medicine catalogs can be loaded efficiently.


---

## 4. Batch Management

### US-015 - Add Medicine Batch
**As a** pharmacist,  
**I want to** record medicine batches,  
**so that** inventory can be tracked accurately at batch level.

### US-016 - Track Batch Expiry
**As a** pharmacist,  
**I want to** track the expiry date of every batch,  
**so that** medicines approaching expiry can be identified.

### US-017 - Track Batch Pricing
**As a** pharmacist,  
**I want to** record purchase price, selling price and MRP for each batch,  
**so that** billing and profit calculations remain accurate.


---

## 5. Inventory Management

### US-018 - Add Stock
**As a** pharmacist,  
**I want to** add stock when a purchase is received,  
**so that** the available inventory remains accurate.

### US-019 - Remove Stock
**As a** pharmacist,  
**I want to** remove stock when medicines are sold or adjusted,  
**so that** inventory reflects actual stock.

### US-020 - View Current Stock
**As a** pharmacist,  
**I want to** view the current stock of medicines,  
**so that** I know how many units are available.

### US-021 - Low Stock Detection
**As an** owner,  
**I want to** see medicines with low stock,  
**so that** I can reorder them before they run out.

### US-022 - Expiry Detection
**As an** owner,  
**I want to** see medicines approaching expiry,  
**so that** I can take appropriate action before they expire.

### US-023 - Stock Movement History
**As an** owner,  
**I want to** view stock movement history,  
**so that** I can understand how inventory changed over time.

### US-024 - Stock Adjustment
**As a** pharmacist,  
**I want to** manually adjust stock when required,  
**so that** the system can reflect damaged, lost or corrected inventory.


---

## 6. Supplier Management

### US-025 - Add Supplier
**As an** owner,  
**I want to** add suppliers,  
**so that** supplier information is maintained digitally.

### US-026 - Update Supplier
**As an** owner,  
**I want to** update supplier information,  
**so that** supplier records remain accurate.

### US-027 - Search Supplier
**As a** manager,  
**I want to** search suppliers,  
**so that** I can quickly find supplier information.

### US-028 - Deactivate Supplier
**As an** owner,  
**I want to** deactivate a supplier,  
**so that** inactive suppliers cannot be selected for new purchases.


---

## 7. Purchase Management

### US-029 - Create Purchase
**As a** manager,  
**I want to** record a medicine purchase from a supplier,  
**so that** the incoming stock is reflected in inventory.

### US-030 - Add Purchase Items
**As a** manager,  
**I want to** add multiple medicines and batches to a purchase,  
**so that** an entire supplier purchase can be recorded.

### US-031 - Track Purchase Amount
**As a** manager,  
**I want to** see the total purchase amount,  
**so that** I can track purchasing expenses.

### US-032 - Track Supplier Payment
**As an** owner,  
**I want to** record payments made to suppliers,  
**so that** supplier accounts remain accurate.

### US-033 - Track Outstanding Amount
**As an** owner,  
**I want to** see outstanding supplier payments,  
**so that** I can manage pending payments.

### US-034 - View Purchase History
**As an** owner,  
**I want to** view purchase history,  
**so that** I can analyze purchasing patterns.


---

## 8. Customer Management

### US-035 - Create Customer
**As a** cashier,  
**I want to** create a customer record,  
**so that** customer information can be maintained.

### US-036 - Update Customer
**As a** cashier,  
**I want to** update customer information,  
**so that** customer records remain accurate.

### US-037 - Search Customer
**As a** cashier,  
**I want to** search customers,  
**so that** I can quickly find existing customers.

### US-038 - View Purchase History
**As an** owner,  
**I want to** view a customer's purchase history,  
**so that** I can understand previous purchases.


---

## 9. Billing & Sales

### US-039 - Search Medicine During Billing
**As a** cashier,  
**I want to** search for medicines while creating a bill,  
**so that** I can quickly add medicines to the transaction.

### US-040 - Add Medicines to Cart
**As a** cashier,  
**I want to** add multiple medicines to a cart,  
**so that** I can create a complete customer bill.

### US-041 - Calculate Bill Amount
**As a** cashier,  
**I want the system to** automatically calculate subtotal, discount, GST and final amount,  
**so that** billing is accurate.

### US-042 - Record Payment
**As a** cashier,  
**I want to** record the customer's payment method,  
**so that** each transaction is properly tracked.

### US-043 - Generate Invoice
**As a** cashier,  
**I want to** generate an invoice after a successful sale,  
**so that** I can provide a bill to the customer.

### US-044 - Update Inventory After Sale
**As a** system,  
**I want to** reduce inventory after a successful sale,  
**so that** stock remains accurate.

### US-045 - View Sales History
**As an** owner,  
**I want to** view sales history,  
**so that** I can analyze previous transactions.


---

## 10. Dashboard & Reports

### US-046 - View Today's Sales
**As an** owner,  
**I want to** see today's sales,  
**so that** I can monitor daily business performance.

### US-047 - View Monthly Sales
**As an** owner,  
**I want to** see monthly sales,  
**so that** I can track business performance over time.

### US-048 - View Top-Selling Medicines
**As an** owner,  
**I want to** see the top-selling medicines,  
**so that** I can understand customer demand.

### US-049 - View Inventory Summary
**As an** owner,  
**I want to** see low-stock and expiring medicines on the dashboard,  
**so that** I can quickly identify important inventory issues.


---

## 11. AI Store Assistant

### US-050 - Query Inventory Using AI
**As an** owner,  
**I want to** ask the AI which medicines are low in stock,  
**so that** I can quickly identify medicines that need reordering.

### US-051 - Query Expiring Medicines Using AI
**As an** owner,  
**I want to** ask the AI which medicines will expire soon,  
**so that** I can take action before they expire.

### US-052 - AI Sales Analysis
**As an** owner,  
**I want the AI to** analyze sales data,  
**so that** I can understand changes in business performance.

### US-053 - AI Purchase Recommendation
**As an** owner,  
**I want the AI to** recommend medicines for reorder based on stock levels and historical sales,  
**so that** purchasing decisions become easier.

### US-054 - AI Medicine Knowledge Search
**As a** pharmacist,  
**I want to** ask the AI for information from the store's medicine knowledge base,  
**so that** I can quickly retrieve relevant information.

### US-055 - Natural Language Store Queries
**As an** owner,  
**I want to** ask questions about store data using natural language,  
**so that** I do not have to manually search through multiple screens.

Examples:

- "Show today's sales."
- "Which medicines are low in stock?"
- "Which medicines expire next month?"
- "What were the top-selling medicines this week?"


---

## 12. Notifications

### US-056 - Low Stock Notification
**As an** owner,  
**I want to** receive notifications when medicines fall below their minimum stock level,  
**so that** I can reorder them on time.

### US-057 - Expiry Notification
**As an** owner,  
**I want to** receive notifications when medicines are approaching expiry,  
**so that** I can take appropriate action.

### US-058 - Purchase Notification
**As an** owner,  
**I want to** receive notifications when important purchase operations are completed,  
**so that** I can keep track of inventory activity.


---

## 13. Audit & Security

### US-059 - Track Important Actions
**As an** owner,  
**I want important inventory, billing and user-management actions to be recorded,  
**so that** I can audit changes made in the system.

### US-060 - Secure Sensitive Operations
**As an** owner,  
**I want sensitive operations to require appropriate authorization,  
**so that** unauthorized users cannot perform critical actions.