# Parking Garage Automation Framework — Enhancement Roadmap

This document records recommended future improvements for the Parking Garage Test Automation Framework. It is intentionally separate from the main `README.md`, which describes the framework as it exists today.

The recommendations are grouped by priority so they can be introduced incrementally without making the framework unnecessarily complex.

## Current foundation

The framework currently provides:

- Java 17 and Maven
- TestNG tests and groups
- REST Assured API automation
- Selenium WebDriver browser automation
- Page Object Model support
- Reusable API and UI lifecycle classes
- Reusable scenario fixtures
- Automatic test-data registration and cleanup
- Maven profiles for API and UI execution
- Environment-based configuration
- Requirement-to-test traceability

This is a good foundation for functional end-to-end testing. The following enhancements would improve correctness, diagnostics, scalability, reporting, and maintainability.

## Recommended implementation order

1. Add Maven Wrapper.
2. Align the framework with the real API and UI contract.
3. Introduce typed API request and response models.
4. Split the API client by business domain.
5. Add TestNG listeners and automatic failure evidence.
6. Add Allure reporting.
7. Add contract, validation, and negative test coverage.
8. Add concurrency coverage.
9. Add CI and container-based execution.
10. Make the framework safe for parallel execution.

## Phase 1 — Developer experience and contract alignment

### 1. Add Maven Wrapper

Add and commit:

```text
mvnw
mvnw.cmd
.mvn/wrapper/
```

This allows contributors and CI workers to use a consistent Maven version without installing Maven globally.

Expected commands:

```bash
./mvnw test
./mvnw test -Papi-test
./mvnw test -Pui-test
```

Benefits:

- Consistent Maven version across machines
- Simpler project onboarding
- Easier CI configuration
- Fewer IDE configuration problems

### 2. Replace assumptions with the actual application contract

The current test contract is based on interpretations of the source requirements. Before treating the suite as authoritative, align it with:

- The application OpenAPI or Swagger specification
- Implemented endpoint paths
- Actual request and response payloads
- Actual validation rules
- Actual HTTP status codes
- Actual timestamp format
- Actual UI routes
- Stable UI automation selectors

Update the following files during alignment:

- `api/client/GarageApiClient.java`
- Classes under `api/model`
- Page objects under `ui/pages`
- API and UI assertions
- `REQUIREMENTS_TRACEABILITY.md`

The traceability document should remain the authoritative description of the contract tested by the framework.

### 3. Add startup health checks

Before executing a suite, verify that required services are reachable.

Suggested checks:

- API health endpoint returns a successful status
- UI base URL is reachable
- Database migrations have completed
- Required seed or reference data exists

A failed health check should stop the suite with a clear message instead of allowing every test to fail with connection errors.

## Phase 2 — Typed API architecture

### 4. Introduce typed request and response models

Replace generic `Map<String, ?>` request bodies and repeated JSON-path field names with Java records or classes.

Suggested request models:

- `CreateFloorRequest`
- `UpdateFloorRequest`
- `CreateBayRequest`
- `UpdateBayRequest`
- `CreateSpotRequest`
- `UpdateSpotStatusRequest`
- `CheckInRequest`

Suggested response models:

- `FloorResponse`
- `BayResponse`
- `ParkingSpotResponse`
- `CarAssignmentResponse`
- `ApiErrorResponse`

Example:

```java
public record CheckInRequest(String licensePlate, String spotId) {
}

public record CarAssignmentResponse(
        String licensePlate,
        String assignedSpotId,
        OffsetDateTime checkInTimestamp,
        OffsetDateTime checkOutTimestamp
) {
}
```

REST Assured can serialize request records and deserialize responses:

```java
CarAssignmentResponse assignment = apiClient.checkIn(request)
        .then()
        .statusCode(201)
        .extract()
        .as(CarAssignmentResponse.class);
```

Benefits:

- Compile-time field checking
- Easier refactoring
- More readable assertions
- Less repeated JSON-path code
- Clearer API contract representation

### 5. Split the API client by domain

`GarageApiClient` will grow as additional functionality is added. Split it into focused clients:

