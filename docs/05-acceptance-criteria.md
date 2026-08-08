# MedAssist AI - Acceptance Criteria

## Authentication & Authorization

### US-001 - User Registration

**User Story**

As a user, I want to register an account,
so that I can access the MedAssist platform.

**Acceptance Criteria**

#### AC-001.1 - Valid Registration

Given a user provides valid registration details,

When the registration request is submitted,

Then the system should create the user account successfully.

#### AC-001.2 - Duplicate Email

Given an email address is already registered,

When another user attempts to register using the same email,

Then the system should reject the request.

#### AC-001.3 - Invalid Email

Given an invalid email address is provided,

When the registration request is submitted,

Then the system should reject the request with a validation error.

#### AC-001.4 - Password Security

Given a valid password is provided,

When the account is created,

Then the password must not be stored in plain text.

---

### US-002 - User Login

**User Story**

As a user, I want to securely log in,
so that I can access features according to my role.

**Acceptance Criteria**

#### AC-002.1 - Valid Login

Given a registered user provides valid credentials,

When the login request is submitted,

Then the system should authenticate the user successfully.

#### AC-002.2 - Invalid Password

Given a registered user provides an incorrect password,

When the login request is submitted,

Then the system should reject the login attempt.

#### AC-002.3 - Unknown User

Given the email does not belong to a registered user,

When the login request is submitted,

Then the system should reject the login attempt.

#### AC-002.4 - Successful Authentication

Given valid credentials,

When authentication succeeds,

Then the system should issue an access token.

---

### US-003 - Token Refresh

**User Story**

As a logged-in user, I want to refresh my authentication token,
so that I can continue using the application without logging in repeatedly.

**Acceptance Criteria**

#### AC-003.1 - Valid Refresh Token

Given a valid refresh token,

When the refresh endpoint is called,

Then the system should issue a new access token.

#### AC-003.2 - Invalid Refresh Token

Given an invalid or expired refresh token,

When the refresh endpoint is called,

Then the system should reject the request.

---

### US-004 - Role-Based Access

**User Story**

As an owner, I want to assign roles to employees,
so that users can access only the features permitted to their roles.

**Acceptance Criteria**

#### AC-004.1 - Authorized Access

Given a user has the required role,

When the user accesses a protected resource,

Then the request should be allowed.

#### AC-004.2 - Unauthorized Access

Given a user does not have the required role,

When the user accesses a protected resource,

Then the request should be rejected.

#### AC-004.3 - Unauthenticated Access

Given a user is not authenticated,

When the user accesses a protected resource,

Then the request should be rejected.


---

# Medicine Management

## US-008 - Add Medicine

**User Story**

As a pharmacist, I want to add a medicine to the system,
so that it can be managed in the store inventory.

**Acceptance Criteria**

### AC-008.1 - Valid Medicine

Given all required medicine details are provided,

When the pharmacist submits the medicine,

Then the system should create the medicine successfully.

### AC-008.2 - Required Fields

Given one or more required fields are missing,

When the pharmacist submits the medicine,

Then the system should reject the request with a validation error.

### AC-008.3 - Duplicate Medicine

Given a medicine with the same unique identifier already exists,

When the pharmacist attempts to create it again,

Then the system should reject the request.

### AC-008.4 - Unauthorized User

Given a user does not have permission to create medicines,

When the user attempts to create a medicine,

Then the system should reject the request.

---

## US-009 - Update Medicine

**User Story**

As a pharmacist, I want to update medicine information,
so that the medicine catalog remains accurate.

**Acceptance Criteria**

### AC-009.1 - Existing Medicine

Given the medicine exists,

When valid updated information is submitted,

Then the system should update the medicine successfully.

### AC-009.2 - Medicine Not Found

Given the medicine does not exist,

When an update is requested,

Then the system should return a not-found error.

### AC-009.3 - Invalid Data

Given invalid medicine information is provided,

When the update request is submitted,

Then the system should reject the request with a validation error.

### AC-009.4 - Unauthorized User

Given the user does not have permission to update medicines,

When an update is requested,

