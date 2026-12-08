# StockPilot

## 1. Project overview

StockPilot is a local-first stock-monitoring app. It saves a single investor profile, generates a diversified starter watchlist, charts prices, tracks holdings, and sends alerts when configured risk rules are crossed.

> **Educational purposes only, not financial advice.** Investing involves risk, including possible loss of principal.

## 2. Features

- Investor onboarding for amount, risk tolerance, investment horizon, and optional sectors.
- Risk-aware recommendations with dollar allocations, estimated shares, rationales, and stop prices.
- Interactive price history charts for 1W, 1M, 6M, 1Y, and 5Y, with an S&P 500 comparison.
- Portfolio holdings, allocation, profit/loss, and day-change summaries.
- Scheduled stop-loss, trailing-stop, trend-break, daily-drop, and optional take-profit alerts.
- In-app SSE notifications, optional browser notifications, and configurable SMTP email.
- Deterministic offline mock data or an optional Yahoo-compatible live data adapter.

## 3. Tech stack

| Layer | Technology |
|---|---|
| Frontend | React 19, TypeScript, Vite 6, Tailwind CSS 3, Recharts, TanStack Query, React Router |
| Backend | Java 21, Spring Boot 3.5.3, Spring Web, Validation, Scheduling, SSE, Data JPA, Mail, Actuator |
| Database | PostgreSQL 16 in Compose; H2 in local development |
| Migrations and cache | Flyway, Caffeine with a 10-minute history cache |
| API documentation | Springdoc OpenAPI / Swagger UI |
| Tests | JUnit 5, Mockito-enabled Spring test starter, Vitest, React Testing Library |
| Packaging | Docker Compose, Maven, npm |

## 4. Prerequisites

Install the tools below. Docker Compose v2 is the `docker compose` subcommand, not the legacy `docker-compose` command. The project does not include a Maven wrapper.

| Tool | Minimum / recommended version | Verify |
|---|---:|---|
| Java JDK | 21 minimum | `java -version` |
| Maven | 3.6.3 minimum for Spring Boot 3.5; 3.9+ matches the backend container | `mvn -version` |
| Node.js | 18.x, 20.x, or 22+ per the locked Vite/Vitest runtime constraint; 22 is used in the frontend container | `node --version` |
| npm | 9+ for the lockfile v3 used by `npm ci`; npm ships with Node.js | `npm --version` |
| Docker Engine or Docker Desktop | Current version with Compose v2 | `docker --version` |
| Docker Compose | v2 | `docker compose version` |
| Git | 2.30+ recommended | `git --version` |

Java 21 is the backend compilation target. Maven 3.9 and Node.js 22 are the versions used by the project Docker build images. The frontend lockfile is installed with `npm ci`.

## 5. Project structure

```text
StockPilot/
├── backend/
│   ├── src/main/java/com/stockpilot/
│   │   ├── alerts/           # Alert rules, scheduled monitoring, SSE, email settings
│   │   ├── common/           # CORS and API error handling
│   │   ├── market/           # MarketDataProvider, mock/Yahoo adapters, history API
│   │   ├── portfolio/        # Holding and portfolio endpoints
│   │   ├── profile/          # Investor profile and persistence
│   │   └── recommendation/   # Pluggable recommendation strategy
│   ├── src/main/resources/
│   │   ├── db/migration/     # Flyway SQL migrations
│   │   └── application.yml   # Spring configuration and environment defaults
│   ├── src/test/             # Backend unit tests
│   ├── Dockerfile            # Java 21 backend image
│   └── pom.xml               # Maven dependencies and build
├── frontend/
│   ├── src/
│   │   ├── components/       # Charts and notification UI
│   │   ├── pages/             # Onboarding, recommendations, portfolio, alerts, settings
│   │   └── App.tsx            # Dashboard and routes
│   ├── public/                # Static assets
│   ├── Dockerfile             # Vite build served by Nginx
│   ├── nginx.conf             # SPA routing and backend proxy
│   ├── package.json           # npm scripts and dependencies
│   └── vite.config.ts         # Vite port, API proxy, test configuration
├── .env.example               # Compose and SMTP environment variable template
├── docker-compose.yml         # PostgreSQL, backend, and frontend services
├── package-lock.json          # Empty root stub; frontend dependencies are under frontend/
└── README.md
```

