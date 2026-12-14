# Stock Trading Platform

# TradeSphere

TradeSphere is an advanced, dark-first paper-trading terminal implemented with React/TypeScript/Vite and Spring Boot.

The application combines a React/TypeScript frontend with a Spring Boot API and simulated Indian stock market data.

## Prerequisites

- Java 17+
- Maven 3.9+
- MySQL 8+ for production-style persistence

## Database setup

```sql
CREATE DATABASE stock_trading_platform;
USE stock_trading_platform;
SOURCE database/schema.sql;
```

Set database credentials using environment variables:

```powershell
$env:DB_URL="jdbc:mysql://localhost:3306/stock_trading_platform?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC"
$env:DB_USERNAME="root"
$env:DB_PASSWORD="your-password"
```

Do not place real database passwords in source files.

## Backend

```powershell
cd backend
mvn spring-boot:run
```

The backend runs at `http://127.0.0.1:8080`.

For a local H2 fallback when MySQL is unavailable:

```powershell
cd backend
mvn spring-boot:run -Dspring-boot.run.profiles=h2
```

H2 data is in-memory and is reset whenever the backend stops.

## Frontend

For the React TradeSphere frontend:

```powershell
cd frontend
npm install
npm run dev -- --host 127.0.0.1 --port 4174
```

Open `http://127.0.0.1:4174`.

## Demo account

- Username: `demo`
- Password: `demo123`
- Virtual balance: `₹100,000`

New accounts receive the same ₹100,000 virtual balance.

## API endpoints

- `POST /api/auth/register`
- `POST /api/auth/login`
- `GET /api/dashboard`
- `GET /api/stocks`
- `GET /api/stocks/{id}`
- `GET /api/stocks/search?q=...`
- `POST /api/trading/buy`
- `POST /api/trading/sell`
- `GET /api/portfolio`
- `GET /api/portfolio/performance`
- `GET /api/transactions`
- `GET /api/watchlist`
- `POST /api/watchlist`
- `DELETE /api/watchlist/{stockId}`
- `GET /api/profile`
- `PUT /api/profile`
- `GET /api/v1/market/overview`
- `GET /api/v1/market/stocks`
- `POST /api/v1/orders`
- `GET /api/v1/orders`
- `GET /api/v1/orders/{orderId}`
- `DELETE /api/v1/orders/{orderId}`

## Tests

```powershell
cd backend
mvn test
```

## Troubleshooting

- Port 8080 in use: set `server.port` or stop the existing process.
- CORS blocked: open the frontend on `127.0.0.1:4174` or `localhost:4174`.
- MySQL unavailable: run with the `h2` profile for local demonstration.
