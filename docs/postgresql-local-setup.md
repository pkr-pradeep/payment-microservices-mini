# Local PostgreSQL startup

The seven persistence-owning services read `DB_USERNAME` from their process environment. Each prefers its service-specific URL variable (`ORDERS_DB_URL`, `PAYMENTS_DB_URL`, `NETWORK_DB_URL`, `ISSUER_A_DB_URL`, `ISSUER_B_DB_URL`, `NOTIFICATIONS_DB_URL`, or `INVENTORY_DB_URL`) and falls back to `DB_URL`. A shared startup extension reads the password once from `DB_PASSWORD_FILE` before Spring initializes the datasource, trims surrounding whitespace/newlines, and supplies it as `spring.datasource.password`. Missing, unreadable, invalid, or empty password files fail startup. The password is not logged and is never stored in the repository.

Create `C:\visaflow-secrets\db-password.txt` locally outside the repository. Its only content should be the PostgreSQL password. Do not commit this file. Run `mvn install -DskipTests` once from the project root so the internal contracts/configuration modules are installed locally. Then run each command in a separate PowerShell terminal from the project root; each command targets its service's assigned database.

## Merchant Order

```powershell
$env:DB_URL = "jdbc:postgresql://localhost:5432/visaflow_orders"
$env:DB_USERNAME = "visaflow_app"
$env:DB_PASSWORD_FILE = "C:\visaflow-secrets\db-password.txt"
mvn -pl merchant-order-service spring-boot:run
```

## Merchant Payment

```powershell
$env:DB_URL = "jdbc:postgresql://localhost:5432/visaflow_payments"
$env:DB_USERNAME = "visaflow_app"
$env:DB_PASSWORD_FILE = "C:\visaflow-secrets\db-password.txt"
mvn -pl merchant-payment-service spring-boot:run
```

## VISA Network

```powershell
$env:DB_URL = "jdbc:postgresql://localhost:5432/visaflow_network"
$env:DB_USERNAME = "visaflow_app"
$env:DB_PASSWORD_FILE = "C:\visaflow-secrets\db-password.txt"
mvn -pl visa-network-service spring-boot:run
```

## Issuer Bank A

```powershell
$env:DB_URL = "jdbc:postgresql://localhost:5432/visaflow_issuer_a"
$env:DB_USERNAME = "visaflow_app"
$env:DB_PASSWORD_FILE = "C:\visaflow-secrets\db-password.txt"
mvn -pl issuer-bank-a-service spring-boot:run
```

## Issuer Bank B

```powershell
$env:DB_URL = "jdbc:postgresql://localhost:5432/visaflow_issuer_b"
$env:DB_USERNAME = "visaflow_app"
$env:DB_PASSWORD_FILE = "C:\visaflow-secrets\db-password.txt"
mvn -pl issuer-bank-b-service spring-boot:run
```

## Notification

```powershell
$env:DB_URL = "jdbc:postgresql://localhost:5432/visaflow_notifications"
$env:DB_USERNAME = "visaflow_app"
$env:DB_PASSWORD_FILE = "C:\visaflow-secrets\db-password.txt"
mvn -pl notification-service spring-boot:run
```

## Inventory

```powershell
$env:DB_URL = "jdbc:postgresql://localhost:5432/visaflow_inventory"
$env:DB_USERNAME = "visaflow_app"
$env:DB_PASSWORD_FILE = "C:\visaflow-secrets\db-password.txt"
mvn -pl inventory-service spring-boot:run
```

Acquirer is stateless and requires no PostgreSQL environment variables. No tables need to be created manually: with `spring.jpa.hibernate.ddl-auto=update`, Hibernate creates/updates tables from each service's mapped JPA entities when the service successfully connects.

To verify table creation, connect to each service database using `psql` and inspect the public schema, for example:

```powershell
psql -h localhost -p 5432 -U visaflow_app -d visaflow_orders -c "\dt"
```

Expected tables include `customer_order` and `order_item` for Merchant Order; `payment` for Merchant Payment; `network_transaction` for VISA Network; `bank_account` and `account_balance` for each issuer; `transaction_notification` for Notification; and `product` and `inventory_reservation` for Inventory. Run `\dt` against each corresponding database to verify its own tables.
