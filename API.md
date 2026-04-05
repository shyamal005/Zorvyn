# Finance Dashboard API

**Base URL (local):** `http://localhost:8080`  
**Auth:** Bearer JWT — header `Authorization: Bearer <accessToken>` on all protected routes.  
**Interactive docs:** [Swagger UI](http://localhost:8080/swagger-ui.html) · OpenAPI JSON: `/v3/api-docs`

**Roles:** `VIEWER` | `ANALYST` | `ADMIN` (enum values as shown)

---

## Auth

### `POST /api/auth/login`

Public. Returns a JWT.

**Request body (JSON)**

| Field      | Type   | Rules        |
|-----------|--------|--------------|
| `username`| string | required     |
| `password`| string | required     |

**Response `200`** — `LoginResponse`

| Field           | Type   | Description        |
|----------------|--------|--------------------|
| `accessToken`  | string | JWT                |
| `tokenType`    | string | e.g. `"Bearer"`    |
| `expiresInMs`  | number | TTL in milliseconds|
| `role`         | string | `VIEWER` / `ANALYST` / `ADMIN` |
| `username`     | string |                    |

**Errors:** `401` invalid credentials · `403` inactive account

---

## Users (ADMIN only)

### `POST /api/users`

**Body — `CreateUserRequest`**

| Field       | Type   | Rules                          |
|------------|--------|--------------------------------|
| `username` | string | 3–64 chars, required           |
| `password` | string | 6–128 chars, required          |
| `email`    | string | valid email, required          |
| `role`     | string | `VIEWER` \| `ANALYST` \| `ADMIN` |

**Response `200`** — `UserResponse`: `id`, `username`, `email`, `role`, `active`

**Errors:** `400` validation · `409` username exists · `403` not admin

### `GET /api/users`

**Response `200`** — array of `UserResponse`

### `PATCH /api/users/{id}/status`

**Body — `UserStatusPatchRequest`**

| Field    | Type    | Description   |
|---------|---------|---------------|
| `active`| boolean | required      |

**Response `200`** — `UserResponse`

**Errors:** `404` user not found

---

## Financial records

### `POST /api/records` — **ADMIN**

**Body — `FinancialRecordRequest`**

| Field        | Type    | Rules                          |
|-------------|---------|--------------------------------|
| `amount`    | number  | ≥ 0.01, required               |
| `type`      | string  | `INCOME` \| `EXPENSE`, required |
| `category`  | string  | max 80, required               |
| `occurredOn`| string  | ISO date `YYYY-MM-DD`, required |
| `notes`     | string  | optional, max 2000             |

**Response `200`** — `FinancialRecordResponse` (see below)

### `GET /api/records` — **ADMIN**, **ANALYST**

Paged list with optional filters.

**Query parameters**

| Name       | Type   | Description                          |
|-----------|--------|--------------------------------------|
| `from`    | date   | optional, inclusive start `occurredOn` |
| `to`      | date   | optional, inclusive end              |
| `category`| string | optional, exact match                |
| `type`    | string | optional, `INCOME` \| `EXPENSE`      |
| `page`    | int    | default `0`                          |
| `size`    | int    | default `20`, max `100`              |

If both `from` and `to` are sent and `from` > `to` → **400**.

**Response `200`** — Spring `Page` JSON:

- `content`: array of `FinancialRecordResponse`
- `totalElements`, `totalPages`, `size`, `number`, `first`, `last`, etc.

### `GET /api/records/{id}` — **ADMIN**, **ANALYST`

**Response `200`** — `FinancialRecordResponse`

**Errors:** `404`

### `PUT /api/records/{id}` — **ADMIN**

Same body as `POST`. Full replace of mutable fields.

**Response `200`** — `FinancialRecordResponse`

### `DELETE /api/records/{id}` — **ADMIN`

**Response `200`** (empty body)

**Errors:** `404`

### `FinancialRecordResponse`

| Field               | Type     |
|--------------------|----------|
| `id`               | number   |
| `amount`           | number   |
| `type`             | string   |
| `category`         | string   |
| `occurredOn`       | string (date) |
| `notes`            | string \| null |
| `createdByUsername`| string   |
| `createdAt`        | string (ISO-8601 instant) |

---

## Dashboard

### `GET /api/dashboard/summary` — **VIEWER**, **ANALYST**, **ADMIN**

**Query parameters**

| Name   | Type | Description                                      |
|--------|------|--------------------------------------------------|
| `from` | date | optional; default = `to` minus 12 months         |
| `to`   | date | optional; default = today                        |

Effective range must satisfy `from` ≤ `to` → else **400**.

**Response `200`** — `DashboardSummaryResponse`

| Field                 | Type | Description |
|----------------------|------|-------------|
| `rangeFrom`          | date |             |
| `rangeTo`            | date |             |
| `totalIncome`        | number |         |
| `totalExpense`       | number |         |
| `netBalance`         | number | income − expense |
| `categoryBreakdown`  | array | see below  |
| `recentActivity`     | array | up to 10 rows in range |
| `monthlyTrend`       | array | `TrendPointDto` by calendar month (`YYYY-MM`) |
| `weeklyTrend`        | array | `TrendPointDto` by ISO week label (`YYYY-Www`) |

**`CategoryAggregateDto`:** `category`, `incomeTotal`, `expenseTotal`, `net`

**`RecentActivityDto`:** `recordId`, `amount`, `type`, `category`, `occurredOn`, `createdByUsername`

**`TrendPointDto`:** `periodLabel`, `income`, `expense`, `net`

---

## Operations (no auth)

| Method | Path              | Description        |
|--------|-------------------|--------------------|
| GET    | `/actuator/health`| Liveness           |
| GET    | `/actuator/info`  | Build/app metadata |

---

## Errors

Most failures return JSON **`ErrorResponse`**:

| Field          | Type   | Description                    |
|---------------|--------|--------------------------------|
| `message`     | string | Human-readable                 |
| `code`        | string | e.g. `invalid_input`, `http`, `forbidden` |
| `fieldErrors` | object | optional; field → list of messages |
| `timestamp`   | string | ISO-8601 instant               |

Typical status codes: **400** validation / bad date range · **401** bad login · **403** wrong role or inactive user · **404** missing resource · **409** duplicate username · **500** unexpected (logged server-side)

---

## CORS (development)

`GET/POST/PUT/PATCH/DELETE/OPTIONS` on `/api/**` from `http://localhost:*` and `http://127.0.0.1:*` are allowed for browser clients.
