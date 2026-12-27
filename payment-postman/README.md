# VISAFlow Postman CLI collection

This folder contains a Postman Collection v2.1, a local Postman environment, and a Windows command wrapper.

## Prerequisites

- Start the VISAFlow services and their databases first.
- Install Postman CLI and ensure `postman` is available in PATH.
- Run commands from this directory or invoke `run-postman.bat` by its full path.

## Commands

```bat
run-postman.bat flow
run-postman.bat order
run-postman.bat payment
run-postman.bat issuer-a
run-postman.bat issuer-b
run-postman.bat network
run-postman.bat acquirer
run-postman.bat notification
run-postman.bat inventory
run-postman.bat all
```

`flow` runs a minimal Bank A happy path in order: create the simulated Bank A account, create an order, initiate payment, then fetch payment details. Run it only once for the account token initially; account creation is intentionally not idempotent and a repeat can produce HTTP 409. A repeat of the complete flow will therefore stop at the duplicate account unless you change `paymentTokenA` in the environment or remove the account from the local database.

## Run directly with Postman CLI

```bat
postman collection run collection.json -e local.postman_environment.json
postman collection run collection.json -e local.postman_environment.json --folder "01 - Merchant Order Service (8081)"
```

## Data setup and flow

1. Create an issuer account on Bank A (or Bank B) with the matching simulated token prefix.
2. Create an order.
3. Initiate payment using that order's ID.
4. Inspect payment and transaction status.
5. Inventory is independent for now: create a product, fetch it, then reserve stock using an existing order ID.

The collection stores `orderId`, `paymentId`, and `transactionId` as collection variables from successful responses. The collection's default variables work when running without the environment too, but prefer the local environment for machine-specific values.

## Important notes

- Default ports are from the repository README: Order 8081, Acquirer 8082, Payment 8083, Network 8084, Issuer A 8085, Issuer B 8086, Notification 8087, Inventory 8088.
- The Acquirer, Network, and Issuer authorization endpoints are mainly internal/testing APIs. Prefer `flow` for an end-to-end merchant payment.
- Notification stores a simulated notification request only; it does not send an email/SMS.
- Inventory is not currently part of the payment orchestration.
- All tokens and transactions are simulated. Never use real card data or production credentials.
- The environment file contains local values only; do not add passwords or secrets to source control.
