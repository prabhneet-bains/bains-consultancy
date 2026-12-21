Developer ticket created by the PM agent for RES-13 (https://bains-consultancy.atlassian.net/browse/RES-13)
Technical specification (Confluence): https://bains-consultancy.atlassian.net/wiki/spaces/CS/pages/7077889/RES-13+Technical+Specification+-+Spring+Boot+endpoint+to+fetch+weather+forecast+from+external+API
Repository folder: res/spring-boot-endpoint-to-fetch-weather-forecast-fro
Technical specification
# Technical Specification: RES-13 – Spring Boot endpoint to fetch weather forecast  

## Objective  
Create a Spring Boot 3 service that exposes a single GET endpoint **/api/v1/weather/forecast**. The endpoint validates request parameters, calls an external weather provider, maps the provider’s response to an internal model, applies caching, resilience, and returns a clean JSON payload. Provide OpenAPI documentation, health‑check integration, and comprehensive tests.

## Deliverable Type  
code  

## Functional Requirements  

1. **Endpoint**  
   - `GET /api/v1/weather/forecast`  
   - Query parameters:  
     - `city` **or** (`lat` **and** `lon`) – required, exactly one of the two groups must be present.  
     - `days` – optional, integer ≥ 1 ≤ 7, default = 3.  
     - `units` – optional, values `metric` (default) or `imperial`.  

2. **Input Validation**  
   - Return **400** with standard error JSON if required parameters are missing or invalid (e.g., both city and coordinates supplied, days out of range, non‑numeric lat/lon).  

3. **External Provider Call**  
   - Use **OpenWeatherMap One Call API** (current free tier) as the provider.  
   - Build request URL using configured `provider.base-url` and `provider.api-key`.  
   - Pass location (`q` for city or `lat`/`lon`), `cnt` (days), and `units`.  
   - Do **not** log the API key.  

4. **Mapping**  
   - Map provider JSON to internal model `WeatherForecastResponse` containing:  
     - `location` (city name or “lat,lon”)  
     - `forecastDate` (ISO‑8601)  
     - `temperature` (double)  
     - `weatherDescription` (string)  
     - `humidity` (int)  
     - `windSpeed` (double)  
   - Only the fields above are exposed; all provider‑specific fields are omitted.  

5. **Caching**  
   - Cache successful responses keyed by a deterministic string: `city|lat,lon|days|units`.  
   - Cache duration configurable via `cache.ttl-minutes` (default = 20).  
   - Use **Caffeine** (in‑memory) cache.  

6. **Resilience**  
   - Configure **WebClient** with connect timeout = 3 s, read timeout = 5 s.  
   - Apply **Resilience4j**:  
     - Retry = 1 attempt on `IOException`/`5xx`.  
     - CircuitBreaker with default sliding window (20 calls, 50 % failure threshold, 60 s wait).  

7. **Error Handling**  
   - Provider returns 404 → translate to **404** with standard error body.  
   - Provider returns non‑2xx or malformed JSON → **502**.  
   - Provider timeout → **504**.  
   - All error responses share JSON schema: `{ code, message, timestamp, correlationId }`.  

8. **Logging**  
   - Log at INFO level: request correlationId, location query, provider response time, outcome (success/failure).  
   - Ensure API key is never written to logs.  

9. **Observability**  
   - Expose Spring Boot Actuator health endpoint.  
   - Add custom health indicator `WeatherProviderHealth` that performs a lightweight “ping” request to the provider (e.g., current weather for a fixed city) and reports `UP/DOWN`.  

10. **Documentation**  
    - Generate OpenAPI spec via **springdoc-openapi**; expose at `/v3/api-docs` and Swagger UI at `/swagger-ui.html`.  

11. **Testing**  
    - Unit tests for: request validation, mapping logic, cache key generation.  
    - Integration test using **WireMock** to stub the external provider, covering success, 404, timeout, and circuit‑breaker scenarios.  

## Technical Approach  

| Aspect | Choice |
|--------|--------|
| Language | Java 17 |
| Framework | Spring Boot 3 (starter webflux for WebClient, starter actuator, starter validation) |
| Build | Maven |
| HTTP client | `WebClient` (reactive, non‑blocking) |
| Resilience | Resilience4j (`retry`, `circuitbreaker`) |
| Caching | Caffeine (Spring Cache abstraction) |
| Configuration | `application.yml` (provider URL, API key, timeouts, cache TTL) – values externalised via Spring Cloud Config / environment variables |
| Validation | Bean Validation (`@Valid`, `@Pattern`, custom validator for mutually exclusive params) |
| Logging | SLF4J + Logback, MDC for `correlationId` |
| OpenAPI | springdoc-openapi‑ui |
| Tests | JUnit 5, Mockito, WireMock, SpringBootTest |

## Files To Produce  

- `src/main/java/com/example/weather/WeatherApplication.java` – Spring Boot entry point.  
- `src/main/java/com/example/weather/controller/WeatherController.java` – REST controller exposing the endpoint.  
- `src/main/java/com/example/weather/dto/WeatherForecastResponse.java` – Public response model.  
- `src/main/java/com/example/weather/dto/ErrorResponse.java` – Standard error payload.  
- `src/main/java/com/example/weather/service/WeatherService.java` – Service orchestrating validation, caching, provider call, mapping.  
- `src/main/java/com/example/weather/client/ExternalWeatherClient.java` – WebClient wrapper with Resilience4j annotations.  
- `src/main/java/com/example/weather/config/WeatherConfig.java` – Bean definitions (WebClient, cache manager, Resilience4j config).  
- `src/main/java/com/example/weather/health/WeatherProviderHealthIndicator.java` – Custom health check.  
- `src/main/resources/application.yml` – Default configuration (placeholders for `provider.api-key`).  
- `src/main/resources/openapi.yaml` – (optional) static OpenAPI snippet if needed.  
- `src/test/java/com/example/weather/WeatherControllerTest.java` – Integration test with WireMock.  
- `src/test/java/com/example/weather/service/WeatherServiceTest.java` – Unit tests.  
- `src/test/resources/wiremock/mappings/provider-success.json` – WireMock stub for successful provider response.  
- `src/test/resources/wiremock/mappings/provider-404.json` – WireMock stub for 404.  

## Acceptance Criteria  

- [ ] `GET /api/v1/weather/forecast?city=Auckland` returns **200** with correctly mapped JSON for default 3 days.  
- [ ] `GET /api/v1/weather/forecast?lat=-36.8485&lon=174.7633&days=5&units=imperial` returns **200** with 5‑day forecast in imperial units.  
- [ ] Request missing both city and coordinates returns **400** with standard error body.  
- [ ] `days` outside 1‑7 range returns **400**.  
- [ ] Provider timeout (simulated via WireMock delay) results in **504**.  
- [ ] Provider returns non‑2xx (e.g., 500) results in **502**.  
- [ ] Repeating the same request within the configured cache TTL does **not** trigger a new external call (verify via WireMock call count).  
- [ ] Log entries contain correlationId, location, response time, but never the API key.  
- [ ] OpenAPI spec is reachable at `/v3/api-docs` and Swagger UI at `/swagger-ui.html`.  
- [ ] Health endpoint `/actuator/health` reports `weatherProvider: UP` when the stubbed ping succeeds.  

## Assumptions  

1. **Provider** – OpenWeatherMap One Call API is selected; an API key is available via environment variable `WEATHER_PROVIDER_API_KEY`.  
2. **Security** – The endpoint is internal; no authentication is required for this MVP. Future work may add OAuth2 or API‑key guard.  
3. **Cache Store** – In‑memory Caffeine is sufficient; the service runs as a single instance.  
4. **Rate Limits** – Expected request volume stays well below provider free‑tier limits; circuit breaker will protect against bursts.  
5. **Deployment** – Application will be packaged as a Docker image; external configuration (API key, URLs) will be supplied at runtime.  
6. **Time zone** – All timestamps in responses are ISO‑8601 UTC.  
7. **Correlation ID** – Generated per request using a UUID and stored in MDC for logging.
