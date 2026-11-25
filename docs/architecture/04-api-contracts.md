# 04 — REST API Contract Plan

Status: **[PROPOSED]**. No endpoints exist yet. This is the contract plan. The authoritative contract will be the generated OpenAPI document (`/v3/api-docs`), committed as `docs/api/openapi.json` at the end of each phase and used to generate frontend types.

## 1. Conventions

| Topic | Rule |
|---|---|
| Base path | `/api/v1`. Breaking changes → `/api/v2` (none planned). |
| Format | JSON, `camelCase`. Money and rates as **strings** (`"125.50"`). Dates `YYYY-MM-DD`. Timestamps ISO-8601 UTC (`2026-11-26T10:15:30Z`). |
| Auth | `Authorization: Bearer <jwt>` on all except `/auth/login`, `/auth/refresh`, `/auth/oauth/exchange`, `/setup` (while uninitialised), `/actuator/health`. |
| Status codes | 200 OK · 201 Created (+ `Location`) · 204 No Content · 400 malformed/validation · 401 unauthenticated · 403 forbidden · 404 not found · 409 conflict (duplicate, version mismatch, illegal state transition) · 422 business-rule violation · 429 rate limited · 500 unexpected (no stack traces). |
| Errors | `application/problem+json` (RFC 9457): `{type, title, status, detail, instance, code, traceId, errors:[{field, message, rejectedValue?}]}`. `code` is a stable enum (e.g. `VALIDATION_FAILED`, `MEDICINE_DUPLICATE`, `BATCH_EXPIRED`, `INSUFFICIENT_STOCK`, `PRICE_EXCEEDS_MRP`, `PAYMENT_EXCEEDS_OUTSTANDING`, `ILLEGAL_STATUS_TRANSITION`, `OPTIMISTIC_LOCK_CONFLICT`). |
| Pagination | `?page=0&size=20&sort=brandName,asc`. Max size 100. Sort fields whitelisted per endpoint. Response `{content:[], page:{number,size,totalElements,totalPages}}`. An out-of-range page returns an empty `content` (AC-014.3). |
| Filtering | Explicit query params (`?q=&categoryId=&manufacturerId=&active=true`). No generic filter DSL. |
| Concurrency | Mutable resources return `version`. `PUT` requires it, and a mismatch gives 409. |
| Idempotency | `Idempotency-Key: <uuid>` **required** on `POST /bills/{id}/complete`, `POST /purchases/{id}/receipts`, `POST /purchases/{id}/payments`, `POST /bills/{id}/payments`. A replay with the same key returns the original response. The same key with a different body gives 422 `IDEMPOTENCY_KEY_REUSED`. |
| Status changes | `PATCH /{resource}/{id}/status {active:false, reason}` for activation. Explicit action endpoints (`/order`, `/cancel`, `/complete`) for lifecycle transitions. |
| No DELETE | Business records are never hard-deleted through the API. The only `DELETE` endpoints are bill-draft lines, notifications (mark dismissed) and knowledge documents (archive + chunk removal). |

## 2. Endpoints

Permission codes refer to 05-security-design.md §2.1.

### Setup & Auth (`identity`)
| Method | Path | Permission | Notes |
|---|---|---|---|
| GET | `/setup/status` | public | `{initialized: bool}` |
| POST | `/setup` | public, once | store profile + owner account, 409 once initialised |
| POST | `/auth/login` | public | returns access token + sets refresh cookie |
| POST | `/auth/refresh` | cookie | rotation |
| POST | `/auth/logout` | cookie | revoke current |
| POST | `/auth/logout-all` | authenticated | revoke all of the user's sessions |
| GET | `/auth/me` | authenticated | user, role, permissions[] |
| POST | `/auth/change-password` | authenticated | |
| POST | `/auth/oauth/exchange` | one-time code | Google login completion (if enabled) |
| POST/DELETE | `/auth/me/identities/google` | authenticated | link/unlink Google |