Then the system should reject the request.

---

## US-010 - Deactivate Medicine

**User Story**

As a pharmacist, I want to deactivate a medicine,
so that discontinued medicines are no longer available for new transactions.

**Acceptance Criteria**

### AC-010.1 - Deactivate Existing Medicine

Given the medicine exists and is active,

When the pharmacist deactivates it,

Then the medicine should become inactive.

### AC-010.2 - Inactive Medicine

Given a medicine is inactive,

When a user searches for active medicines,

Then the inactive medicine should not appear in the active results.

### AC-010.3 - Existing Transactions

Given a medicine has previous sales or purchase records,

When the medicine is deactivated,

Then historical transactions must remain available.

### AC-010.4 - Billing Restriction

Given a medicine is inactive,

When a cashier attempts to add it to a new bill,

Then the system should reject the operation.

---

## US-011 - Search Medicine

**User Story**

As a pharmacist, I want to search medicines by name,
so that I can quickly find a medicine.

**Acceptance Criteria**

### AC-011.1 - Exact Search

Given an active medicine exists,

When the user searches using its name,

Then the matching medicine should be returned.

### AC-011.2 - Partial Search

Given multiple medicines exist,

When the user searches using a partial medicine name,

Then matching medicines should be returned.

### AC-011.3 - No Result

Given no medicine matches the search criteria,

When the search is performed,

Then the system should return an empty result.

### AC-011.4 - Inactive Medicines

Given an inactive medicine exists,

When active medicines are searched,

Then the inactive medicine should not be returned.

---

## US-012 - Search by Composition

**User Story**

As a pharmacist, I want to search medicines by composition,
so that I can find medicines containing a particular composition.

**Acceptance Criteria**

### AC-012.1 - Composition Match

Given medicines contain a particular composition,

When the pharmacist searches using that composition,

Then matching medicines should be returned.

### AC-012.2 - No Composition Match

Given no medicine contains the requested composition,

When the search is performed,

Then the system should return an empty result.

---

## US-013 - Filter Medicines

**User Story**

As a pharmacist, I want to filter medicines by category or manufacturer,
so that I can find relevant medicines quickly.

**Acceptance Criteria**

### AC-013.1 - Category Filter

Given medicines belong to different categories,

When a category filter is applied,

Then only medicines from the selected category should be returned.

### AC-013.2 - Manufacturer Filter

Given medicines belong to different manufacturers,

When a manufacturer filter is applied,

Then only medicines from the selected manufacturer should be returned.

### AC-013.3 - Multiple Filters

Given multiple filter conditions are provided,

When the search is performed,

Then the system should return medicines satisfying all applicable filters.

---

## US-014 - Paginate Medicines

**User Story**

As a user, I want to view medicines in paginated results,
so that large medicine catalogs can be loaded efficiently.

**Acceptance Criteria**

### AC-014.1 - Pagination

Given the medicine catalog contains more records than the configured page size,

When the user requests a page,

Then only the requested number of records should be returned.

### AC-014.2 - Page Navigation

Given multiple pages exist,

When the user requests another page,

Then the corresponding medicines should be returned.

### AC-014.3 - Invalid Page

Given a requested page does not exist,

When the request is made,

Then the system should return an appropriate empty result or validation response.



---

# Batch Management

## US-015 - Add Medicine Batch

**User Story**

As a pharmacist, I want to record medicine batches,
so that inventory can be tracked accurately at batch level.

**Acceptance Criteria**

### AC-015.1 - Valid Batch

Given an existing medicine and valid batch information,

When the pharmacist creates a batch,

Then the system should create the batch successfully.

### AC-015.2 - Required Batch Information

Given required batch information is missing,

When the pharmacist submits the batch,

Then the system should reject the request with a validation error.

### AC-015.3 - Batch Number

Given a batch number already exists for the same medicine,

When another batch with the same batch number is created,

Then the system should reject the request.

### AC-015.4 - Invalid Dates

Given the expiry date is earlier than the manufacturing date,

When the batch is created,

Then the system should reject the request.

### AC-015.5 - Invalid Quantity

