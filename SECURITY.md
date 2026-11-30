# Production secrets

The `prod` Spring profile validates required values before Spring creates the
datasource or application services. Startup fails with the missing setting
names and remediation, and error messages never include supplied values.

Required production configuration:

| Variable | Purpose |
| --- | --- |
| `JWT_SECRET` | Random HMAC signing key; at least 32 characters |
| `DB_URL` | PostgreSQL JDBC URL |
| `DB_USERNAME` | Least-privilege `connect_app` runtime role |
| `DB_PASSWORD` | Password for `connect_app` |
| `DB_MIGRATION_USERNAME` | Flyway migration role, normally `connect_owner` |
| `DB_MIGRATION_PASSWORD` | Password for the Flyway migration role |
| `GOOGLE_CLIENT_ID` | Google OAuth web client ID ending in `.apps.googleusercontent.com` |
| `APP_CORS_ALLOWED_ORIGINS` | Comma-separated exact production origins; `*` is rejected |

Store credentials in your deployment secret manager. Configure the deployment
platform to inject them into the backend process environment at runtime. Do not
commit real values, bake them into container images, or pass them as command
line arguments where process listings may reveal them. Use placeholders only
in `.env.example`; keep local values in the ignored `backend/.env` file.

Spring property precedence is command-line arguments, JVM system properties,
OS environment variables, then config files. `spring-dotenv` loads
`backend/.env` for local development. For production, inject values through the
deployment environment so secret-manager rotation and access controls remain
outside the application artifact.