## 6. Setup, step by step

### 6a. Clone the repository and enter the project

Replace `REPLACE_WITH_REPOSITORY_CLONE_URL` with the clone URL provided by your project host. A repository URL is not configured in this workspace.

**macOS / Linux / PowerShell:**

```sh
git clone "REPLACE_WITH_REPOSITORY_CLONE_URL" StockPilot
```

**Expected result:** Git creates a `StockPilot` directory. The repository host and URL must be supplied by your team.

```sh
cd StockPilot
```

**Expected result:** the current directory contains `docker-compose.yml`, `.env.example`, `backend/`, and `frontend/`.

### 6b. Create `.env` and review each variable

**macOS / Linux:**

```sh
cp .env.example .env
```

**Expected result:** `.env` exists at the project root.

**Windows PowerShell:**

```powershell
Copy-Item .env.example .env
```

**Expected result:** `.env` exists at the project root.

Open `.env` in a text editor.

**macOS / Linux:**

```sh
nano .env
```

**Windows PowerShell:**

```powershell
notepad .env
```

**Expected result:** the editor opens the root environment file. Replace `POSTGRES_PASSWORD` with a private local password before using the database beyond a disposable development machine.

| Variable | Purpose | Required or optional | Example value |
|---|---|---|---|
| `POSTGRES_DB` | Compose PostgreSQL database name | Optional; default shown | `stockpilot` |
| `POSTGRES_USER` | Compose PostgreSQL username | Optional; default shown | `stockpilot` |
| `POSTGRES_PASSWORD` | PostgreSQL password; Compose requires this value | Required for Compose | `replace-with-a-private-password` |
| `FRONTEND_PORT` | Host port mapped to the frontend container | Optional; default shown | `3000` |
| `BACKEND_PORT` | Host port mapped to the backend container | Optional; default is `8080` | `8080` |
| `SPRING_PROFILES_ACTIVE` | Selects market provider profile | Optional; default is `mock` | `mock` or `yahoo` |
| `CORS_ALLOWED_ORIGINS` | Comma-separated allowed browser origins | Optional; default shown | `http://localhost:3000,http://localhost:5173` |
| `DATABASE_URL` | Backend JDBC URL when using local PostgreSQL instead of default H2; Compose builds its URL automatically | Optional for local PostgreSQL | `jdbc:postgresql://localhost:5432/stockpilot` |
| `DATABASE_USERNAME` | Local PostgreSQL username; Compose sets it from `POSTGRES_USER` | Optional for local PostgreSQL | `stockpilot` |
| `DATABASE_PASSWORD` | Local PostgreSQL password; Compose sets it from `POSTGRES_PASSWORD` | Optional for local PostgreSQL | `replace-with-a-private-password` |
| `SMTP_HOST` | SMTP server hostname for email delivery | Optional | `smtp.example.com` |
| `SMTP_PORT` | SMTP server port | Optional; default is `587` | `587` |
| `SMTP_USERNAME` | SMTP authentication username | Optional | `your-smtp-user` |
| `SMTP_PASSWORD` | SMTP authentication password or app password | Optional | `your-smtp-password` |
| `SMTP_FROM` | Sender address for alert email | Optional; default shown | `alerts@example.com` |
| `SMTP_AUTH` | Enables SMTP authentication | Optional; default is `false` | `true` |
| `SMTP_STARTTLS` | Enables SMTP STARTTLS | Optional; default is `true` | `true` |

The current Yahoo-compatible provider does **not** use an API key. There is no API-key variable in `.env.example`; do not add `MARKET_DATA_API_KEY` expecting the app to read it. If you later add an adapter for a key-based vendor, obtain a key from that vendor’s official account page, add a dedicated environment variable to `.env.example` and Compose, and read it from configuration. Do not commit the real key.

### 6c. Choose a data mode