Given the initial quantity is negative,

When the batch is created,

Then the system should reject the request.

---

## US-016 - Track Batch Expiry

**User Story**

As a pharmacist, I want to track the expiry date of every batch,
so that medicines approaching expiry can be identified.

**Acceptance Criteria**

### AC-016.1 - Expiry Date

Given a batch has a valid expiry date,

When the batch is stored,

Then the expiry date should be associated with that batch.

### AC-016.2 - Expiring Soon

Given a batch will expire within the configured expiry-warning period,

When the system checks inventory,

Then the batch should be marked as approaching expiry.

### AC-016.3 - Expired Batch

Given a batch has passed its expiry date,

When inventory is checked,

Then the batch should be identified as expired.

### AC-016.4 - Expired Batch Billing Restriction

Given a batch has expired,

When a cashier attempts to add that batch to a new bill,

Then the system should reject the operation.

---

## US-017 - Track Batch Pricing

**User Story**

As a pharmacist, I want to record purchase price,
selling price and MRP for each batch,
so that billing and profit calculations remain accurate.

**Acceptance Criteria**

### AC-017.1 - Valid Pricing

Given valid purchase price, selling price and MRP,

When the batch is created,

Then the pricing information should be stored successfully.

### AC-017.2 - Invalid Price

Given any price is negative,

When the batch is created,

Then the system should reject the request.

### AC-017.3 - MRP Validation

Given the selling price is greater than the MRP,

When the batch is created,

Then the system should reject the request.

---

# Inventory Management

## US-018 - Add Stock

**User Story**

As a pharmacist, I want to add stock when a purchase is received,
so that the available inventory remains accurate.

**Acceptance Criteria**

### AC-018.1 - Add Stock

Given a valid medicine batch exists,

When stock is received,

Then the batch quantity should increase by the received quantity.

### AC-018.2 - Invalid Quantity

Given the received quantity is zero or negative,

When stock is added,

Then the system should reject the request.

### AC-018.3 - Stock Movement

Given stock is successfully added,

When the operation completes,

Then a stock movement record should be created.

---

## US-019 - Remove Stock

**User Story**

As a pharmacist, I want to remove stock when medicines are sold or adjusted,
so that inventory reflects actual stock.

**Acceptance Criteria**

### AC-019.1 - Valid Stock Removal

Given sufficient stock exists,

When stock is removed,

Then the available quantity should decrease accordingly.

### AC-019.2 - Insufficient Stock

Given requested quantity is greater than available stock,

When stock removal is attempted,

Then the system should reject the operation.

### AC-019.3 - Stock Movement

Given stock is successfully removed,

When the operation completes,

Then a stock movement record should be created.

---

## US-020 - View Current Stock

**User Story**

As a pharmacist, I want to view the current stock of medicines,
so that I know how many units are available.

**Acceptance Criteria**

### AC-020.1 - Current Quantity

Given a medicine has multiple batches,

When the pharmacist views its inventory,

Then the system should provide the available quantity.

### AC-020.2 - Batch-Level Stock

Given a medicine has multiple batches,

When batch-level inventory is requested,

Then the system should show stock for each batch separately.

### AC-020.3 - Out of Stock

Given no available stock exists,

When the medicine inventory is viewed,

Then the medicine should be identified as out of stock.

---

## US-021 - Low Stock Detection

**User Story**

As an owner, I want to see medicines with low stock,
so that I can reorder them before they run out.

**Acceptance Criteria**

### AC-021.1 - Low Stock

Given the current stock is less than or equal to the configured minimum stock level,

When inventory is checked,

Then the medicine should be identified as low stock.

### AC-021.2 - Normal Stock

Given the current stock is greater than the minimum stock level,

When inventory is checked,

Then the medicine should not be marked as low stock.

### AC-021.3 - Low Stock Dashboard

Given one or more medicines are low in stock,

When the owner opens the dashboard,

Then the low-stock medicines should be displayed.

---

## US-022 - Expiry Detection

**User Story**

As an owner, I want to see medicines approaching expiry,
so that I can take appropriate action before they expire.