```text
api/client/
├── FloorApiClient.java
├── BayApiClient.java
├── SpotApiClient.java
├── CarApiClient.java
└── ParkingGarageApi.java
```

Responsibilities:

- `FloorApiClient`: floor endpoints
- `BayApiClient`: bay endpoints
- `SpotApiClient`: spot endpoints
- `CarApiClient`: car assignment endpoints
- `ParkingGarageApi`: optional facade providing access to all clients

Keep shared request configuration in a reusable API client base or request-specification factory.

### 6. Add reusable API specifications

Introduce reusable REST Assured specifications for:

- Base URI and base path
- JSON content type
- Common headers
- Correlation IDs
- Authentication when it is introduced
- Request and response logging
- Standard response-time expectations

This prevents different clients from configuring HTTP behavior differently.

## Phase 3 — Better assertions and contract validation

### 7. Expand domain-specific assertions

Introduce focused assertion helpers such as:

- `FloorAssertions`
- `BayAssertions`
- `SpotAssertions`
- `CarAssignmentAssertions`
- `ApiErrorAssertions`

Examples of reusable checks:

- Required fields are present
- IDs match the created resource
- Status transitions are correct
- Timestamps are present and ordered correctly
- Error responses contain a code and meaningful message

Do not hide important business assertions inside fixtures or clients. Test classes should still clearly show what behavior they verify.

### 8. Add JSON schema validation

Validate successful and error responses against committed JSON schemas.

Suggested structure:

```text
src/test/resources/
└── schemas/
    ├── floor-response.schema.json
    ├── bay-response.schema.json
    ├── parking-spot-response.schema.json
    ├── car-assignment-response.schema.json
    └── api-error-response.schema.json
```

Schema validation can identify missing fields, unexpected types, or incompatible API changes earlier than individual field assertions.

### 9. Add OpenAPI contract validation

If the application publishes an OpenAPI specification, validate requests and responses against it.

Possible checks:

- Endpoint exists in the specification
- HTTP method is correct
- Request matches the documented schema
- Response status is documented
- Response body matches the documented schema

This should complement business assertions rather than replace them.

## Phase 4 — Failure diagnostics and reporting

### 10. Add TestNG listeners

Implement TestNG listeners for centralized execution behavior.

Suggested listeners:

- `TestExecutionListener`
- `ScreenshotListener`
- `SuiteLifecycleListener`
- `RetryAnalyzer` only for explicitly approved infrastructure failures

On UI failure, automatically capture:

- Screenshot
- Current URL
- Page title
- Page source
- Browser name and version
- Test method and parameters
- Execution timestamp

On API failure, capture:

- HTTP method and URL
- Request headers and body
- Response status, headers, and body
- Correlation or trace ID
- Response time

Store evidence in a predictable location such as:

```text
target/test-evidence/<suite>/<test-method>/
```

### 11. Add Allure reporting

Allure can provide:

- Test steps
- API request and response attachments
- UI screenshots
- Environment information
- Historical trends
- Categories for product defects and automation defects
- Links to requirement and test-case identifiers

Recommended metadata:

- Requirement ID
- Feature
- Story
- Severity
- Owner
- Environment
- Browser

Keep the default Surefire and TestNG XML reports for CI compatibility even if Allure is introduced.

### 12. Add structured logging

Introduce a logging implementation only when there is a defined need and logging standard.

Useful log fields include:

- Test name
- Thread ID
- Environment
- Correlation ID
- HTTP operation
- Resource identifiers
- Cleanup action

Avoid logging secrets, credentials, tokens, or sensitive vehicle information.

## Phase 5 — Additional API coverage

### 13. Floor and bay validation scenarios

Add coverage for:

- Blank floor name
- Duplicate floor name, if uniqueness is required
- Unknown floor retrieval
- Unknown floor update
- Unknown floor deletion
- Creating a bay under an unknown floor
- Blank bay name
- Unknown bay retrieval
- Unknown bay update
- Unknown bay deletion
- Deleting a floor containing bays
- Deleting a bay containing spots

