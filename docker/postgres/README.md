# PostgreSQL setup notes

This directory documents database setup only; it intentionally contains no Dockerfile, Compose file, or container configuration.

Create one PostgreSQL database per persistence-owning service:

```sql
CREATE DATABASE visaflow_orders;
CREATE DATABASE visaflow_payments;
CREATE DATABASE visaflow_network;
CREATE DATABASE visaflow_issuer_a;
CREATE DATABASE visaflow_issuer_b;
CREATE DATABASE visaflow_notifications;
CREATE DATABASE visaflow_inventory;
```

Create a local role with suitable permissions and grant that role access to the databases. Keep the password outside the repository. When running a service, set `DB_URL`, `DB_USERNAME`, and `DB_PASSWORD`; use the database corresponding to that service. The acquirer does not persist state in the initial implementation.