**Acceptance Criteria**

### AC-022.1 - Expiry Warning

Given a batch is within the configured expiry-warning period,

When expiry status is checked,

Then the batch should be identified as expiring soon.

### AC-022.2 - Expired Batch

Given a batch has passed its expiry date,

When expiry status is checked,

Then the batch should be identified as expired.

### AC-022.3 - Expiry Dashboard

Given one or more batches are approaching expiry,

When the owner opens the dashboard,

Then those batches should be displayed.

---

## US-023 - Stock Movement History

**User Story**

As an owner, I want to view stock movement history,
so that I can understand how inventory changed over time.

**Acceptance Criteria**

### AC-023.1 - Record Movement

Given a stock addition, removal or adjustment occurs,

When the operation succeeds,

Then a stock movement record should be created.

### AC-023.2 - Movement Details

Each stock movement should contain:

- Medicine
- Batch
- Quantity
- Movement type
- Timestamp
- User responsible for the operation

### AC-023.3 - Movement History

Given stock movement records exist,

When the owner requests movement history,

Then the system should return the relevant records.

---

## US-024 - Stock Adjustment

**User Story**

As a pharmacist, I want to manually adjust stock when required,
so that the system can reflect damaged, lost or corrected inventory.

**Acceptance Criteria**

### AC-024.1 - Valid Adjustment

Given a valid adjustment quantity and reason,

When the pharmacist submits the adjustment,

Then the inventory quantity should be updated.

### AC-024.2 - Adjustment Reason

Given a stock adjustment is requested,

When the adjustment is submitted,

Then a reason must be provided.

### AC-024.3 - Adjustment Audit

Given a stock adjustment succeeds,

When the operation completes,

Then the adjustment should be recorded in stock movement history.

### AC-024.4 - Unauthorized Adjustment

Given the user does not have permission to adjust stock,

When an adjustment is requested,

Then the system should reject the operation.



---

# Supplier Management

## US-025 - Add Supplier

**User Story**

As an owner, I want to add suppliers,
so that supplier information is maintained digitally.

**Acceptance Criteria**

### AC-025.1 - Valid Supplier

Given valid supplier information is provided,

When the owner creates a supplier,

Then the system should create the supplier successfully.

### AC-025.2 - Required Fields

Given required supplier information is missing,

When the supplier is created,

Then the system should reject the request with a validation error.

### AC-025.3 - Duplicate Supplier

Given a supplier with the same unique identifier already exists,

When another supplier is created,

Then the system should reject the request.

### AC-025.4 - Unauthorized User

Given the user does not have permission to create suppliers,

When the user attempts to create a supplier,

Then the system should reject the request.

---

## US-026 - Update Supplier

**User Story**

As an owner, I want to update supplier information,
so that supplier records remain accurate.

**Acceptance Criteria**

### AC-026.1 - Update Existing Supplier

Given the supplier exists,

When valid updated information is submitted,

Then the system should update the supplier successfully.

### AC-026.2 - Supplier Not Found

Given the supplier does not exist,

When an update is requested,

Then the system should return a not-found error.

### AC-026.3 - Invalid Data

Given invalid supplier information is provided,

When the update request is submitted,

Then the system should reject the request.

---

## US-027 - Search Supplier

**User Story**

As a manager, I want to search suppliers,
so that I can quickly find supplier information.

**Acceptance Criteria**

### AC-027.1 - Search by Name

Given a supplier exists,

When the manager searches using the supplier name,

Then matching suppliers should be returned.

### AC-027.2 - No Result

Given no supplier matches the search criteria,

When the search is performed,

Then the system should return an empty result.

---

## US-028 - Deactivate Supplier

**User Story**

As an owner, I want to deactivate a supplier,
so that inactive suppliers cannot be selected for new purchases.

**Acceptance Criteria**

### AC-028.1 - Deactivate Supplier

Given an active supplier exists,

When the owner deactivates the supplier,

Then the supplier should become inactive.

### AC-028.2 - New Purchase Restriction

Given a supplier is inactive,

