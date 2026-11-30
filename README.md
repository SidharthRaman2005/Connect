# Connect

A student networking and collaboration platform for the VIT-AP community.

## Project layout

```
Connect/
├── frontend/     React.js web app (Vite)
└── backend/      Spring Boot API and PostgreSQL setup
```

## Prerequisites

- Node.js and npm
- JDK 21 and Maven 3.9+
- PostgreSQL 18

## Backend

### Local development

Create the database and roles once. Replace the two password placeholders in
`backend/db/init.sql` with strong unique secrets before running it as a
PostgreSQL administrator:

```powershell
"C:\Program Files\PostgreSQL\18\bin\psql.exe" -U postgres -f backend/db/init.sql
```

`connect_app` is the runtime role. It has database connect, schema usage, table
read/write, and sequence usage privileges, but cannot create, alter, or drop
schema objects. `connect_owner` owns the schema and is used only by Flyway to
apply migrations. Keep both passwords in a secret store in production. For an
existing database, transfer ownership of its existing tables and sequences to
`connect_owner` before Flyway adopts it.

Copy `backend/.env.example` to `backend/.env` and set the local database
password. The default profile is for development and uses Hibernate
`ddl-auto: update`. Start the API with:

```powershell
cd backend
mvn spring-boot:run
```

### Production schema migrations

Flyway is enabled for every profile. The first migration,
`V2026112401__baseline_current_schema.sql`, creates the current schema for a new
database. On an existing non-empty database, `baseline-on-migrate` records that
version without recreating tables; later idempotent migrations apply any
post-baseline changes and seed the approved tag catalog. Back up the database
before the first production deployment. Never edit a migration after it has
been applied; add a new versioned migration instead.

For an existing database, ensure its schema matches the entities represented by
the baseline, and that `connect_owner` can manage existing objects. At first
startup, Flyway adopts the schema at version `2026112401` and applies newer
migrations. For a new database, Flyway creates the baseline schema and then
applies all subsequent migrations.

For an existing database whose tables are still owned by the original
administrator, run this once as that administrator after creating the roles:

```sql
DO $$
DECLARE object_name text;
BEGIN
  FOR object_name IN SELECT tablename FROM pg_tables WHERE schemaname = 'public' LOOP
    EXECUTE format('ALTER TABLE public.%I OWNER TO connect_owner', object_name);
  END LOOP;
  FOR object_name IN SELECT sequencename FROM pg_sequences WHERE schemaname = 'public' LOOP
    EXECUTE format('ALTER SEQUENCE public.%I OWNER TO connect_owner', object_name);
  END LOOP;
END $$;
```

Set production secrets and exact frontend origins in the deployment
environment. `APP_CORS_ALLOWED_ORIGINS` is a comma-separated list of complete
origins (for example, `https://connect.example.edu,https://www.example.edu`).
Wildcards are rejected because credentialed CORS is enabled. Set
`DB_URL`, `DB_USERNAME=connect_app`, `DB_PASSWORD`,
`DB_MIGRATION_USERNAME=connect_owner`, `DB_MIGRATION_PASSWORD`, and
`GOOGLE_CLIENT_ID` explicitly. Then start with the production profile:

```powershell
java -Dspring.profiles.active=prod -jar target/connect-backend-0.0.1-SNAPSHOT.jar
```

The production profile disables dummy data and `/api/dev/**`, uses
`ddl-auto: validate`, and hides actuator health details. Schema changes happen
through Flyway migrations, not Hibernate startup DDL.

See [SECURITY.md](SECURITY.md) for the required production environment
variables, startup secret validation, and secret-manager injection guidance.

Health check: `http://localhost:8080/api/health`

## Frontend

Set up `frontend/.env` from `frontend/.env.example` and configure the Google
OAuth client ID and backend URL first. See
[frontend/README.md](frontend/README.md) for frontend setup.

```powershell
cd frontend
npm install
npm run dev
```

Google sign-in requires an authorized web origin configured in Google Cloud
Console.
