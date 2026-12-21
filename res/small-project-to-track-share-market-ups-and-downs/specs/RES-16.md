Developer ticket created by the PM agent for RES-15 (https://bains-consultancy.atlassian.net/browse/RES-15)
Technical specification (Confluence): https://bains-consultancy.atlassian.net/wiki/spaces/CS/pages/7077912/RES-15+Technical+Specification+-+Small+project+to+track+share+market+ups+and+downs
Repository folder: res/small-project-to-track-share-market-ups-and-downs
Technical specification
# Technical Specification: RES-15 – Small Share‑Market Tracker

## Objective
Build a lightweight Spring Boot 3 application that lets a single user maintain a watchlist of stock symbols, periodically fetches price data from an external market‑data API, stores daily snapshots in an H2 database, and exposes a REST API plus a minimal Thymeleaf dashboard showing current change, historical charts, top movers and threshold alerts.

## Deliverable Type
code

## Functional Requirements
1. **Watchlist Management**  
   1.1. `POST /api/v1/watchlist` – add a symbol (JSON body `{ "symbol": "AAPL" }`).  
   1.2. `GET /api/v1/watchlist` – list all watched symbols with latest price, absolute change, and percent change.  
   1.3. `DELETE /api/v1/watchlist/{symbol}` – remove a symbol.  
   1.4. Invalid or unsupported symbols must return **400 Bad Request** with a clear error message.

2. **Quote Retrieval**  
   2.1. `GET /api/v1/stocks/{symbol}/quote` – return the most recent `PriceSnapshot` for the symbol (open, high, low, close, volume, timestamp).  
   2.2. If no snapshot exists, trigger an immediate fetch from the external provider (subject to rate‑limit handling).

3. **Historical Data**  
   3.1. `GET /api/v1/stocks/{symbol}/history?from=yyyy‑MM‑dd&to=yyyy‑MM‑dd` – return a list of daily closing `PriceSnapshot`s ordered by date.  
   3.2. The endpoint must validate the date range (max 365 days) and return **400** on invalid input.

4. **Market Movers**  
   4.1. `GET /api/v1/market/movers` – return two arrays: top 5 gainers and top 5 losers among the current watchlist, sorted by percent change (today’s close vs previous close).  

5. **Alert Management**  
   5.1. `POST /api/v1/alerts` – create an alert (`symbol`, `thresholdPercent`, `direction` = UP/DOWN/EITHER).  
   5.2. `GET /api/v1/alerts` – list all alerts with current status (`active`, `lastTriggered`).  
   5.3. When a price move crosses the configured threshold, the alert is **triggered once per calendar day**; the trigger is recorded in the DB and a log entry is written (`INFO Alert triggered: …`).  

6. **Scheduled Price Refresh**  
   6.1. Every 15 minutes **during market hours** (09:00‑16:30 local time, configurable) the system fetches the latest quote for every symbol in the watchlist.  
   6.2. At market close (16:30) a final fetch stores the closing price as the daily snapshot.  
   6.3. Each successful fetch creates a `PriceSnapshot` row; only one snapshot per symbol per day is kept for the *closing* price (others are retained for intra‑day analysis but may be pruned later).

7. **Resilience**  
   7.1. External API calls must have a configurable timeout (5 s) and a single retry on failure.  
   7.2. If the provider is unavailable, the API must return the **most recent stored snapshot** with its timestamp and a warning header `X-Data-Source: cache`.  

8. **Dashboard**  
   8.1. A single Thymeleaf page at `/dashboard` shows the watchlist with green/red change indicators and a Chart.js line chart for each symbol’s price history (last 30 days).  
   8.2. The page loads data via the same REST endpoints (AJAX) – no server‑side rendering of the chart data.

9. **Configuration & Security**  
   9.1. External provider base URL and API key are stored in `application.yml` under `market.api.*` and must never be logged.  
   9.2. The API key is read from an environment variable (`MARKET_API_KEY`) at runtime.

10. **Documentation & Tests**  
    10.1. Generate an OpenAPI 3 spec (`openapi.yaml`) from controller annotations.  
    10.2. Unit tests for change calculation, alert triggering logic, and repository CRUD.  
    10.3. Integration test using WireMock to mock the external provider, covering successful fetch, rate‑limit response, and provider outage.

## Technical Approach
- **Language & Platform**: Java 17, Spring Boot 3, Maven.
- **Persistence**: Spring Data JPA with H2 (in‑memory) for prototype; entities: `Stock`, `PriceSnapshot`, `WatchlistItem`, `Alert`.
- **Scheduling**: Spring `@Scheduled` with a cron expression derived from configurable market‑hours properties.
- **External API Client**: Spring `WebClient` (reactive, non‑blocking) wrapped in a `MarketDataClient` service; response mapping to internal DTOs.
- **Caching**: Simple in‑memory `ConcurrentHashMap<String, PriceSnapshot>` to avoid duplicate fetches within the same minute (respect rate limits).
- **REST Layer**: Controllers under `com.example.markettracker.api` using Spring MVC, request/response DTOs, validation via `javax.validation`.
- **Dashboard**: Thymeleaf template (`dashboard.html`) under `src/main/resources/templates`; static assets (Chart.js) under `static/js`. Data fetched via JavaScript `fetch()` calls to the REST API.
- **Logging**: SLF4J; alerts logged at INFO level with a unique correlation ID.
- **Testing**: JUnit 5, Spring Boot Test, WireMock for external API simulation, AssertJ for assertions.
- **Build**: Maven `spring-boot-maven-plugin` for executable jar.

## Files To Produce
- `pom.xml` – Maven build definition with Spring Boot, WebFlux (WebClient), Data JPA, H2, Thymeleaf, Lombok, OpenAPI generator, WireMock test dependencies.
- `src/main/resources/application.yml` – default configuration (server port, market API placeholders, scheduler settings).
- `src/main/java/com/example/markettracker/MarketTrackerApplication.java` – Spring Boot entry point.
- `src/main/java/com/example/markettracker/config/MarketApiConfig.java` – reads `market.api.*` properties, injects API key from env.
- `src/main/java/com/example/markettracker/client/MarketDataClient.java` – WebClient wrapper, DTO mapping, retry/timeout logic.
- `src/main/java/com/example/markettracker/model/Stock.java` – JPA entity (symbol, name, exchange, currency).
- `src/main/java/com/example/markettracker/model/PriceSnapshot.java` – JPA entity (symbol, timestamp, open, high, low, close, volume).
- `src/main/java/com/example/markettracker/model/WatchlistItem.java` – JPA entity (symbol, addedAt).
- `src/main/java/com/example/markettracker/model/Alert.java` – JPA entity (symbol, thresholdPercent, direction, active, lastTriggered).
- `src/main/java/com/example/markettracker/repository/StockRepository.java`
- `src/main/java/com/example/markettracker/repository/PriceSnapshotRepository.java`
- `src/main/java/com/example/markettracker/repository/WatchlistRepository.java`
- `src/main/java/com/example/markettracker/repository/AlertRepository.java`
- `src/main/java/com/example/markettracker/service/WatchlistService.java` – add/remove/list logic, validation.
- `src/main/java/com/example/markettracker/service/PriceService.java` – fetch, store, calculate change.
- `src/main/java/com/example/markettracker/service/AlertService.java` – create/list, evaluate thresholds, trigger logging.
- `src/main/java/com/example/markettracker/scheduler/PriceRefreshScheduler.java` – `@Scheduled` methods for intra‑day and end‑of‑day refresh.
- `src/main/java/com/example/markettracker/api/WatchlistController.java`
- `src/main/java/com/example/markettracker/api/StockController.java`
- `src/main/java/com/example/markettracker/api/MarketMoverController.java`
- `src/main/java/com/example/markettracker/api/AlertController.java`
- `src/main/resources/templates/dashboard.html` – Thymeleaf page with Chart.js integration.
- `src/main/resources/static/js/dashboard.js` – JavaScript to call APIs and render charts.
- `src/main/resources/openapi.yaml` – generated OpenAPI spec (included in repo for CI checks).
- `src/test/java/com/example/markettracker/service/ChangeCalculationTest.java`
- `src/test/java/com/example/markettracker/service/AlertServiceTest.java`
- `src/test/java/com/example/markettracker/integration/MarketDataIntegrationTest.java` – WireMock server setup.

## Acceptance Criteria
- [ ] Adding a valid symbol via `POST /api/v1/watchlist` stores it and appears in `GET /api/v1/watchlist` with latest price and correct change.
- [ ] Invalid symbols return **400** with an explanatory JSON error.
- [ ] Percentage change equals `(close - previousClose) / previousClose * 100` (verified by unit test and API response).
- [ ] `GET /api/v1/stocks/{symbol}/history` returns daily closing snapshots for the supplied date range, ordered chronologically.
- [ ] `GET /api/v1/market/movers` returns up to 5 gainers and 5 losers sorted by percent change.
- [ ] An alert created with a 5 % threshold triggers exactly once per day when the price move exceeds the threshold; a log entry is produced.
- [ ] When the external provider is down, the API still returns the most recent stored snapshot with header `X-Data-Source: cache`.
- [ ] Dashboard at `/dashboard` displays the watchlist with green/red change indicators and a functional Chart.js line chart for each symbol’s last 30‑day history.
- [ ] OpenAPI spec matches the implemented endpoints and is present at `src/main/resources/openapi.yaml`.
- [ ] All unit and integration tests pass (`mvn verify`).

## Assumptions
- The external market data provider offers a **single‑symbol quote endpoint** returning open, high, low, close, volume, and previous close; we will use Alpha Vantage’s `TIME_SERIES_DAILY_ADJUSTED` as a reference implementation.
- Symbol validation is performed by attempting the first fetch; if the provider returns a 404‑style error, the symbol is considered invalid.
- Market hours are fixed to 09:00‑16:30 local server time; the schedule does not need to adjust for different exchanges (NZX/ASX/US) for this prototype.
- Alerts are delivered only via log entries; email integration is out of scope for the initial version.
- History retention is unlimited for the prototype (H2 file persists while the app runs); cleanup policies will be added later.
- Single‑user context: no authentication/authorization layer is required.