When a user creates a new purchase,

Then the inactive supplier should not be available for selection.

### AC-028.3 - Historical Purchases

Given a supplier has previous purchases,

When the supplier is deactivated,

Then historical purchase records must remain available.

---

# Purchase Management

## US-029 - Create Purchase

**User Story**

As a manager, I want to record a medicine purchase from a supplier,
so that incoming stock is reflected in inventory.

**Acceptance Criteria**

### AC-029.1 - Valid Purchase

Given an active supplier and valid purchase information,

When the manager creates a purchase,

Then the purchase should be created successfully.

### AC-029.2 - Supplier Required

Given no supplier is selected,

When a purchase is created,

Then the system should reject the request.

### AC-029.3 - Purchase Items Required

Given no purchase items are provided,

When a purchase is created,

Then the system should reject the request.

### AC-029.4 - Purchase Status

Given a purchase has been successfully created,

Then the system should maintain its appropriate purchase status.

---

## US-030 - Add Purchase Items

**User Story**

As a manager, I want to add multiple medicines and batches to a purchase,
so that an entire supplier purchase can be recorded.

**Acceptance Criteria**

### AC-030.1 - Multiple Items

Given a purchase is being created,

When multiple valid medicine items are added,

Then all items should be associated with the purchase.

### AC-030.2 - Batch Information

Given a purchased medicine belongs to a new batch,

When the purchase is received,

Then the batch information should be recorded.

### AC-030.3 - Quantity Validation

Given a purchase item has zero or negative quantity,

When the item is added,

Then the system should reject the item.

### AC-030.4 - Price Validation

Given a purchase item has a negative purchase price,

When the item is added,

Then the system should reject the item.

---

## US-031 - Track Purchase Amount

**User Story**

As a manager, I want to see the total purchase amount,
so that I can track purchasing expenses.

**Acceptance Criteria**

### AC-031.1 - Item Total

Given purchase items have valid quantities and prices,

When the purchase total is calculated,

Then each item's total should be calculated correctly.

### AC-031.2 - Purchase Total

Given multiple purchase items exist,

When the purchase total is calculated,

Then the total should equal the sum of all item totals.

### AC-031.3 - No Negative Amount

Given valid purchase data,

Then the calculated purchase amount must not be negative.

---

## US-032 - Track Supplier Payment

**User Story**

As an owner, I want to record payments made to suppliers,
so that supplier accounts remain accurate.

**Acceptance Criteria**

### AC-032.1 - Valid Payment

Given an outstanding supplier amount exists,

When a valid payment is recorded,

Then the supplier's outstanding amount should decrease accordingly.

### AC-032.2 - Payment Greater Than Outstanding

Given the payment amount is greater than the outstanding amount,

When the payment is submitted,

Then the system should reject the payment.

### AC-032.3 - Payment History

Given a supplier payment is successfully recorded,

Then the payment should be stored with its date and amount.

---

## US-033 - Track Outstanding Amount

**User Story**

As an owner, I want to see outstanding supplier payments,
so that I can manage pending payments.

**Acceptance Criteria**

### AC-033.1 - Outstanding Calculation

Given a purchase has a total amount and payments have been made,

When outstanding amount is calculated,

Then:

Outstanding = Purchase Total - Total Paid

### AC-033.2 - Fully Paid Purchase

Given the total purchase amount has been fully paid,

Then the outstanding amount should be zero.

### AC-033.3 - Partially Paid Purchase

Given only part of the purchase amount has been paid,

Then the remaining amount should be shown as outstanding.

---

## US-034 - View Purchase History

**User Story**

As an owner, I want to view purchase history,
so that I can analyze purchasing patterns.

**Acceptance Criteria**

### AC-034.1 - Purchase History

Given previous purchases exist,

When the owner requests purchase history,

Then the system should return the recorded purchases.

### AC-034.2 - Purchase Details

Each purchase record should provide:

- Purchase ID
- Supplier
- Purchase date
- Items
- Quantity
- Total amount
- Paid amount
- Outstanding amount
- Purchase status

### AC-034.3 - Filtering