**Mock mode** is the default. It is deterministic, works offline, and needs no API key.

```dotenv
SPRING_PROFILES_ACTIVE=mock
```

**Expected result:** the mock adapter supplies generated daily prices and recommendations.

**Yahoo-compatible live mode** uses Yahoo’s chart endpoint. It requires network access but no API key.

```dotenv
SPRING_PROFILES_ACTIVE=yahoo
```

**Expected result:** history and recommendations request Yahoo-compatible chart data. Public free endpoints can be rate-limited or change without notice; switch back to `mock` if live requests fail.

For local development, set the same profile in the shell instead of editing `.env`:

**macOS / Linux:**

```sh
export SPRING_PROFILES_ACTIVE=mock
```

**Windows PowerShell:**

```powershell
$env:SPRING_PROFILES_ACTIVE = "mock"
```

Change `mock` to `yahoo` to select the live adapter.

For Docker Compose, open `.env` using the editor command in step 6b and set `SPRING_PROFILES_ACTIVE` to either `mock` or `yahoo`. Recreate the backend after saving:

```sh
docker compose up --build -d backend
```

**Expected result:** the backend restarts with the selected provider profile.

## 7. Run option A: Docker Compose (recommended)

Run these commands from the project root, in the folder containing `docker-compose.yml`, after creating `.env`.

1. Confirm Docker Engine is running and Compose can read the configuration:

   ```sh
   docker info
   docker compose config
   ```

   **Expected result:** `docker info` prints server information. Compose prints the resolved services and configuration without an error. The output may include your local database password; do not share it.

2. Build all three images and start PostgreSQL, backend, and frontend:

   ```sh
   docker compose up --build -d
   ```

   **Expected result:** Compose reports the services started. PostgreSQL must become healthy, then the backend must pass its health check before the frontend starts.

3. Check service status:

   ```sh
   docker compose ps
   ```

   **Expected result:** `db`, `backend`, and `frontend` are listed; the database and backend become healthy after startup.

