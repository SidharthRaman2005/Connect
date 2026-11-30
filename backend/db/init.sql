-- One-time database setup for Connect. Run as a PostgreSQL administrator.
--
--   "C:\Program Files\PostgreSQL\18\bin\psql.exe" -U postgres -f backend/db/init.sql
--
-- psql will prompt for your administrator password. The application creates and
-- keeps its tables in sync with Hibernate (ddl-auto: update) at startup.

-- Create the application database (ignore the error if it already exists).
CREATE DATABASE connect;

-- Create a dedicated runtime role. It owns the schema so it can create and
-- update tables. Pick a strong password and keep it in your secret store.
\connect connect
DO $$
BEGIN
    IF NOT EXISTS (SELECT FROM pg_roles WHERE rolname = 'connect_app') THEN
        CREATE ROLE connect_app LOGIN PASSWORD 'replace-with-a-strong-secret';
    END IF;
END
$$;
ALTER SCHEMA public OWNER TO connect_app;
GRANT ALL PRIVILEGES ON SCHEMA public TO connect_app;
GRANT ALL PRIVILEGES ON DATABASE connect TO connect_app;