Given multiple purchases exist,

When the owner applies supported filters,

Then the system should return matching purchase records.


---

# Customer Management

## US-035 - Create Customer

**User Story**

As a cashier, I want to create a customer record,
so that customer information can be maintained.

**Acceptance Criteria**

### AC-035.1 - Valid Customer

Given valid customer information is provided,

When the cashier creates a customer,

Then the system should create the customer successfully.

### AC-035.2 - Required Information

Given required customer information is missing,

When the customer is created,

Then the system should reject the request with a validation error.

### AC-035.3 - Duplicate Customer

Given a customer with the same unique contact information already exists,

When another customer is created,

Then the system should prevent unintended duplicate records.

### AC-035.4 - Unauthorized User

Given the user does not have permission to create customers,

When the user attempts to create a customer,

Then the system should reject the request.

---

## US-036 - Update Customer

**User Story**

As a cashier, I want to update customer information,
so that customer records remain accurate.

**Acceptance Criteria**

### AC-036.1 - Update Existing Customer

Given the customer exists,

When valid updated information is submitted,

Then the system should update the customer successfully.

### AC-036.2 - Customer Not Found

Given the customer does not exist,

When an update is requested,

Then the system should return a not-found error.

### AC-036.3 - Invalid Data

Given invalid customer information is provided,

When the update request is submitted,

Then the system should reject the request with a validation error.

---

## US-037 - Search Customer

**User Story**

As a cashier, I want to search customers,
so that I can quickly find existing customers.

**Acceptance Criteria**

### AC-037.1 - Search by Name

Given a customer exists,

When the cashier searches using the customer's name,

Then matching customers should be returned.

### AC-037.2 - Search by Contact

Given a customer exists,

When the cashier searches using the customer's contact information,

Then the matching customer should be returned.

### AC-037.3 - No Result

Given no customer matches the search criteria,

When the search is performed,

Then the system should return an empty result.

---

## US-038 - View Customer Purchase History

**User Story**

As an owner, I want to view a customer's purchase history,
so that I can understand previous purchases.

**Acceptance Criteria**

### AC-038.1 - Purchase History

Given a customer has previous purchases,

When the owner requests the customer's purchase history,

Then the system should return the customer's previous transactions.

### AC-038.2 - No Purchase History

Given a customer has no previous purchases,

When the purchase history is requested,

Then the system should return an empty result.

### AC-038.3 - Purchase Details

Each historical purchase should provide relevant information such as:

- Invoice number
- Purchase date
- Purchased medicines
- Quantities
- Total amount
- Payment method


---

# Billing & Sales

## US-039 - Search Medicine During Billing

**User Story**

As a cashier, I want to search for medicines while creating a bill,
so that I can quickly add medicines to the transaction.

**Acceptance Criteria**

### AC-039.1 - Search Active Medicine

Given an active medicine exists,

When the cashier searches for the medicine,

Then matching active medicines should be returned.

### AC-039.2 - Search by Name

Given a medicine exists,

When the cashier searches using its name or partial name,

Then matching medicines should be returned.

### AC-039.3 - Inactive Medicine

Given a medicine is inactive,

When the cashier searches for medicines available for billing,

Then the inactive medicine should not be available for selection.

### AC-039.4 - No Result

Given no medicine matches the search criteria,

When the search is performed,

Then the system should return an empty result.

---

## US-040 - Add Medicines to Cart

**User Story**

As a cashier, I want to add multiple medicines to a cart,
so that I can create a complete customer bill.

**Acceptance Criteria**

### AC-040.1 - Add Medicine

Given an active medicine has available stock,

When the cashier adds the medicine to the cart,

Then the medicine should be added successfully.

### AC-040.2 - Quantity Validation

Given the requested quantity is zero or negative,

When the cashier adds the medicine,

Then the system should reject the operation.

### AC-040.3 - Insufficient Stock

Given the requested quantity is greater than available stock,

When the cashier adds the medicine to the cart,

Then the system should reject the operation.

### AC-040.4 - Multiple Medicines

Given multiple medicines have available stock,

