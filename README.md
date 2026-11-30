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

`connect_app` is the runtime role used by the application. Keep its password in
a secret store in production.

Copy `backend/.env.example` to `backend/.env` and set the local database
password. The default profile is for development and uses Hibernate
`ddl-auto: update`. Start the API with:

```powershell
cd backend
mvn spring-boot:run
```

Set production secrets and exact frontend origins in the deployment
environment. `APP_CORS_ALLOWED_ORIGINS` is a comma-separated list of complete
origins (for example, `https://connect.example.edu,https://www.example.edu`).
Wildcards are rejected because credentialed CORS is enabled. Set
`DB_URL`, `DB_USERNAME=connect_app`, `DB_PASSWORD`, `JWT_SECRET`, and
`GOOGLE_CLIENT_ID` explicitly. Then start with the production profile:

```powershell
java -Dspring.profiles.active=prod -jar target/connect-backend-0.0.1-SNAPSHOT.jar
```

The production profile disables dummy data and `/api/dev/**`, keeps the schema
in sync with Hibernate `ddl-auto: update`, and exposes only a detail-free
`/actuator/health` probe.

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
