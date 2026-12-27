# VISAFlow Architecture

## Request flow

```text
Client
  -> Merchant Order Service: create order
  -> Merchant Payment Service: initiate payment
       -> Merchant Order Service: load order and update status
       -> Acquirer Service: authorization request
            -> VISA Network Service: select configured issuer by token prefix
                 -> Issuer Bank A or Issuer Bank B: deterministic authorization
                 <- issuer approval/decline
            <- network transaction response
       <- acquirer response
  <- payment result
```

Every hop is synchronous REST over HTTP. Payment, order, and network transaction records use UUID identifiers. The payment token is a simulation-only identifier; it is not a card number and is not persisted by the payment/network services.

## Service ownership

| Service | Owned data |
| --- | --- |
| Merchant Order | Order headers and order items |
| Merchant Payment | Payment state and transaction identifier |
| VISA Network | Routed transaction state and issuer code |
| Issuer A / Issuer B | Independent bank accounts and account balances |
| Inventory | Products, available quantities, reservations |
| Notification | Simulated notification records |
| Acquirer | No persistence in this iteration |

Each persistence-owning service has its own database configuration. Its service-specific URL variable takes precedence over `DB_URL` (a fallback), and `DB_USERNAME` is environment-supplied. The database password is loaded once from the external file named by `DB_PASSWORD_FILE` before datasource initialization. No service accesses another service's database.

## Routing and authorization behavior

VISA Network reads issuer prefixes and issuer URLs from `visa.routing.issuers` in its `application.properties`; environment placeholders allow endpoint overrides. It selects the first matching configured prefix. If no prefix matches it records `FAILED` / `UNKNOWN_ISSUER_RANGE`. If the selected issuer is unavailable, it records `FAILED` / `ISSUER_UNAVAILABLE`. It does not fail over to another issuer.

An issuer declines unknown tokens, blocked accounts, amounts above its configured maximum, or amounts exceeding the account balance. Approval deducts the authorized amount from that issuer's account balance. Bank A and Bank B have separate databases and can use separate maximum authorization amounts.

## Boundaries and limitations

The order/payment status updates span independent services and are not a distributed transaction. This is a deliberately small synchronous foundation, not production payment software. No retries, locking/concurrency control, event broker, tracing, container deployment, or real banking/card integration is present. Inventory reservations and notifications currently operate independently from payment orchestration.