When the cashier adds them to the cart,

Then all valid medicines should be maintained as separate bill items.

### AC-040.5 - Expired Batch

Given the selected batch has expired,

When the cashier attempts to add it to the cart,

Then the system should reject the operation.

---

## US-041 - Calculate Bill Amount

**User Story**

As a cashier, I want the system to automatically calculate subtotal,
discount, GST and final amount,
so that billing is accurate.

**Acceptance Criteria**

### AC-041.1 - Item Total

Given a medicine has a valid selling price and quantity,

When the bill is calculated,

Then the item total should be calculated correctly.

### AC-041.2 - Subtotal

Given multiple bill items exist,

When the bill is calculated,

Then the subtotal should equal the sum of all item totals.

### AC-041.3 - Discount

Given a valid discount is applicable,

When the bill is calculated,

Then the discount should be applied according to the configured business rules.

### AC-041.4 - GST

Given applicable GST information exists,

When the bill is calculated,

Then the system should calculate GST correctly.

### AC-041.5 - Final Amount

Given subtotal, discount and applicable taxes exist,

When the bill is calculated,

Then the final payable amount should be calculated correctly.

### AC-041.6 - Invalid Amount

The system must not allow a negative final payable amount.

---

## US-042 - Record Payment

**User Story**

As a cashier, I want to record the customer's payment method,
so that each transaction is properly tracked.

**Acceptance Criteria**

### AC-042.1 - Cash Payment

Given a valid bill amount,

When the customer pays using cash,

Then the payment should be recorded as CASH.

### AC-042.2 - UPI Payment

Given a valid bill amount,

When the customer pays using UPI,

Then the payment should be recorded as UPI.

### AC-042.3 - Card Payment

Given a valid bill amount,

When the customer pays using card,

Then the payment should be recorded as CARD.

### AC-042.4 - Payment Amount

Given the payment amount is less than the payable amount,

When the transaction requires full payment,

Then the system should not mark the bill as fully paid.

### AC-042.5 - Payment Status

After a successful payment,

Then the bill should have the appropriate payment status.

---

## US-043 - Generate Invoice

**User Story**

As a cashier, I want to generate an invoice after a successful sale,
so that I can provide a bill to the customer.

**Acceptance Criteria**

### AC-043.1 - Successful Invoice

Given a bill has been successfully completed,

When the invoice is requested,

Then the system should generate an invoice.

### AC-043.2 - Invoice Number

Every completed invoice should have a unique invoice number.

### AC-043.3 - Invoice Details

The invoice should contain:

- Invoice number
- Date and time
- Store information
- Customer information when available
- Medicines
- Quantities
- Prices
- Discount
- GST
- Total amount
- Payment method

### AC-043.4 - PDF Invoice

When requested,

Then the system should generate the invoice in PDF format.

---

## US-044 - Update Inventory After Sale

**User Story**

As a system, I want to reduce inventory after a successful sale,
so that stock remains accurate.

**Acceptance Criteria**

### AC-044.1 - Successful Sale

Given a bill has been successfully paid,

When the sale is completed,

Then the corresponding batch inventory should decrease by the sold quantity.

### AC-044.2 - Stock Movement

Given inventory is reduced after a sale,

Then a SALE stock movement should be recorded.

### AC-044.3 - Failed Payment

Given payment fails,

When the transaction is not completed,

Then inventory must not be reduced.

### AC-044.4 - Transaction Consistency

Given a sale is completed,

Then bill creation, payment status and inventory update should remain consistent.

---

## US-045 - View Sales History

**User Story**

As an owner, I want to view sales history,
so that I can analyze previous transactions.

**Acceptance Criteria**

### AC-045.1 - Sales History

Given completed sales exist,

When the owner requests sales history,

Then the system should return completed transactions.

### AC-045.2 - Sale Details

Each sale should provide:

- Invoice number
- Date
- Customer
- Medicines
- Quantities
- Total amount
- Payment method
- Cashier

### AC-045.3 - Date Filtering

Given multiple sales exist,

When a date range is provided,

Then the system should return sales within the requested range.