Expected behavior must be agreed with the product team before assertions are added.

### 14. Parking spot validation scenarios

Add coverage for:

- Missing spot ID
- Blank spot ID
- Duplicate spot ID
- Missing floor ID
- Missing bay ID
- Bay does not belong to the supplied floor
- Missing spot number
- Duplicate spot number within the same bay
- Invalid status value
- Unknown spot retrieval
- Unknown spot update
- Unknown spot deletion
- Deleting an occupied spot
- Case-sensitivity rules for spot identifiers

### 15. Car tracking validation scenarios

Add coverage for:

- Missing license plate
- Blank license plate
- Malformed license plate
- License plate case-sensitivity
- Unknown requested spot
- Check-in to an occupied spot
- Check-in when the garage is full
- Duplicate active check-in
- Checkout of an unknown car
- Checkout of a car that is not currently checked in
- Repeated checkout
- Checking the same car in again after checkout
- Car history after multiple visits
- Assigned spot and car record consistency

### 16. Timestamp validation

Validate more than the presence of timestamps:

- Timestamp is valid ISO-8601
- Check-in timestamp is not in the future beyond an agreed tolerance
- Checkout timestamp is after or equal to check-in
- Checkout timestamp is absent before checkout
- Server timezone behavior matches the contract
- Precision is consistent

### 17. Error response validation

Define a standard error response contract, for example:

```json
{
  "code": "SPOT_OCCUPIED",
  "message": "Parking spot A-101 is already occupied",
  "timestamp": "2026-12-29T10:30:00Z",
  "traceId": "..."
}
```

Validate both the HTTP status and the business error code. Avoid relying only on free-form message text.

### 18. Response metadata and protocol checks

Add reusable checks for:

- `Content-Type: application/json`
- Character encoding
- Cache-control behavior where relevant
- Correlation headers
- Location header after resource creation, if used
- Reasonable response times with an agreed threshold

Response-time assertions should use environment-appropriate thresholds and should not replace performance testing.

## Phase 6 — Additional UI coverage

### 19. Form validation scenarios

Add UI coverage for:

- Empty license plate
- Invalid license plate format
- No selected spot
- Attempt to select an occupied spot
- Check-in when no spots are available
- Duplicate check-in

Verify both the visible error and the absence of unintended API state changes.

### 20. API error presentation

Simulate or trigger server errors and verify that the UI:

- Shows a meaningful error message
- Does not display stale success state
- Does not leave buttons permanently disabled
- Allows a safe retry where appropriate
- Does not expose internal stack traces

### 21. UI state and persistence scenarios

Add coverage for:

- Refresh after check-in
- Refresh after checkout
- State loaded from the API on initial page load
- Available filter retained or reset according to requirements
- Multiple floors and bays displayed correctly
- Empty garage state
- Large spot list behavior

### 22. Cross-browser coverage

Run critical UI workflows in:

- Chrome
- Firefox

Add Edge only if it is supported by the application requirements.

Avoid duplicating the entire suite per browser without considering runtime. A smaller critical-path cross-browser suite is often sufficient.

### 23. Accessibility checks

Consider automated accessibility checks for:

- Keyboard navigation
- Visible focus state
- Form labels
- Button names
- Color contrast
- Table semantics
- Error-message association
- Screen-reader-friendly status updates

Automated accessibility testing should be supplemented by manual testing.

### 24. Responsive behavior

If the UI supports different screen sizes, add viewport profiles for:

- Desktop
- Tablet
- Mobile

Test only supported breakpoints defined by the product team.

## Phase 7 — Concurrency and consistency

### 25. Concurrent allocation scenarios

The most important concurrency scenario is two cars attempting to take the same final available spot.

Verify that:

- Only one request succeeds
- One request receives the defined conflict response
- The spot is occupied once
- Only one active car assignment references the spot
- No partial or duplicate records are created

Additional concurrency scenarios:

- Two checkout requests for the same car
- Manual status update during check-in
- Spot deletion during check-in
- Multiple cars requesting automatic assignment

