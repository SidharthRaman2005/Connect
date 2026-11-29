-- One-time database setup for Connect. Run as a PostgreSQL administrator.
--
-- Run this ONCE as the PostgreSQL superuser. From a terminal:
--
--   "C:\Program Files\PostgreSQL\18\bin\psql.exe" -U postgres -f backend/db/init.sql
--
-- psql will prompt for your administrator password. The application schema is
-- created and evolved by Flyway; Hibernate only validates it in production.

-- Create the application database (ignore the error if it already exists).
CREATE DATABASE connect;

-- ---------------------------------------------------------------------------
-- Create a dedicated runtime role. It can read and write application data but
-- cannot create/alter/drop tables, roles, or databases. Pick a strong password
-- and keep it in the deployment secret store, not in source control.
-- A separate connect_owner role owns the schema and runs Flyway migrations.
--
-- Replace both placeholder passwords before running this script.
DO $$
BEGIN
    IF NOT EXISTS (SELECT FROM pg_roles WHERE rolname = 'connect_app') THEN
        CREATE ROLE connect_app LOGIN PASSWORD 'replace-with-a-strong-secret';
    END IF;
    IF NOT EXISTS (SELECT FROM pg_roles WHERE rolname = 'connect_owner') THEN
        CREATE ROLE connect_owner LOGIN PASSWORD 'replace-with-a-different-strong-secret';
    END IF;
END
$$;
GRANT CONNECT ON DATABASE connect TO connect_app;
GRANT CONNECT ON DATABASE connect TO connect_owner;
\connect connect
REVOKE CREATE ON SCHEMA public FROM PUBLIC;
ALTER SCHEMA public OWNER TO connect_owner;
GRANT USAGE ON SCHEMA public TO connect_app;
GRANT SELECT, INSERT, UPDATE, DELETE ON ALL TABLES IN SCHEMA public TO connect_app;
GRANT USAGE, SELECT ON ALL SEQUENCES IN SCHEMA public TO connect_app;
ALTER DEFAULT PRIVILEGES FOR ROLE connect_owner IN SCHEMA public
    GRANT SELECT, INSERT, UPDATE, DELETE ON TABLES TO connect_app;
ALTER DEFAULT PRIVILEGES FOR ROLE connect_owner IN SCHEMA public
    GRANT USAGE, SELECT ON SEQUENCES TO connect_app;