### AC-045.4 - No Sales

Given no sales exist for the requested period,

Then the system should return an empty result.


---

# Dashboard & Reports

## US-046 - View Today's Sales

**User Story**

As an owner, I want to see today's sales,
so that I can monitor daily business performance.

**Acceptance Criteria**

### AC-046.1 - Today's Sales

Given completed sales exist for today,

When the owner opens the dashboard,

Then the system should display today's total sales.

### AC-046.2 - No Sales

Given no completed sales exist today,

When the owner opens the dashboard,

Then today's sales should be displayed as zero.

### AC-046.3 - Completed Transactions Only

Only successfully completed sales should be included in today's sales.

---

## US-047 - View Monthly Sales

**User Story**

As an owner, I want to see monthly sales,
so that I can track business performance over time.

**Acceptance Criteria**

### AC-047.1 - Monthly Sales

Given completed sales exist during the current month,

When the owner views the dashboard,

Then the system should display the total sales for the month.

### AC-047.2 - Month Filtering

Given sales exist across different months,

When a specific month is selected,

Then the system should display sales only for that month.

---

## US-048 - View Top-Selling Medicines

**User Story**

As an owner, I want to see the top-selling medicines,
so that I can understand customer demand.

**Acceptance Criteria**

### AC-048.1 - Top-Selling Medicines

Given completed sales exist,

When the owner requests top-selling medicines,

Then the system should return medicines ranked by sales quantity.

### AC-048.2 - Date Range

Given sales exist for different periods,

When a date range is selected,

Then the ranking should be calculated using sales within that period.

### AC-048.3 - No Sales

Given no sales exist for the selected period,

Then the system should return an empty result.

---

## US-049 - View Inventory Summary

**User Story**

As an owner, I want to see low-stock and expiring medicines
on the dashboard,
so that I can quickly identify important inventory issues.

**Acceptance Criteria**

### AC-049.1 - Low Stock Summary

Given low-stock medicines exist,

When the owner opens the dashboard,

Then the system should display the low-stock medicines.

### AC-049.2 - Expiry Summary

Given batches are approaching expiry,

When the owner opens the dashboard,

Then the system should display the relevant batches.

### AC-049.3 - Inventory Counts

The dashboard should display useful inventory counts such as:

- Total active medicines
- Low-stock medicines
- Expiring batches
- Out-of-stock medicines

---

# Notifications

## US-056 - Low Stock Notification

**User Story**

As an owner, I want to receive notifications when medicines
fall below their minimum stock level,
so that I can reorder them on time.

**Acceptance Criteria**

### AC-056.1 - Low Stock Detection

Given a medicine reaches or falls below its minimum stock level,

When the inventory status is evaluated,

Then the system should identify the medicine as low stock.

### AC-056.2 - Notification

Given a medicine is identified as low stock,

Then an appropriate notification should be generated.

### AC-056.3 - Avoid Duplicate Notifications

The system should avoid repeatedly generating identical
notifications for the same unresolved low-stock condition.

---

## US-057 - Expiry Notification

**User Story**

As an owner, I want to receive notifications when medicines
are approaching expiry,
so that I can take appropriate action.

**Acceptance Criteria**

### AC-057.1 - Expiry Detection

Given a batch falls within the configured expiry-warning period,

When expiry status is evaluated,

Then the batch should be identified as approaching expiry.

### AC-057.2 - Notification

Given a batch is identified as approaching expiry,

Then an appropriate notification should be generated.

### AC-057.3 - Expired Batch

Given a batch has already expired,

Then the system should identify it separately from batches
that are merely approaching expiry.

---

## US-058 - Purchase Notification

**User Story**

As an owner, I want to receive notifications when important
purchase operations are completed,
so that I can keep track of inventory activity.

**Acceptance Criteria**

### AC-058.1 - Purchase Received

Given a purchase has been successfully received,

Then the system should generate an appropriate notification.

### AC-058.2 - Purchase Information

The notification should contain relevant information such as:

- Supplier
- Purchase reference
- Purchase amount
- Number of items
- Date