These tests require careful coordination and should be separated from normal functional execution when they can affect shared environments.

### 26. Database consistency verification

If database access is explicitly permitted for test verification, add a separate repository layer for read-only checks. Do not mix database operations into page objects or API clients.

Prefer black-box API verification unless the requirement specifically needs database-level validation.

## Phase 8 — Parallel execution

### 27. Make framework state thread-safe

Do not enable TestNG parallel methods with the current mutable base-class fields.

Before parallel execution:

- Store WebDriver per thread using `ThreadLocal<WebDriver>` or an equivalent scoped driver manager.
- Give each test method an isolated API client.
- Give each test method an isolated fixture and data registry.
- Ensure report attachments use unique paths.
- Ensure test data remains unique.
- Confirm cleanup cannot remove another test's data.
- Confirm the application supports concurrent writes.

### 28. Configure controlled TestNG parallelism

Introduce parallel execution gradually:

1. Start with parallel test classes.
2. Validate cleanup and reporting.
3. Add a low thread count.
4. Measure application stability and suite duration.
5. Consider parallel methods only after every shared state concern is resolved.

Parallel execution should be configurable so constrained environments can run sequentially.

## Phase 9 — Configuration and environment management

### 29. Add environment-specific configuration files

Support named environments such as:

```text
src/test/resources/config/
├── local.properties
├── qa.properties
└── staging.properties
```

Continue allowing system properties and environment variables to override file values.

Do not commit credentials or secrets to these files.

### 30. Validate configuration before execution

Fail early with descriptive errors when:

- API URL is malformed
- UI URL is malformed
- Unsupported browser is selected
- Timeout is not a positive integer
- Required environment value is missing

Print the non-sensitive effective configuration at suite startup.

### 31. Add secret-management support when authentication is introduced

Read secrets from:

- CI secret stores
- Environment variables
- Organization-approved secret managers

Never place tokens, passwords, or credentials in source code, properties committed to Git, reports, screenshots, or request logs.

## Phase 10 — Build quality and dependency safety

### 32. Add formatting enforcement

Add Spotless or an equivalent formatter to keep Java and Maven formatting consistent.

Suggested CI rule:

```bash
./mvnw spotless:check
```

### 33. Add static analysis

Consider:

- Checkstyle for style rules
- PMD for common code problems
- SpotBugs for bytecode analysis

Start with a small, agreed rule set. Avoid enabling hundreds of rules and suppressing most of them.

### 34. Add dependency vulnerability scanning

Use an organization-approved tool such as:

- OWASP Dependency-Check
- Dependabot
- Renovate
- Snyk

Review upgrades rather than automatically accepting major-version changes.

### 35. Add dependency update management

Automate dependency-update pull requests while retaining pinned versions in `pom.xml`. Validate every upgrade with framework compilation and representative test execution.

## Phase 11 — CI and container execution

### 36. Add a CI pipeline

A recommended pipeline should:

1. Check out the application and automation projects.
2. Install Java 17.
3. Use Maven Wrapper.
4. Compile the framework.
5. Run formatting and static analysis.
6. Start the API and UI.
7. Wait for health checks.
8. Run API tests.
9. Run headless UI tests.
10. Publish Surefire, TestNG, Allure, screenshots, and logs.
11. Stop services and clean the environment.

Suggested stages:

```text
compile -> quality -> start-sut -> api-tests -> ui-tests -> publish-reports -> cleanup
```

### 37. Add Docker support

Containerization can provide repeatable versions of:

- The API
- The UI
- The database
- Browsers or Selenium Grid
- The automation runner

A Docker Compose environment can allow contributors and CI to start the complete test environment with one command.

### 38. Add remote browser support

If execution moves to Selenium Grid or a cloud browser provider, add configuration for:

- Remote WebDriver URL
- Browser version
- Platform
- Screen resolution
- Video recording
- Session name

Keep local WebDriver execution as the simplest default when possible.

## Phase 12 — Test-data lifecycle improvements

### 39. Verify cleanup results

The current cleanup is best-effort. Improve it by:

