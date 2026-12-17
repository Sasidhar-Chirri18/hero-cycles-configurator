# Hero Cycles – REST API Documentation

Base URL: `http://localhost:8080/api`  
Authentication: Bearer JWT (`Authorization: Bearer <token>`) for all endpoints except `POST /api/auth/login`.

---

## 1. Authentication

### `POST /api/auth/login`
Authenticates a user and returns a JWT access token.
- **Access:** Public
- **Request:**
```json
{
  "username": "sales1",
  "password": "Sales@123"
}
```
- **Response (`200 OK`):**
```json
{
  "token": "eyJhbGciOiJIUzI1NiJ9...",
  "tokenType": "Bearer",
  "expiresInMs": 28800000,
  "user": {
    "id": 2,
    "username": "sales1",
    "email": "priya.verma@herocycles.com",
    "fullName": "Priya Verma (Senior Sales)",
    "role": "SALESPERSON"
  }
}
```

### `POST /api/auth/logout`
Logs out the authenticated session (`200 OK`).

### `GET /api/auth/me`
Returns the current authenticated `UserSummaryDto` (`200 OK`).

---

## 2. Component Management

### `GET /api/components`
Lists components with optional query filters: `?type=FRAME&status=ACTIVE&search=steel`.
- **Access:** `ADMIN`, `SALESPERSON`
- **Response (`200 OK`):** Array of component objects.

### `GET /api/components/{id}`
Returns details for a single component (`200 OK`, or `404 Not Found`).
- **Access:** `ADMIN`, `SALESPERSON`

### `POST /api/components`
Creates a new component (status defaults to `ACTIVE`) and creates its initial `price_history` record.
- **Access:** `ADMIN` only (`403 Forbidden` for `SALESPERSON`)
- **Request:**
```json
{
  "componentCode": "FRM-STL-28",
  "name": "Heavy Duty Steel Frame 28\"",
  "componentType": "FRAME",
  "description": "Reinforced commuter frame",
  "compatibilitySpec": "DISC_OR_RIM",
  "price": 2450.00,
  "changeReason": "Initial launch price"
}
```
- **Response (`201 Created`):** Created `ComponentResponse`.

### `PUT /api/components/{id}`
Updates component metadata (`name`, `componentType`, `description`, `compatibilitySpec`). Does not overwrite price history.
- **Access:** `ADMIN` only

### `PATCH /api/components/{id}/status`
Activates or deactivates a component (`ACTIVE` / `INACTIVE`).
- **Access:** `ADMIN` only
- **Request:**
```json
{
  "status": "INACTIVE"
}
```

---

## 3. Price Management

### `PUT /api/components/{id}/price`
Updates a component's price inside a database transaction: closes the previous active `price_history` entry (`effectiveTo = now`) and inserts a new active price record (`effectiveTo = null`).
- **Access:** `ADMIN` only
- **Request:**
```json
{
  "price": 2350.00,
  "changeReason": "Steel raw material revision"
}
```
- **Validation:** Rejects negative, zero, or unchanged prices (`400 Bad Request`).

### `GET /api/components/{id}/price-history`
Returns the full chronological price audit history for a component.
- **Access:** `ADMIN` only

---

## 4. Pricing Engine

### `POST /api/pricing/calculate`
Independently evaluates selected components on the backend, validates active status, checks compatibility (`FRAME` vs `BRAKES`), and calculates total price.
- **Access:** `ADMIN`, `SALESPERSON`
- **Request:**
```json
{
  "componentIds": [1, 5, 9, 12]
}
```
- **Response (`200 OK`):**
```json
{
  "items": [
    {
      "componentId": 1,
      "componentCode": "FRM-STL-26",
      "componentName": "Steel Frame",
      "componentType": "FRAME",
      "componentTypeLabel": "Frame",
      "compatibilitySpec": "DISC_OR_RIM",
      "unitPrice": 2200.00,
      "quantity": 1,
      "lineTotal": 2200.00,
      "priceHistoryId": 2
    }
  ],
  "totalPrice": 4680.00,
  "itemCount": 4,
  "validForSave": true,
  "validationMessages": []
}
```

---

## 5. Bicycle Configurations

### `POST /api/configurations`
Independently validates all required compatible active components, computes authoritative prices, and saves the configuration with immutable `configuration_items` price snapshots.
- **Access:** `ADMIN`, `SALESPERSON`
- **Request:**
```json
{
  "configurationName": "Hero Sprint Urban Disc 21S",
  "componentIds": [1, 5, 9, 12],
  "notes": "Standard commuter build"
}
```
- **Response (`201 Created`):** `ConfigurationDetailResponse`.

### `GET /api/configurations`
Lists saved configurations (optional `?search=` filter). `ADMIN` receives all configurations; `SALESPERSON` receives their own configurations.
- **Access:** `ADMIN`, `SALESPERSON`

### `GET /api/configurations/{id}`
Returns full configuration metadata and snapshotted itemized breakdown (`unitPrice` at creation vs `currentCatalogPrice`).
- **Access:** `ADMIN` (any) or owning `SALESPERSON` (`403 Forbidden` for other salespeople).