### Users (`user`)
| GET `/users` | USER_READ | `?q=&role=&status=` |
|---|---|---|
| POST `/users` | USER_MANAGE | onboarding with temporary password |
| GET `/users/{id}` | USER_READ | |
| PUT `/users/{id}` | USER_MANAGE | name, phone, role |
| PATCH `/users/{id}/status` | USER_MANAGE | activate/deactivate (not self, not last OWNER) |
| POST `/users/{id}/reset-password` | USER_MANAGE | |
| GET `/roles` | USER_READ | roles with permission lists (read-only) |

### Store settings (`store`)
| GET/PUT `/store/profile` | SETTINGS_READ / SETTINGS_WRITE |
|---|---|
| GET/PUT `/store/settings` | SETTINGS_READ / SETTINGS_WRITE (typed object, validated) |
| GET/POST/PUT `/tax-categories`, PATCH `/tax-categories/{id}/status` | SETTINGS_READ / SETTINGS_WRITE |

### Catalog (`medicine`)
| Method | Path | Permission | Notes |
|---|---|---|---|
| GET | `/medicines` | MEDICINE_READ | `?q=&ingredient=&categoryId=&manufacturerId=&active=&schedule=` paged (AC-011–014) |
| GET | `/medicines/search` | MEDICINE_READ | POS typeahead: `?q=&forBilling=true&limit=10` → `[{id, name, strength, packSize, availableUnits, nearestExpiry, sellingPricePerPack, mrpPerPack}]` |
| POST | `/medicines` | MEDICINE_WRITE | 409 `MEDICINE_DUPLICATE` |
| GET | `/medicines/{id}` | MEDICINE_READ | includes ingredients, stock summary |
| PUT | `/medicines/{id}` | MEDICINE_WRITE | `version` required |
| PATCH | `/medicines/{id}/status` | MEDICINE_STATUS | |
| GET/POST/PUT | `/manufacturers`, `/medicine-categories`, `/active-ingredients` | MEDICINE_READ / MEDICINE_WRITE | + PATCH status |

### Inventory (`inventory`)
| Method | Path | Permission | Notes |
|---|---|---|---|
| GET | `/inventory` | INVENTORY_READ | per-medicine stock summary: `?q=&stockStatus=LOW|OUT|OK&categoryId=` |
| GET | `/inventory/medicines/{medicineId}/batches` | INVENTORY_READ | batch-level stock (AC-020.2) |
| GET | `/inventory/low-stock` | INVENTORY_READ | |
| GET | `/inventory/out-of-stock` | INVENTORY_READ | |
| GET | `/inventory/expiring` | INVENTORY_READ | `?withinDays=` (default = setting) |
| GET | `/inventory/expired` | INVENTORY_READ | expired with qty > 0 |
| POST | `/inventory/batches` | BATCH_WRITE | manual batch (opening stock flow) |
| GET | `/inventory/batches/{id}` | INVENTORY_READ | |
| PUT | `/inventory/batches/{id}` | BATCH_WRITE | price/date corrections (audited) |
| PATCH | `/inventory/batches/{id}/status` | BATCH_BLOCK | block/unblock with reason |
| GET | `/inventory/batches/{id}/movements` | INVENTORY_READ | paged |
| GET | `/inventory/movements` | INVENTORY_READ | `?medicineId=&batchId=&type=&from=&to=` |
| POST | `/inventory/adjustments` | INVENTORY_ADJUST (+ INVENTORY_WRITE_OFF for EXPIRED) | `{batchId, type, quantityDelta, reason}` |
| GET | `/inventory/alerts` | INVENTORY_READ | open alerts |

