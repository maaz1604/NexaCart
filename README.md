# NexaCart

NexaCart is an online store built with React, TypeScript, Spring Boot and PostgreSQL. Customers can search the catalog, filter by category, manage a cart, pay with Razorpay and review their orders. Administrators can manage products and view all orders.

## Run locally on Windows

Start each terminal in the directory containing this README. You need Node.js 20 or later, npm, and a JDK. The Maven wrapper downloads Maven when needed. The backend needs access to the PostgreSQL database configured in the root `.env`.

**Terminal 1 — API**

With JDK 17, use the included launcher. It overrides the project's Java 21 target for this run only.

```powershell
.\backend\run-backend-java17.cmd
```

With JDK 21, use the Maven wrapper directly instead.

```powershell
cd backend
.\mvnw.cmd spring-boot:run
```

Wait for Spring Boot to start. Open [the product API](http://localhost:8080/products?size=1) to check the connection. The response includes the catalog size in `totalElements`.

**Terminal 2 — Storefront**

```powershell
cd frontend
npm.cmd ci
npm.cmd run dev
```

Run `npm.cmd ci` on first setup and whenever the lockfile changes. Open [NexaCart](http://localhost:5173). Vite forwards requests under `/api` to port 8080 and removes that prefix. For example, [the proxied product list](http://localhost:5173/api/products?size=1) should return the same data as the product API.

## Project layout

| Path | Purpose |
| --- | --- |
| `backend/src/main/` | Spring Boot controllers, services, persistence, security and application configuration |
| `backend/src/test/` | Backend tests |
| `backend/pom.xml`, `backend/.mvn/`, `backend/mvnw*` | Maven build and wrapper |
| `backend/seed-products.ps1` | Optional sample catalog importer that requires an admin token and writes to the configured database |
| `frontend/src/` | React pages, components and API client |
| `frontend/public/` | Images and other static assets |
| `docker-compose.yml` | Builds and starts the backend container |
| `.env` | Local backend settings and secrets, excluded from Git |

## Configuration

Keep the existing `.env` in the project root. Maven starts the application with that directory as its working directory. If launching the Java application directly from an IDE, set its working directory to the same root. Keep credentials out of the frontend.

For a fresh setup, supply these settings in the root `.env` using `NAME=value` lines.

| Service | Settings |
| --- | --- |
| PostgreSQL | `PGHOST`, `PGDATABASE`, `PGUSER`, `PGPASSWORD`, and optionally `PGPORT`, `PGSSLMODE`, `PGCHANNELBINDING` |
| Authentication | `JWT_SECRET` |
| Razorpay | `RAZORPAY_KEY_ID`, `RAZORPAY_KEY_SECRET` |
| Email | `EMAIL_USER`, `MAIL_PASSWORD` |

## Docker

To run the API with Docker Desktop instead of a local JDK, run `docker compose up --build` from the root. Compose uses the existing PostgreSQL connection and publishes the API on port 8080. Start the storefront separately using the Terminal 2 instructions. Stop the container with `docker compose down`.

## Tests and production build

Run the following from the project root with JDK 17. With JDK 21, omit `"-Djava.version=17"`.

```powershell
cd backend
.\mvnw.cmd "-Djava.version=17" test
cd ..\frontend
npm.cmd run build
```

The frontend build checks TypeScript and writes the compiled site to `frontend/dist/`. See the [frontend README](frontend/README.md) for the API routes and frontend scripts.
