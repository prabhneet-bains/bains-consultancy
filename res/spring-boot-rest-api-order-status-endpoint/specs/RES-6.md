Developer ticket created by the PM agent for RES-5 (https://bains-consultancy.atlassian.net/browse/RES-5)
Technical specification (Confluence): https://bains-consultancy.atlassian.net/wiki/spaces/CS/pages/6782977/RES-5+Technical+Specification+-+Spring+Boot+REST+API+order+status+endpoint
Repository folder: res/spring-boot-rest-api-order-status-endpoint
Technical specification
# Technical Specification: RES-5 – Spring Boot REST API: order status endpoint  

## Objective  
Implement a Spring Boot 3.x REST API that provides a read‑only endpoint to retrieve the current status of an order. The API must include proper error handling, security, OpenAPI documentation, and automated tests.

## Deliverable Type  
code  

## Functional Requirements  

1. **GET order status** – `GET /api/v1/orders/{orderId}/status` returns the current status of the order identified by `orderId`.  
2. **Response payload** – JSON object containing:  
   * `orderId` (string)  
   * `status` (enum) – one of `CREATED`, `CONFIRMED`, `PROCESSING`, `SHIPPED`, `DELIVERED`, `CANCELLED`  
   * `lastUpdated` (ISO‑8601 timestamp, e.g. `2026-12-20T14:35:00Z`)  
3. **Successful response** – HTTP 200 with `Content‑Type: application/json`.  
4. **Not‑found handling** – If `orderId` does not exist, return HTTP 404 with a standard error body (`timestamp`, `status`, `error`, `message`, `path`).  
5. **Invalid input handling** – If `orderId` is malformed (not a UUID), return HTTP 400 with the same error body format.  
6. **Authentication** – Endpoint is protected by an API‑key scheme: request must contain header `X-API-KEY` with a pre‑shared secret (`test-api-key`). Missing or invalid key returns HTTP 401.  
7. **Global error handling** – A `@ControllerAdvice` component formats all error responses consistently (as described in #4‑#5).  
8. **OpenAPI documentation** – Generated via `springdoc-openapi` and exposed at `/v3/api-docs` and Swagger UI at `/swagger-ui.html`. Documentation must reflect the endpoint, request/response models, and possible error responses.  
9. **Observability** – Enable Spring Boot Actuator (`/actuator/health`, `/actuator/metrics`). Add structured logging that includes a correlation ID (`X-Correlation-ID` header, generated if absent).  
10. **Testing** – Provide unit tests for the controller/service and integration tests (using `@SpringBootTest` + `TestRestTemplate`) covering:  
    * Successful lookup (200)  
    * Unknown order (404)  
    * Malformed UUID (400)  
    * Missing/invalid API key (401)  

## Technical Approach  

| Aspect | Choice |
|--------|--------|
| Language | Java 17 |
| Framework | Spring Boot 3.x (spring-boot-starter-web, spring-boot-starter-security, spring-boot-starter-actuator) |
| OpenAPI | springdoc-openapi‑ui |
| Build tool | Maven (provided by parent repo) |
| Data source | In‑memory `ConcurrentHashMap<UUID, OrderStatus>` populated with a few sample records at startup (placeholder for real DB). |
| Security | Spring Security filter that validates `X-API-KEY` against a configurable value (`application.yml`). |
| Logging | Logback with JSON layout (via `logstash-logback-encoder`), correlation ID added via a servlet filter. |
| Testing | JUnit 5, Spring Boot Test, AssertJ, MockMvc for unit tests, TestRestTemplate for integration tests. |
| Project structure | Standard Maven layout under `src/main/java/com/bains/res/api` and `src/test/java/com/bains/res/api`. |

## Files To Produce  

- `src/main/java/com/bains/res/api/OrderStatusApplication.java` – Spring Boot entry point.  
- `src/main/java/com/bains/res/api/config/SecurityConfig.java` – API‑key security configuration.  
- `src/main/java/com/bains/res/api/config/OpenApiConfig.java` – Customizes OpenAPI info.  
- `src/main/java/com/bains/res/api/config/CorrelationIdFilter.java` – Servlet filter that adds/propagates `X-Correlation-ID`.  
- `src/main/java/com/bains/res/api/controller/OrderStatusController.java` – REST controller exposing the endpoint.  
- `src/main/java/com/bains/res/api/service/OrderStatusService.java` – Service layer that fetches status from the repository.  
- `src/main/java/com/bains/res/api/repository/OrderStatusRepository.java` – In‑memory repository with sample data.  
- `src/main/java/com/bains/res/api/model/OrderStatusDto.java` – DTO for successful response.  
- `src/main/java/com/bains/res/api/model/OrderStatusEnum.java` – Enum of allowed status values.  
- `src/main/java/com/bains/res/api/exception/GlobalExceptionHandler.java` – `@ControllerAdvice` for consistent error bodies.  
- `src/main/java/com/bains/res/api/exception/OrderNotFoundException.java` – Custom 404 exception.  
- `src/main/resources/application.yml` – Configuration (API key, server port, actuator exposure).  
- `src/test/java/com/bains/res/api/controller/OrderStatusControllerTest.java` – Unit tests with MockMvc.  
- `src/test/java/com/bains/res/api/integration/OrderStatusIntegrationTest.java` – End‑to‑end integration tests.  

## Acceptance Criteria  

- [ ] `GET /api/v1/orders/{orderId}/status` with a valid UUID that exists returns **200** and a JSON payload matching `OrderStatusDto`.  
- [ ] Request with a UUID that does **not** exist returns **404** with the standard error body.  
- [ ] Request with a malformed `orderId` (e.g., `abc-123`) returns **400** with the standard error body.  
- [ ] Request missing `X-API-KEY` or with an incorrect key returns **401**.  
- [ ] All responses have `Content-Type: application/json`.  
- [ ] OpenAPI spec is reachable at `/v3/api-docs` and Swagger UI at `/swagger-ui.html`; the spec accurately describes the endpoint, models, and possible responses.  
- [ ] Actuator endpoints `/actuator/health` and `/actuator/metrics` are enabled.  
- [ ] Logs for each request contain a `correlationId` field (generated if the client did not supply `X-Correlation-ID`).  
- [ ] Unit tests achieve ≥ 80 % line coverage for controller and service classes.  
- [ ] Integration tests pass for all success and error scenarios.  

## Assumptions  

1. **Order ID format** – UUID string (standard 36‑character representation). This satisfies the “malformed” check requirement.  
2. **Data source** – Since the Confluence page leaves the source open, an in‑memory map is used as a stub. It can be replaced later with a JPA repository or external service without changing the API contract.  
3. **Status values** – The list provided in the ticket (`CREATED`, `CONFIRMED`, `PROCESSING`, `SHIPPED`, `DELIVERED`, `CANCELLED`) is accepted as final.  
4. **Authentication method** – API‑key is chosen as the simplest secure option; the key is stored in `application.yml` and can be swapped for OAuth2/JWT later.  
5. **Error body format** – A generic structure (`timestamp`, `status`, `error`, `message`, `path`) is used for all error responses, matching typical Spring Boot `ErrorAttributes`.  
6. **Correlation ID** – If the client does not send `X-Correlation-ID`, the filter generates a UUID and adds it to the MDC for logging.  
7. **Performance target** – Not enforced in code; the in‑memory repository easily meets the < 300 ms p95 requirement.  
8. **Swagger UI exposure** – Configured to be enabled for all profiles; production environments can disable it via a profile flag (outside the current scope).
