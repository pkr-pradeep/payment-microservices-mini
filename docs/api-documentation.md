# API Documentation

All endpoints accept and return JSON. UUID values are shown as `{uuid}`. Validation failures return `400`; unknown resources return `404`; duplicate account/product identifiers return `409`. Error response shape:

```json
{
  "timestamp": "2026-01-01T12:00:00Z",
  "status": 400,
  "error": "Request validation failed",
  "details": { "field": "must not be blank" }
}
```

## Merchant Order Service — `http://localhost:8081`

### `POST /api/orders`

```json
{
  "customerReference": "customer-123",
  "items": [
    { "productCode": "BOOK-1", "quantity": 2, "unitPrice": 12.50 }
  ]
}
```

Returns `201 Created` with `orderId`, computed `totalAmount`, status `PENDING`, items, and timestamps.

### `GET /api/orders/{orderId}`

Returns order details and current status.

### `PUT /api/orders/{orderId}/status`

Internal payment-service operation. Body: `{"status":"APPROVED"}`. Supported statuses: `PENDING`, `PROCESSING`, `APPROVED`, `DECLINED`, `FAILED`, `REVERSED`.

## Merchant Payment Service — `http://localhost:8083`

### `POST /api/orders/{orderId}/payments`

Body: `{"paymentToken":"SIM-A-demo-001"}`. The order amount is authoritative; callers cannot override it. Returns `201 Created` with payment ID, transaction ID, amount, status, and error code if declined/failed.

### `GET /api/payments/{paymentId}`

Returns current payment status.

### `GET /api/transactions/{transactionId}`

Returns the payment associated with the transaction ID.

## Acquirer Service — `http://localhost:8082`

### `POST /api/authorizations`

Internal endpoint accepting `transactionId`, `paymentToken`, and positive `amount`. It forwards the request to VISA Network and returns its authorization response.

## VISA Network Service — `http://localhost:8084`

### `POST /api/authorizations`

Routes by token prefix configured in `visa.routing.issuers`. Response includes transaction ID, status, error code/message, and processing time.

### `GET /api/transactions/{transactionId}`

Returns the recorded network transaction status.

## Issuer Bank A/B Services — `http://localhost:8085` / `http://localhost:8086`

### `POST /api/accounts`

```json
{ "paymentToken": "SIM-A-demo-001", "openingBalance": 250.00 }
```

Creates a simulated account and balance; returns account ID, balance, and active flag. Use a Bank A token prefix with Bank A and a Bank B prefix with Bank B.

### `POST /api/authorizations`

Internal endpoint accepting `transactionId`, `paymentToken`, and positive `amount`. It returns `APPROVED` or `DECLINED`, with codes such as `ACCOUNT_NOT_FOUND`, `INSUFFICIENT_FUNDS`, and `AUTHORIZATION_LIMIT_EXCEEDED`.

## Notification Service — `http://localhost:8087`

### `POST /api/notifications`

Accepts `transactionId`, `destination`, and `message`. Persists a simulated notification and returns `202 Accepted`. No external message delivery occurs.

## Inventory Service — `http://localhost:8088`

### `POST /api/products`

Creates a product using `productCode`, `name`, and non-negative `availableQuantity`; returns `201 Created`.

### `GET /api/products/{productCode}`

Returns product details and available stock.

### `POST /api/reservations`

Accepts `orderId`, `productCode`, and positive `quantity`. Returns `201 Created` with reservation status `RESERVED` or `REJECTED`. The payment flow does not yet call inventory.
