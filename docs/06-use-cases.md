# MedAssist AI - Use Cases

## 1. Actors

### 1.1 Owner

The owner has full access to store management and business
operations.

### 1.2 Manager

The manager manages day-to-day store operations including
inventory, purchases and sales.

### 1.3 Pharmacist

The pharmacist manages medicines, batches, inventory and
medicine-related operations.

### 1.4 Cashier

The cashier handles customers, billing and payments.

### 1.5 Customer

The customer purchases medicines and receives invoices.

### 1.6 AI Assistant

The AI Assistant interacts with authorized application tools
to retrieve and analyze store information.

---

# 2. Authentication Use Cases

## UC-001 - Register User

**Actor:** User

**Goal:** Create an account.

**Preconditions:**
- User is not already registered.

**Main Flow:**
1. User provides registration information.
2. System validates the information.
3. System checks whether the email already exists.
4. System securely stores the password.
5. System creates the user.
6. System returns successful registration response.

---

## UC-002 - Login

**Actor:** User

**Goal:** Authenticate into the system.

**Main Flow:**
1. User provides credentials.
2. System validates credentials.
3. System verifies the user's account status.
4. System generates authentication tokens.
5. System returns the authenticated user information.

---

## UC-003 - Manage Employee

**Actor:** Owner

**Goal:** Manage employee accounts and roles.

**Main Flow:**
1. Owner opens employee management.
2. Owner creates or updates an employee.
3. Owner assigns a role.
4. System validates authorization.
5. System stores the employee information.

---

# 3. Medicine Use Cases

## UC-004 - Add Medicine

**Actor:** Pharmacist

**Goal:** Add a medicine to the system.

**Main Flow:**
1. Pharmacist provides medicine information.
2. System validates the data.
3. System checks for duplicate medicine.
4. System creates the medicine.
5. System returns the created medicine.

---

## UC-005 - Update Medicine

**Actor:** Pharmacist

**Goal:** Update medicine information.

**Main Flow:**
1. Pharmacist searches for the medicine.
2. Pharmacist updates the required information.
3. System validates the information.
4. System updates the medicine.

---

## UC-006 - Search Medicine

**Actor:** Pharmacist / Cashier

**Goal:** Find a medicine quickly.

**Main Flow:**
1. User enters search criteria.
2. System searches active medicines.
3. System applies filters if provided.
4. System returns matching medicines.

---

## UC-007 - Deactivate Medicine

**Actor:** Pharmacist / Owner

**Goal:** Prevent a discontinued medicine from being used
in new transactions.

**Main Flow:**
1. Authorized user selects a medicine.
2. User requests deactivation.
3. System verifies authorization.
4. System marks the medicine inactive.
5. Historical records remain available.

---

# 4. Batch & Inventory Use Cases

## UC-008 - Create Medicine Batch

**Actor:** Pharmacist

**Goal:** Record a new medicine batch.

**Main Flow:**
1. Pharmacist selects a medicine.
2. Pharmacist provides batch information.
3. System validates batch data.
4. System creates the batch.
5. Batch becomes available for inventory operations.

---

## UC-009 - Receive Stock

**Actor:** Pharmacist / Manager

**Goal:** Increase inventory when purchased stock is received.

**Main Flow:**
1. User selects the relevant purchase.
2. User confirms received items.
3. System creates or updates batches.
4. System increases inventory.
5. System records a stock movement.

---

## UC-010 - Adjust Stock

**Actor:** Pharmacist / Manager

**Goal:** Correct inventory for damage, loss or other reasons.

**Main Flow:**
1. User selects a batch.
2. User provides adjustment quantity.
3. User provides adjustment reason.
4. System validates the adjustment.
5. System updates inventory.
6. System records the stock movement.

---

## UC-011 - View Low Stock

**Actor:** Owner / Manager / Pharmacist

**Goal:** Identify medicines requiring reorder.

**Main Flow:**
1. User requests low-stock medicines.
2. System compares current stock with minimum stock level.
3. System returns medicines below the threshold.

---

## UC-012 - View Expiring Batches

**Actor:** Owner / Manager / Pharmacist

**Goal:** Identify medicines approaching expiry.

**Main Flow:**
1. User requests expiry information.
2. System checks batch expiry dates.
3. System identifies approaching and expired batches.
4. System returns the results.

---

# 5. Supplier & Purchase Use Cases

## UC-013 - Manage Supplier

**Actor:** Owner / Manager

**Goal:** Manage supplier information.

**Main Flow:**
1. User creates or updates supplier information.
2. System validates the data.
3. System stores the supplier information.

---

## UC-014 - Create Purchase

**Actor:** Manager

**Goal:** Record a purchase from a supplier.

**Main Flow:**
1. Manager selects an active supplier.
2. Manager adds purchase items.
3. Manager provides quantities and pricing.
4. System calculates the purchase total.
5. System creates the purchase.
6. Purchase remains pending until stock is received.

---

## UC-015 - Receive Purchase

**Actor:** Manager / Pharmacist

**Goal:** Confirm that purchased medicines have been received.