### Suppliers & Purchases
| Method | Path | Permission |
|---|---|---|
| GET/POST | `/suppliers` | SUPPLIER_READ / SUPPLIER_WRITE (`?q=&active=`) |
| GET/PUT | `/suppliers/{id}` | SUPPLIER_READ / SUPPLIER_WRITE |
| PATCH | `/suppliers/{id}/status` | SUPPLIER_WRITE |
| GET | `/suppliers/{id}/purchases` | PURCHASE_READ |
| GET | `/suppliers/{id}/outstanding` | SUPPLIER_PAYMENT_READ |
| GET | `/purchases` | PURCHASE_READ `?supplierId=&status=&from=&to=` |
| POST | `/purchases` | PURCHASE_WRITE (DRAFT, items required, AC-029.3) |
| GET/PUT | `/purchases/{id}` | PURCHASE_READ / PURCHASE_WRITE (DRAFT only) |
| POST | `/purchases/{id}/order` | PURCHASE_WRITE (DRAFT → ORDERED) |
| POST | `/purchases/{id}/receipts` | PURCHASE_RECEIVE, **Idempotency-Key**. The spec's `/receive` is kept as an alias. |
| GET | `/purchases/{id}/receipts` | PURCHASE_READ |
| POST | `/purchases/{id}/cancel` | PURCHASE_CANCEL (DRAFT/ORDERED → CANCELLED; PARTIALLY_RECEIVED → short-close) |
| POST | `/purchases/{id}/payments` | SUPPLIER_PAYMENT_WRITE, **Idempotency-Key**, 422 `PAYMENT_EXCEEDS_OUTSTANDING` |
| GET | `/purchases/{id}/payments` | SUPPLIER_PAYMENT_READ |
| POST | `/supplier-payments/{id}/void` | SUPPLIER_PAYMENT_WRITE |
| GET | `/purchases/outstanding` | SUPPLIER_PAYMENT_READ |

### Customers
| GET/POST `/customers` | CUSTOMER_READ / CUSTOMER_WRITE (`?q=` name or phone) |
|---|---|
| GET/PUT `/customers/{id}` | CUSTOMER_READ / CUSTOMER_WRITE |
| GET `/customers/{id}/bills` | CUSTOMER_HISTORY_READ |

### Billing & Payments
| Method | Path | Permission | Notes |
|---|---|---|---|
| POST | `/bills` | BILL_CREATE | create DRAFT `{customerId?}` |
| GET | `/bills` | BILL_READ_OWN / BILL_READ_ALL | `?status=&from=&to=&customerId=&cashierId=&q=invoiceNo` (scope applied) |
| GET | `/bills/{id}` | BILL_READ_* | draft shows calculated totals + FEFO preview |
| PUT | `/bills/{id}/lines` | BILL_CREATE | replace the cart lines → recalculated draft (AC-040/041) |
| PATCH | `/bills/{id}` | BILL_CREATE | customer, bill-level notes, prescriber ref |
| POST | `/bills/{id}/complete` | BILL_CREATE + PAYMENT_RECORD, **Idempotency-Key** | body includes `payments:[{method, amount, referenceNo?}]`. Atomic completion (03-database-design §5) |
| POST | `/bills/{id}/cancel` | BILL_CREATE | DRAFT only |
| POST | `/bills/{id}/payments` | PAYMENT_RECORD, **Idempotency-Key** | settle remaining balance on a credit bill (if credit enabled) |
| GET | `/bills/{id}/invoice` | INVOICE_READ | JSON invoice view model |
| GET | `/bills/{id}/invoice.pdf` | INVOICE_READ | `application/pdf` |
| POST | `/bills/{id}/returns` | SALES_RETURN | items + refund |
| GET | `/sales-returns` | SALES_RETURN | |

### Dashboard & Reports
| GET `/dashboard/summary?date=` | DASHBOARD_OPERATIONAL (financial fields only with DASHBOARD_FINANCIAL) |
|---|---|
| GET `/reports/sales?from=&to=&groupBy=DAY|WEEK|MONTH` | REPORT_SALES |
| GET `/reports/top-medicines?from=&to=&limit=&by=QUANTITY|REVENUE` | REPORT_SALES |
| GET `/reports/purchases?from=&to=` | REPORT_SALES |
| GET `/reports/gst-summary?from=&to=` | REPORT_FINANCIAL |
| GET `/reports/margins?from=&to=` | REPORT_FINANCIAL |

