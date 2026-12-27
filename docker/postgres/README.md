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

Create a local role with suitable permissions and grant that role access to the databases. Keep the password in a local file outside the repository. When running a persistence-owning service, set `DB_URL`, `DB_USERNAME`, and `DB_PASSWORD_FILE` to the service's database URL, role name, and password-file path. The application loads and trims the file contents once before creating its datasource; missing, unreadable, or empty files fail startup. The acquirer does not persist state in the initial implementation. Exact PowerShell commands are in [the local PostgreSQL setup guide](../../docs/postgresql-local-setup.md).
