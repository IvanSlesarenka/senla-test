# Senla Test Task

## 📌How to launch:

- **Steps:**
  - Launch Docker Desktop;
  - Make sure that port:*8081* is available;
  - Run *docker compose up --build* in the project's root directory.

- **Requirements:**
  - Java 21+;
  - IntelliJ IDEA;
  - Docker Desktop.

## 📌How to use endpoints:
- **Via Swagger:**
  - All endpoints: *http://localhost:8081/swagger-ui/index.html#*
- **Directly:**
  - Get trading pair: *http://localhost:8081/api/v1/trading_pairs/BNBUSDT*
  - Get average price: *http://localhost:8081/api/v1/trading_pairs/average_price?symbol=BNBUSDT&from=2026-12-20T11%3A05%3A18.273Z&to=2026-12-30T11%3A05%3A18.273Z*
  - Get all trading pairs: *http://localhost:8081/api/v1/trading_pairs?from=2026-12-20T10%3A45%3A24.769437Z&to=2026-12-30T10%3A45%3A24.769437Z&page=0&size=5*
  - Get a trend: *http://localhost:8081/api/v1/trading_pairs/trend?symbol=BNBUSDT&from=2026-12-29T20%3A45%3A49.617Z&to=2026-12-30T10%3A45%3A49.617Z*

## 📌Environment variables:
- **Create .env file in the project's root directory**
- **Variables supported:**
  - SPRING_DATASOURCE_URL - *PostgreSQL JDBC connection URL;*
  - POSTGRES_USER - *PostgreSQL database username;*
  - POSTGRES_PASSWORD - *PostgreSQL database password;*
  - POSTGRES_DB - *PostgreSQL database name;*
  - BINANCE_URL - *Binance API for getting trading pairs price;*
  - BINANCE_POLL_INTERVAL - *interval between scheduled trading price updates, in milliseconds.*
- ***You can find default values in the *application.properties* file.**