All report endpoints use SQL aggregation (`GROUP BY` in the DB, spec §15). Date ranges are interpreted in the store timezone and capped at 366 days per request.

### Notifications
| GET `/notifications?unreadOnly=` | NOTIFICATION_READ (own only) |
|---|---|
| GET `/notifications/unread-count` | NOTIFICATION_READ |
| POST `/notifications/{id}/read`, POST `/notifications/read-all` | NOTIFICATION_READ |

### Audit
| GET `/audit-logs?actorId=&action=&entityType=&from=&to=` | AUDIT_READ |

### AI
| Method | Path | Permission | Notes |
|---|---|---|---|
| POST | `/ai/chat` | AI_CHAT | `{conversationId?, message}` → `{conversationId, messageId, answer, toolCalls:[{tool, status}], sources:[{documentId, title, chunkRef}], disclaimer?}` |
| POST | `/ai/chat/stream` | AI_CHAT | SSE variant (Phase 10 stretch) |
| GET | `/ai/conversations` | AI_CHAT | own only, paged |
| GET | `/ai/conversations/{id}` | AI_CHAT | own only (404 for other users', never 403, to avoid confirming existence) |
| PATCH | `/ai/conversations/{id}` | AI_CHAT | rename/archive |
| GET | `/ai/reorder-suggestions` | AI_TOOL_PURCHASE | structured deterministic suggestions (also used by the agent) |
| GET/POST | `/ai/knowledge/documents` | AI_KNOWLEDGE_QUERY / AI_KNOWLEDGE_MANAGE | upload (multipart, PDF/TXT/MD, max 10 MB) |
| POST | `/ai/knowledge/documents/{id}/approve` | AI_KNOWLEDGE_MANAGE | only approved docs are indexed |
| POST | `/ai/knowledge/documents/{id}/reindex` | AI_KNOWLEDGE_MANAGE | |
| DELETE | `/ai/knowledge/documents/{id}` | AI_KNOWLEDGE_MANAGE | archive + remove chunks |

### Ops
`/actuator/health` (public, no details), `/actuator/health/readiness|liveness`, `/actuator/info`, `/actuator/prometheus` (ops credential or internal network only), `/v3/api-docs` & `/swagger-ui.html` (dev profile only, or behind auth in prod).

## 3. Example: bill completion

```http
POST /api/v1/bills/812/complete
Authorization: Bearer eyJ...
Idempotency-Key: 6f7c1a8e-2b7f-4f43-9a51-2a0c9d2f7f10
Content-Type: application/json

{ "version": 7, "payments": [ { "method": "CASH", "amount": "300.00" }, { "method": "UPI", "amount": "112.00", "referenceNo": "UPI-38291" } ] }
```

```json
201 Created
{
  "id": 812, "invoiceNumber": "MA/26-27/000451", "status": "COMPLETED", "paymentStatus": "PAID",
  "grossTotal": "420.00", "discountTotal": "8.40", "taxableTotal": "367.50", "cgstTotal": "22.05", "sgstTotal": "22.05",
  "roundOff": "0.00", "grandTotal": "412.00", "paidTotal": "412.00",
  "items": [ { "medicineName": "Paracip 500", "batchNumber": "PX2411", "expiryDate": "2027-08-31", "quantityUnits": 20, "lineTotal": "40.00", "gstRate": "12.00" } ],
  "completedAt": "2026-11-26T10:15:30Z"
}
```

```json
422 Unprocessable Entity  (application/problem+json)
{ "type": "https://medassist.local/problems/insufficient-stock", "title": "Insufficient stock", "status": 422,
  "code": "INSUFFICIENT_STOCK", "detail": "Requested 30 units of Paracip 500; 18 available in sellable batches.",
  "errors": [ { "field": "lines[0].quantityUnits", "message": "Only 18 units available" } ], "traceId": "4bf92f35..." }
```
