# TradeSphere — Stock Trading Simulator

TradeSphere is a paper-trading web application for exploring a simulated stock market, placing trades, and reviewing a portfolio. It is built with React and TypeScript on the frontend and Java with Spring Boot on the backend. Trades use virtual funds; this application does not connect to a real exchange or handle real money.

> **Project status:** The Overview, Markets, Portfolio, Trade, and Orders flows are the main implemented screens. Some other navigation sections are placeholders, and market data and performance displays are simulated. See [Current limitations](#current-limitations) before interpreting the displayed data.

## Screenshots

The screenshots below are captures of the running application at a desktop viewport.

<p align="center">
  <img src="screenshots/dashboard.png" width="100%" alt="TradeSphere Overview dashboard">
</p>

<p align="center">
  <img src="screenshots/portfolio.png" width="49%" alt="TradeSphere Portfolio screen">
  <img src="screenshots/trade.png" width="49%" alt="TradeSphere Trade screen">
</p>

## Features

- **Overview:** portfolio and cash summaries, a market watch list, and simulated chart and sector displays.
- **Markets:** browse and search seeded instruments.
- **Portfolio:** view holdings, average cost, invested value, current value, and unrealized profit or loss; sell held shares.
- **Trade:** choose an instrument and submit buy or sell orders using virtual cash.
- **Orders:** review orders and their reported status.
- **Backend:** Spring Boot REST API with JPA persistence, request validation, and HTTP Basic authentication for protected endpoints.

## Technology

- **Frontend:** React 19, TypeScript, Vite, Recharts, Axios, and lucide-react
- **Backend:** Java 17, Spring Boot 3.3, Spring Security, Spring Data JPA, and Maven
- **Databases:** MySQL by default; an in-memory H2 profile is available for local demos

## Requirements

- Java 17+
- Maven 3.9+
- Node.js 20.19+ or 22.12+, with npm
- MySQL 8+ for the default backend configuration, or use the H2 profile

## Run locally

Run the backend and frontend in separate PowerShell terminals from the project root.

### 1. Start the backend

The default configuration connects to a local MySQL database named `stock_trading_platform`. Create it before starting the API:

```sql
CREATE DATABASE stock_trading_platform;
```

Set the connection settings in the backend terminal if your local MySQL credentials differ from the defaults:

```powershell
$env:DB_URL="jdbc:mysql://localhost:3306/stock_trading_platform?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC"
$env:DB_USERNAME="root"
$env:DB_PASSWORD="your-local-password"
```

Then start Spring Boot:

```powershell
cd backend
mvn spring-boot:run
```

The API listens at `http://127.0.0.1:8080`. Hibernate updates the schema on startup.

#### Run with in-memory H2 instead

To try the application without setting up MySQL, start the backend with the `h2` profile:

```powershell
cd backend
mvn spring-boot:run "-Dspring-boot.run.profiles=h2"
```

H2 data is held in memory and is reset when the backend stops.

### 2. Start the frontend

In a second terminal:

```powershell
cd frontend
npm install
npm run dev -- --host 127.0.0.1 --port 4174
```

Open `http://127.0.0.1:4174`.

## Demo account

The backend seeds a demo user when its database is initialized:

| Username | Password | Starting virtual balance |
|---|---|---:|
| `demo` | `demo123` | ₹100,000 |

Newly registered accounts also receive ₹100,000 in virtual funds. The demo credentials and browser-side demo account configuration are for local demonstration only; do not use them as production credentials.

## API overview

Protected API routes use HTTP Basic authentication. The frontend is configured to use the demo account for its local demonstration flow.

| Method | Endpoint | Purpose |
|---|---|---|
| `POST` | `/api/auth/register` | Register an account |
| `POST` | `/api/auth/login` | Authenticate with account credentials |
| `GET` | `/api/dashboard` | Read dashboard data |
| `GET` | `/api/stocks`, `/api/stocks/{id}` | Browse instruments |
| `GET` | `/api/stocks/search?q={query}` | Search instruments |
| `POST` | `/api/trading/buy`, `/api/trading/sell` | Submit a market buy or sell |
| `GET` | `/api/portfolio` | Read portfolio and holdings |
| `GET` | `/api/transactions` | List transactions |
| `GET` | `/api/watchlist` | Read the server-side watchlist |
| `POST` | `/api/watchlist` | Add an instrument to the server-side watchlist |
| `DELETE` | `/api/watchlist/{stockId}` | Remove an instrument from the server-side watchlist |
| `GET` | `/api/v1/market/overview`, `/api/v1/market/stocks` | Read versioned market data |
| `GET` | `/api/v1/market/stocks/{symbol}`, `/api/v1/market/sectors` | Read instrument and sector data |
| `POST` | `/api/v1/orders` | Submit an order request |
| `GET` | `/api/v1/orders`, `/api/v1/orders/{orderId}` | List or retrieve orders |
| `DELETE` | `/api/v1/orders/{orderId}` | Request order cancellation |

## Validation

Run the backend test suite:

```powershell
cd backend
mvn test
```

Build and type-check the frontend:

```powershell
cd frontend
npm run build
```

## Current limitations

- Prices are seeded/simulated rather than live exchange quotes. The UI applies local price variation, and index, chart, and sector figures are illustrative—not verified historical market data.
- Market orders are the implemented execution path. The order API includes other order types, but there is no continuously running matching engine or market feed to trigger pending limit or stop orders.
- Watchlist endpoints exist on the backend, but the current frontend watchlist interaction is local UI state and is not persisted through those endpoints.
- Navigation items such as Analytics, Risk, and Settings are not complete product features and may show placeholder content.
- HTTP Basic and the demo credentials are suitable only for local demonstration. This project is not configured as production-grade identity or exchange infrastructure.
- The H2 profile is temporary in-memory storage. MySQL is the default local database configuration.

## License

No license file is currently included. Contact the project owner before redistributing or reusing this project.