4. Open the app and service endpoints:

   | Service | URL |
   |---|---|
   | Frontend | [http://localhost:3000](http://localhost:3000) (or the configured `FRONTEND_PORT`) |
   | Backend | [http://localhost:8080](http://localhost:8080) (or the configured `BACKEND_PORT`) |
   | Swagger UI | [http://localhost:8080/swagger-ui.html](http://localhost:8080/swagger-ui.html) |
   | OpenAPI JSON | [http://localhost:8080/v3/api-docs](http://localhost:8080/v3/api-docs) |
   | Health | [http://localhost:8080/actuator/health](http://localhost:8080/actuator/health) |

   **Expected result:** health returns `{"status":"UP"}` when the application and database are healthy.

5. Follow logs from all services:

   ```sh
   docker compose logs -f
   ```

   **Expected result:** live logs from all services. Press `Ctrl+C` to stop following logs; this does not stop the containers.

   To follow only one service, use one of these commands:

   ```sh
   docker compose logs -f frontend
   docker compose logs -f backend
   docker compose logs -f db
   ```

6. Rebuild only the frontend after changing frontend source, `package.json`, or Vite build configuration:

   ```sh
   docker compose up --build -d frontend
   ```

   **Expected result:** Compose rebuilds and recreates the frontend container, keeping the database volume and backend service. Refresh the browser after the frontend is healthy.

7. Rebuild only the backend after changing backend source or `pom.xml`:

   ```sh
   docker compose up --build -d backend
   ```

   **Expected result:** Compose rebuilds and recreates the backend. Compose also starts its database dependency if it is not already running. The frontend is not rebuilt.

8. Rebuild and recreate all services after changing Compose configuration or when you want a clean full application restart:

   ```sh
   docker compose up --build -d
   ```

   **Expected result:** all services use their current image builds and configuration. Database data remains in the named volume.

9. Stop the services and preserve database data:

   ```sh
   docker compose down
   ```

   **Expected result:** containers and the Compose network are removed; the `stockpilot-db` volume remains.

10. Stop the services and delete all saved PostgreSQL data:

   ```sh
   docker compose down -v
   ```

   **Expected result:** containers, network, and database volume are removed. This permanently deletes the local portfolio and profile data.

## 8. Run option B: local development without Docker

The default local configuration uses an in-memory H2 database. No database server is needed; H2 data is reset when the backend stops.

1. Start the backend from a terminal:

   **macOS / Linux:**

   ```sh
   cd backend && mvn spring-boot:run
   ```

   **Windows PowerShell:**

   ```powershell
   Set-Location backend
   mvn spring-boot:run
   ```

   **Expected result:** Spring Boot starts on port `8080`; Flyway applies migrations to H2. Keep this terminal running.

2. Start the frontend from a second terminal at the project root:

   **macOS / Linux:**

   ```sh
   cd frontend && npm ci && npm run dev
   ```

   **Windows PowerShell:**

   ```powershell
   Set-Location frontend
   npm ci
   npm run dev
   ```

   **Expected result:** Vite serves the frontend on port `5173` and proxies `/api`, `/actuator`, and OpenAPI requests to `localhost:8080`.

3. Open the local development URLs:

   | Service | URL |
   |---|---|
   | Frontend | [http://localhost:5173](http://localhost:5173) |
   | Backend | [http://localhost:8080](http://localhost:8080) |
   | Swagger UI | [http://localhost:8080/swagger-ui.html](http://localhost:8080/swagger-ui.html) |
   | Health | [http://localhost:8080/actuator/health](http://localhost:8080/actuator/health) |

   **Expected result:** both terminals remain running and the browser displays the StockPilot dashboard.

To use a local PostgreSQL server instead of H2, create a database and set `DATABASE_URL`, `DATABASE_USERNAME`, and `DATABASE_PASSWORD` in the backend shell before running Maven. The application uses Flyway on startup.

**macOS / Linux:**

```sh
export DATABASE_URL='jdbc:postgresql://localhost:5432/stockpilot'
export DATABASE_USERNAME='stockpilot'
export DATABASE_PASSWORD='replace-with-your-local-password'
cd backend && mvn spring-boot:run
```

**Windows PowerShell:**

```powershell
$env:DATABASE_URL = "jdbc:postgresql://localhost:5432/stockpilot"
$env:DATABASE_USERNAME = "stockpilot"
$env:DATABASE_PASSWORD = "replace-with-your-local-password"
Set-Location backend
mvn spring-boot:run
```

**Expected result:** the backend connects to the already-running PostgreSQL database and applies Flyway migrations. PostgreSQL must already be installed, running, and have the named database/user.

## 9. Verify it works

- [ ] Open `/onboarding` in the frontend and save an investor profile.
- [ ] Open `/recommendations`; recommendation cards show charts and range controls for **1W, 1M, 6M, 1Y, and 5Y**.
- [ ] Select a range and confirm the history line and return update.
- [ ] Add a holding on `/portfolio` to see its current mock price and P/L.
- [ ] Confirm the health endpoint returns `UP`.
- [ ] During US market hours, optionally trigger a test alert as described below.

Check backend health:

```sh
curl -fsS http://localhost:8080/actuator/health
```

**Expected result:** `{"status":"UP"}`.

Request history from the backend:

```sh
curl -fsS 'http://localhost:8080/api/stocks/VOO/history?range=1M'
```

**Expected result:** JSON with `ticker`, `range`, `percentChange`, and dated closing-price `points`. Valid ranges are `1W`, `1M`, `6M`, `1Y`, and `5Y`.

**Windows PowerShell equivalent:**

```powershell
Invoke-RestMethod 'http://localhost:8080/api/stocks/VOO/history?range=1M'
```

**Expected result:** a PowerShell object with the same history fields.

### Test an alert

There is no public “fire test alert” endpoint. To test the actual monitor, add a temporary holding through `/portfolio` while using mock mode. Set its buy price at least 12% above its current mock price so it is below the default 10% hard-stop threshold. The scheduled job checks every five minutes on weekdays between 9:30 a.m. and 4:00 p.m. America/New_York time. Confirm the new alert on `/alerts`, then remove the temporary holding. Outside market hours, wait until the next eligible run.

## 10. Configure alerts

### Thresholds

- **Hard stop-loss:** defaults to 10% below purchase price.
- **Trailing stop:** defaults to 12% below the highest price tracked since purchase.
- **Trend break:** triggers when the current price is below the 200-day moving average.
- **Daily drop:** triggers at a drop of 7% or more versus the previous available daily close.
- **Take-profit:** disabled unless a percentage is set on a holding.

The monitor runs every five minutes during weekday market hours in `America/New_York`. Rules are configured per holding when it is added. The Settings page stores default thresholds in browser local storage and pre-fills the add-holding form; changing defaults does not rewrite existing holdings.

### In-app and browser notifications

In-app alerts and the unread count use the `/api/alerts/stream` SSE endpoint. Browser notifications can be enabled on `/settings`; the browser will ask for notification permission. They require the app page to be open to receive the live event.

### Email notifications

Set the SMTP variables in the root `.env`, then restart the backend/container:

```dotenv
SMTP_HOST=smtp.example.com
SMTP_PORT=587
SMTP_USERNAME=your-smtp-user
SMTP_PASSWORD=your-smtp-app-password
SMTP_FROM=alerts@example.com
SMTP_AUTH=true
SMTP_STARTTLS=true
```

Enable email and enter the recipient address on `/settings`. SMTP host and credentials must come from your email provider. Never use a real secret in source control. Email delivery is not verified until an alert is delivered through a working SMTP service.

## 11. Running tests

Run backend tests from the project root:

```sh
cd backend && mvn test
```

**Expected result:** Maven reports successful JUnit tests for history, recommendation scoring, and alert rules.

Run frontend tests and the production build:

```sh
cd frontend && npm ci && npm test && npm run build
```

**Expected result:** Vitest passes and Vite writes the production build to `frontend/dist/`.

## 12. Troubleshooting

| Problem | Fix |
|---|---|
| Port `3000`, `8080`, or `5173` is already in use | Change `FRONTEND_PORT` or `BACKEND_PORT` in `.env` for Compose. For local development, stop the process using the port; Vite may choose a different available port, in which case update `CORS_ALLOWED_ORIGINS` if needed. |
| Live market-data request fails or returns HTTP 429 | Yahoo-compatible public data may be rate-limited or unavailable. The adapter retries transient failures and caches history for 10 minutes. Switch `SPRING_PROFILES_ACTIVE` back to `mock`, or wait before retrying. |
| Browser reports a CORS error | Ensure the exact frontend origin is included in `CORS_ALLOWED_ORIGINS` (comma-separated), then restart the backend. Compose defaults include ports 3000 and 5173. |
| Docker build or startup fails | Run `docker compose ps` and `docker compose logs -f`. Confirm Docker Engine is running, Compose v2 is installed, `.env` exists, and `POSTGRES_PASSWORD` is set. Rebuild with `docker compose up --build -d`. |
| Backend cannot connect to the database | In Compose, wait for the `db` health check and confirm the database name, user, and password in `.env`. Locally, H2 is the default. For local PostgreSQL, confirm the server/database and `DATABASE_URL`, `DATABASE_USERNAME`, and `DATABASE_PASSWORD`. |
| `.env` is missing | Copy `.env.example` to `.env` from the project root and fill in `POSTGRES_PASSWORD`. Compose requires it. |
| Profile or recommendations return an error before onboarding | Visit `/onboarding` and save a valid profile first. Recommendations depend on the saved single-user profile. |
| Health is `DOWN` | Check backend logs and database health. When running locally, `mvn spring-boot:run` must still be running. |
| Email alerts are not arriving | Confirm email is enabled on `/settings`, the recipient address is valid, SMTP variables are correct, and the backend was restarted after editing `.env`. Check backend logs for SMTP delivery errors. |
| Alert test does not appear | The scheduled job only runs on weekdays, 9:30 a.m.–4:00 p.m. Eastern, and checks every five minutes. Confirm the test holding is below its configured threshold and check `/alerts`. |

## 13. Architecture and API

```mermaid
flowchart LR
  Browser[React + TypeScript + Vite] -->|REST / SSE| API[Spring Boot API]
  API --> Strategy[RecommendationStrategy]
  Strategy --> Provider[MarketDataProvider]
  Provider --> Mock[Deterministic mock]
  Provider --> Yahoo[Yahoo-compatible adapter]
  API --> DB[(PostgreSQL / local H2)]
  API --> Scheduler[5-minute US/Eastern monitor]
  Scheduler --> Rules[Alert rule engine]
  Rules -->|SSE| Browser
  Rules -->|optional SMTP| Email[Email]
```

| Method | Path | Purpose |
|---|---|---|
| `GET` | `/api/stocks/{ticker}/history?range=1W\|1M\|6M\|1Y\|5Y` | Return daily closes and percent change for a range |
| `GET`, `POST` | `/api/profile` | Read or save the single-user investor profile |
| `GET` | `/api/recommendations` | Generate recommendations for the saved profile |
| `GET` | `/api/portfolio` | Return holdings, current value, daily movement, and P/L |
| `POST` | `/api/holdings` | Add a holding |
| `DELETE` | `/api/holdings/{id}` | Remove a holding and its alerts |
| `GET` | `/api/alerts` | List alerts |
| `GET` | `/api/alerts/unread-count` | Count unread active alerts |
| `POST` | `/api/alerts/{id}/read` | Mark an alert as read |
| `GET` | `/api/alerts/stream` | Subscribe to new alert events over SSE |
| `GET`, `PUT` | `/api/settings/notifications` | Read or save email notification preferences |
| `GET` | `/actuator/health` | Application health status |
| `GET` | `/v3/api-docs` | OpenAPI document |

Swagger UI is at `/swagger-ui.html`.

## 14. How to swap market data providers

The backend depends on the `MarketDataProvider` interface in `backend/src/main/java/com/stockpilot/market/MarketDataProvider.java`. The repository includes:

- `MockMarketDataProvider`, selected by `SPRING_PROFILES_ACTIVE=mock`. It generates deterministic offline data.
- `YahooMarketDataProvider`, selected by `SPRING_PROFILES_ACTIVE=yahoo`. It requests Yahoo-compatible daily chart history; no key is configured or required by this adapter.

To add another provider:

1. Implement `MarketDataProvider` in the `market` package.
2. Parse and validate the provider response into `PricePoint` entries.
3. Keep credentials in environment variables or a secret manager; do not hardcode them.
4. Add retry and rate-limit handling appropriate to that provider. History is cached with Caffeine for 10 minutes.
5. Select the implementation with a Spring profile and set `SPRING_PROFILES_ACTIVE` to that profile.
6. Add focused adapter tests and run `mvn test`.

The recommendation strategy is separate from the provider. `RecommendationStrategy` can be implemented independently when changing recommendation logic.

## 15. Contributing and License

### Contributing

Contributions are welcome. Open an issue or pull request with a concise description, include tests for behavior changes, and run the backend and frontend test commands before submitting.

### License

No license file is currently included. Add a `LICENSE` file and replace this placeholder with the selected license before redistributing the project.

## Known issues and limitations

- Docker Compose could not be run in the current authoring environment because Docker is not installed. Compose service ports and configuration were inspected, but a full container build/start remains unverified here.
- The repository clone URL is not configured in this workspace; obtain it from your Git host before running the clone step.
- The root contains an empty `package-lock.json` but no root `package.json`. It is not used by the app; run npm commands from `frontend/`.
- The recommendations use a curated list of large-cap stocks and ETFs, not all S&P 500 constituents.
- Yahoo-compatible public data is not a guaranteed provider contract. It may be rate-limited or unavailable.
- A single-user profile is stored without authentication. Do not expose this deployment to an untrusted network.
- Browser notification preferences live in that browser’s local storage; email preferences are stored by the backend.
- The dashboard charts show generated or provider history, not brokerage transactions or a verified account balance.