**Main Flow:**
1. User selects a pending purchase.
2. User confirms received items.
3. System validates quantities.
4. System creates or updates batches.
5. System increases inventory.
6. System records stock movements.
7. Purchase status becomes received.

---

## UC-016 - Record Supplier Payment

**Actor:** Owner / Manager

**Goal:** Record payment made to a supplier.

**Main Flow:**
1. User selects a purchase.
2. User enters payment amount.
3. System validates the amount.
4. System records the payment.
5. System recalculates outstanding amount.

---

# 6. Customer Use Cases

## UC-017 - Create Customer

**Actor:** Cashier

**Goal:** Create a customer record.

**Main Flow:**
1. Cashier provides customer information.
2. System validates the information.
3. System creates the customer.

---

## UC-018 - Search Customer

**Actor:** Cashier / Owner

**Goal:** Find an existing customer.

**Main Flow:**
1. User provides name or contact information.
2. System searches customer records.
3. System returns matching customers.

---

## UC-019 - View Customer Purchase History

**Actor:** Owner / Authorized User

**Goal:** View previous customer purchases.

**Main Flow:**
1. User selects a customer.
2. System retrieves completed sales.
3. System returns the customer's purchase history.

---

# 7. Billing Use Cases

## UC-020 - Create Bill

**Actor:** Cashier

**Goal:** Create a customer bill.

**Main Flow:**
1. Cashier starts a new bill.
2. Cashier optionally selects a customer.
3. Cashier searches medicines.
4. Cashier selects available batches.
5. Cashier adds items and quantities.
6. System validates stock.
7. System calculates subtotal.
8. System applies discount.
9. System calculates applicable GST.
10. System calculates final amount.

---

## UC-021 - Process Payment

**Actor:** Cashier

**Goal:** Complete payment for a bill.

**Main Flow:**
1. Cashier selects payment method.
2. Customer provides payment.
3. System validates the payment.
4. System records the payment.
5. Bill becomes paid or appropriately marked.

---

## UC-022 - Complete Sale

**Actor:** System

**Goal:** Complete a successful sale.

**Main Flow:**
1. Payment is successfully completed.
2. System confirms the sale.
3. System decreases the relevant batch inventory.
4. System records stock movements.
5. System finalizes the bill.
6. System generates an invoice.

---

# 8. Dashboard & Reporting Use Cases

## UC-023 - View Dashboard

**Actor:** Owner / Manager

**Goal:** Monitor business performance.

**Main Flow:**
1. User opens the dashboard.
2. System retrieves sales metrics.
3. System retrieves inventory metrics.
4. System retrieves purchase metrics.
5. System displays the relevant information.

---

## UC-024 - View Sales Report

**Actor:** Owner / Manager

**Goal:** Analyze sales performance.

**Main Flow:**
1. User selects a date range.
2. System retrieves completed sales.
3. System calculates sales metrics.
4. System returns the report.

---

# 9. Notification Use Cases

## UC-025 - Generate Low Stock Notification

**Actor:** System

**Goal:** Notify users about low-stock medicines.

**Main Flow:**
1. Inventory status is evaluated.
2. System identifies low-stock medicines.
3. System generates a notification.
4. Authorized users can view the notification.

---

## UC-026 - Generate Expiry Notification

**Actor:** System

**Goal:** Notify users about approaching medicine expiry.

**Main Flow:**
1. System evaluates batch expiry dates.
2. System identifies batches approaching expiry.
3. System generates notifications.
4. Authorized users can view the notifications.

---

# 10. AI Use Cases

## UC-027 - Ask AI Store Assistant

**Actor:** Owner / Manager / Pharmacist

**Goal:** Query store information using natural language.

**Example:**

"Which medicines are low in stock?"

**Main Flow:**
1. User sends a natural-language query.
2. AI analyzes the request.
3. AI determines the required application tool.
4. AI calls the authorized tool.
5. Application retrieves the requested data.
6. AI interprets the result.
7. AI returns a natural-language response.

---

## UC-028 - AI Inventory Analysis

**Actor:** Owner / Manager

**Goal:** Analyze inventory using AI.

**Example:**

"Which medicines need to be reordered?"

**Main Flow:**
1. User asks the AI.
2. AI identifies inventory and sales information required.
3. AI calls the appropriate tools.
4. Application retrieves the data.
5. AI analyzes the data.
6. AI provides recommendations.

---

## UC-029 - AI Sales Analysis

**Actor:** Owner / Manager

**Goal:** Understand sales performance.

**Example:**

"Why were sales lower this month?"

**Main Flow:**
1. User sends the query.
2. AI identifies the required sales data.
3. AI calls authorized analytics tools.
4. Application returns relevant data.
5. AI analyzes the information.
6. AI provides an explanation.

---

## UC-030 - AI Medicine Knowledge Search

**Actor:** Pharmacist

**Goal:** Retrieve information from the approved medicine knowledge base.

**Main Flow:**
1. Pharmacist asks a medicine-related informational question.
2. AI generates a search representation.
3. Vector store is queried.
4. Relevant knowledge is retrieved.
5. AI generates a response using the retrieved information.

AI responses are informational and should not replace
professional medical advice or prescribe treatment.