- Recording cleanup status codes
- Reporting resources that could not be removed
- Distinguishing an already-removed resource from a real cleanup failure
- Attaching cleanup results to the test report
- Optionally failing a dedicated environment-cleanliness check

Do not allow a cleanup error to hide the original test failure.

### 40. Add suite-level orphan cleanup

Use a consistent automation-data prefix and optionally provide a safe cleanup utility for old test data.

Safety requirements:

- Delete only data created by automation.
- Require an explicit environment.
- Never run broad deletion against production.
- Support dry-run mode.
- Log every resource selected for deletion.

### 41. Add data builders for complex scenarios

If request models become larger, add builders or fixture methods for meaningful scenario variations instead of constructing long objects inside tests.

Keep defaults valid and require tests to specify only values relevant to the scenario.

## Retry policy

Do not automatically retry failed business assertions. Retrying can hide real defects and make results misleading.

Retries may be considered only for narrowly identified infrastructure failures, such as:

- Temporary remote-browser session creation failure
- Known transient network gateway response
- Test-environment startup race

Any retry should:

- Be limited to a small count
- Be reported visibly
- Record the original failure
- Be disabled for functional assertion failures

## Cucumber and BDD guidance

Do not add Cucumber only to make tests appear more readable. The current TestNG tests can already express business behavior clearly.

Consider Cucumber only when:

- Non-technical stakeholders actively review or author scenarios
- Gherkin is an established organizational standard
- Feature files are used as shared executable specifications

Otherwise it adds another abstraction layer, additional maintenance, and duplicated step definitions without improving coverage.

## Security evolution

The source requirements do not require authentication, but a production-facing internal API would eventually need coverage for:

- Authentication
- Role-based authorization
- Invalid and expired tokens
- Least-privilege access
- Input validation
- Rate limiting
- Audit logging
- Sensitive-data handling
- CORS and security headers

Security testing should be based on an approved security design and should not place real credentials in the automation repository.

## Performance and load testing

REST Assured functional tests are not a replacement for load testing.

Use a dedicated tool such as Gatling, k6, or JMeter when measurable performance requirements exist.

Potential performance scenarios:

- Listing a large garage
- High-rate car check-in
- High-rate checkout
- Concurrent automatic spot allocation
- Peak dashboard refresh traffic

Define service-level objectives before creating performance assertions.

## Prioritization matrix

| Enhancement | Value | Effort | Recommended priority |
| --- | --- | --- | --- |
| Align actual contract | Very high | Medium | Immediate |
| Maven Wrapper | High | Low | Immediate |
| Typed API models | High | Medium | High |
| Split API clients | High | Medium | High |
| Failure listener and screenshots | High | Medium | High |
| Negative API coverage | High | Medium | High |
| Allure reporting | Medium-high | Medium | High |
| Schema/OpenAPI validation | High | Medium | High |
| CI pipeline | Very high | Medium-high | High |
| Configuration validation | Medium-high | Low-medium | High |
| Parallel execution | Medium | High | Later |
| Concurrency tests | High | High | Later, after stable environment |
| Docker environment | High | High | Later |
| Accessibility coverage | Medium-high | Medium | Based on UI requirements |
| Cucumber | Low without stakeholder need | High | Not currently recommended |
| Automatic assertion retries | Negative risk | Medium | Not recommended |

## Definition of done for an enhancement

An enhancement should be considered complete only when:

- The implementation is reviewed.
- Existing tests still compile and run.
- New behavior has automated coverage where appropriate.
- Configuration and commands are documented.
- Failure behavior is understandable.
- Reports contain useful evidence.
- Test data is isolated and cleaned up.
- `README.md` reflects current usage.
- `REQUIREMENTS_TRACEABILITY.md` reflects changed coverage or assumptions.
- CI execution is updated if required.

## Final recommendation

The most valuable next work is not adding more tools. It is replacing the assumed test contract with the real application contract, adding typed models, improving failure evidence, and expanding negative and concurrency coverage.

Introduce additional libraries only when they solve a demonstrated problem. Keeping the framework understandable is more valuable than maximizing the number of technologies it contains.
