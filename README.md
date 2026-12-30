<<<<<<< HEAD
# Parking Garage Test Automation Framework

This repository contains a Java 17 black-box test automation framework for the Parking Garage Management System described in `Building-project.pdf`.

The framework tests:

- Garage floors and bays
- Parking spot creation, uniqueness, status, and availability
- Car check-in and automatic or explicit spot assignment
- Car checkout and spot release
- Check-in and checkout timestamps
- The browser workflow for viewing spots, filtering availability, checking in, and checking out

The framework does **not** implement or start the Parking Garage application. The API and UI must be running separately before the end-to-end suites are executed.

The complete mapping between requirements, tests, assumed routes, JSON fields, status codes, and UI selectors is documented in [REQUIREMENTS_TRACEABILITY.md](REQUIREMENTS_TRACEABILITY.md).

Planned improvements and future framework ideas are maintained separately in [README_ENHANCEMENTS.md](README_ENHANCEMENTS.md).

## Technology stack

| Technology | Purpose | Version |
| --- | --- | --- |
| Java | Framework implementation | 17 |
| Maven | Dependency management and test execution | 3.9+ recommended |
| TestNG | Test lifecycle, test annotations, assertions, and groups | 7.11.0 |
| REST Assured | HTTP requests, JSON extraction, and API assertions | 7.0.1 |
| Selenium WebDriver | Browser automation | 4.55.0 |
| Maven Surefire | TestNG discovery and execution | 3.5.4 |

JUnit and JUnit Jupiter are not used in this project.

## How the framework works

Every test follows the same high-level flow:

1. TestNG calls the appropriate reusable setup method.
2. The framework creates an API client using the configured API base URL.
3. API tests create the floor, bay, spot, and car data required for their scenario.
4. UI tests create data through the API and then start a browser.
5. The test performs business actions through the API client or page object.
6. TestNG and REST Assured assertions verify the result.
7. The browser is closed after a UI scenario.
8. Test data is removed in dependency order: cars, spots, bays, and floors.

Each test uses generated identifiers so tests do not depend on data created by another test.

## Framework architecture

The framework has two execution paths. API tests call the Parking Garage API directly. UI tests
use the same API support for test-data setup and verification, then exercise the application through
Selenium page objects. The Parking Garage API and UI are external systems and must be started
separately.

```mermaid
flowchart TD
    Run["Maven profile<br/>api-test or ui-test"] --> Runner["Surefire + TestNG<br/>select test group"]

    Runner --> ApiTests["API test classes"]
    Runner --> UiTests["UI test classes"]

    ApiTests --> ApiSupport["ApiTestSupport<br/>shared setup and cleanup"]
    UiTests --> UiSupport["UiTestSupport<br/>browser lifecycle"]
    UiSupport --> ApiSupport

    ApiSupport --> Config["TestConfig<br/>properties, environment, defaults"]
    ApiSupport --> Fixture["GarageFixture<br/>unique test data"]
    ApiSupport --> Client["GarageApiClient<br/>REST operations"]
    Fixture --> Registry["TestDataRegistry<br/>tracks created resources"]
    Fixture --> Client

    UiSupport --> Driver["WebDriverFactory<br/>Chrome or Firefox"]
    Driver --> Page["GarageDashboardPage<br/>business-level UI actions"]
    Page --> Browser["Browser"]

    Client --> Api["Running Parking Garage API"]
    Browser --> Ui["Running Parking Garage UI"]
    Ui --> Api

    Registry -. "AfterMethod cleanup:<br/>cars → spots → bays → floors" .-> Client
```

### Execution flow

1. Maven activates either the `api-test` or `ui-test` profile.
2. Surefire asks TestNG to execute the matching `api` or `ui` group.
3. `ApiTestSupport` creates the API client, fixture, and cleanup registry before each test.
4. API tests perform requests through `GarageApiClient`; UI tests additionally create a browser and
   use `GarageDashboardPage`.
5. Assertions verify the API responses or the UI state.
6. TestNG closes the browser when applicable and removes registered data in dependency-safe order.

## Project structure

```text
Practice-Project/
├── pom.xml
├── README.md
├── REQUIREMENTS_TRACEABILITY.md
└── src/
    └── test/
        └── java/
            └── com/practice/automation/
                ├── api/
                │   ├── assertions/
                │   │   └── SpotAssertions.java
                │   ├── client/
                │   │   └── GarageApiClient.java
                │   └── model/
                │       ├── GarageLayout.java
                │       ├── ParkingScenario.java
                │       └── SpotStatus.java
                ├── config/
                │   └── TestConfig.java
                ├── support/
                │   ├── ApiTestSupport.java
                │   ├── GarageFixture.java
                │   ├── TestDataRegistry.java
                │   └── UiTestSupport.java
                ├── tests/
                │   ├── api/
                │   │   ├── CarTrackingApiTest.java
                │   │   └── GarageLayoutApiTest.java
                │   └── ui/
                │       └── ParkingGarageUiTest.java
                └── ui/
                    ├── driver/
                    │   └── WebDriverFactory.java
                    └── pages/
                        ├── BasePage.java
                        └── GarageDashboardPage.java
```

### Root files

#### `pom.xml`

The Maven project definition contains:

- Java 17 compiler configuration
- TestNG, Selenium, and REST Assured dependencies
- Maven Surefire configuration
- The `api-test` Maven profile
- The `ui-test` Maven profile
- TestNG group selection

All tests belong to the `e2e` group. Surefire excludes that group during a plain `mvn test`, preventing accidental calls to an application that may not be running.

#### `REQUIREMENTS_TRACEABILITY.md`

This document is the framework's test contract. It contains:

- Requirement-to-test traceability
- Assumed REST endpoints
- Assumed request and response fields
- Assumed HTTP status codes
- Assumed UI `data-testid` selectors
- Functional boundaries and assumptions

Update this document whenever the application contract or requirements change.

### API layer

#### `api/client/GarageApiClient.java`

This is the only class that should contain REST endpoint paths and low-level HTTP mechanics. It provides reusable methods for:

- Creating, reading, updating, and deleting floors
- Creating, reading, updating, and deleting bays
- Creating, reading, listing, filtering, updating, and deleting spots
- Checking cars in and out
- Retrieving car assignment records

If an endpoint path or payload changes, update this client instead of changing every test.

#### `api/model`

The model package contains small typed domain objects:

- `GarageLayout` keeps a related floor ID and bay ID together.
- `ParkingScenario` keeps a spot ID and license plate together.
- `SpotStatus` defines `AVAILABLE` and `OCCUPIED` and converts them to the lowercase API values.

These types reduce duplicated strings and prevent unrelated values from being passed around independently.

#### `api/assertions/SpotAssertions.java`

Contains reusable assertions for spot collections:

- Verify that a spot with a specific status exists
- Verify that a spot does not exist in a response
- Verify that every returned spot has the expected status

Domain-specific repeated assertions should be added here instead of copied between tests.

### Configuration layer

#### `config/TestConfig.java`

Reads configuration using this precedence:

1. Java system property supplied with `-D`
2. Environment variable
3. Framework default

For example, `-Dapi.baseUrl=http://test-host:8080` takes precedence over `API_BASE_URL`.

### Reusable support layer

#### `support/ApiTestSupport.java`

The base class for API tests. Its TestNG lifecycle methods:

- Create `GarageApiClient` before every test method
- Create a data registry and reusable fixture before every test method
- Clean up registered test data after every test method

API tests inherit `apiClient` and `fixture` from this class.

#### `support/UiTestSupport.java`

The base class for UI tests. It extends `ApiTestSupport`, so UI scenarios can use the API for setup and verification. It also:

- Creates a browser before every UI test method
- Sets browser timeouts
- Closes the browser after every UI test method

Because it inherits API support, UI tests do not duplicate API setup or cleanup logic.

#### `support/GarageFixture.java`

Creates valid reusable test arrangements, including:

- A floor and bay layout
- A parking spot inside a layout
- A unique license plate
- A complete parking scenario

Every created resource is automatically registered for cleanup.

#### `support/TestDataRegistry.java`

Tracks resources created by a test and performs best-effort cleanup in reverse dependency order:

1. Check out tracked cars
2. Return tracked spots to available and delete them
3. Delete bays
4. Delete floors

Cleanup errors are logged without hiding the original test failure.

### UI layer

#### `ui/driver/WebDriverFactory.java`

Creates Chrome or Firefox based on configuration. It also applies headless and window-size settings.

Selenium Manager resolves a compatible browser driver, so ChromeDriver or GeckoDriver normally does not need to be installed manually.

#### `ui/pages/BasePage.java`

Contains common Selenium operations used by page objects:

- Wait for visibility
- Wait for clickability
- Click an element
- Read element text
- Find multiple elements
- Wait for a custom condition

New page objects should extend `BasePage` rather than duplicating WebDriver wait logic.

#### `ui/pages/GarageDashboardPage.java`

Represents the parking garage dashboard and exposes business-level actions:

- Open the dashboard
- Check in a car
- Check out a car
- Enable the available-only filter
- Read a spot status
- Check whether a spot is displayed
- Read all displayed spot statuses

The test class does not need to know the underlying CSS selectors.

### Test layer

#### `tests/api/GarageLayoutApiTest.java`

Tests:

- Floor and bay management
- Required parking spot fields
- Default spot availability
- Listing all spots
- Filtering available spots
- Changing spot status in both directions
- Rejecting duplicate spot identifiers

#### `tests/api/CarTrackingApiTest.java`

Tests:

- Checking a car into a selected available spot
- Automatically assigning an available spot
- Recording check-in timestamps
- Checking a car out
- Recording checkout timestamps
- Returning the spot to available
- Rejecting assignment to an occupied spot
- Rejecting check-in when the garage is full
- Rejecting a duplicate active check-in

#### `tests/ui/ParkingGarageUiTest.java`

Tests complete browser-to-API workflows:

- Check in and check out a car through the dashboard
- Verify persisted state through the API
- Filter the UI to show only available spots
- Verify that occupied spots are hidden

## Prerequisites

Install or provide the following before running the framework:

1. Java 17 or newer
2. Maven 3.9 or newer
3. Chrome or Firefox for UI execution
4. A running Parking Garage API
5. A running Parking Garage UI for browser tests

Verify Java:

```bash
java -version
javac -version
```

Verify Maven:

```bash
mvn -version
```

The output should show Java 17 or newer and Maven 3.9 or newer.

This repository currently does not contain a Maven wrapper. If `mvn` is not found, install Maven or configure the IDE to use its bundled Maven installation.

## Initial project setup

### 1. Open the project

Open the repository root containing `pom.xml`. Do not open only an individual Java file.

### 2. Import it as a Maven project

In IntelliJ IDEA:

1. Open `pom.xml`.
2. Select **Add as Maven Project** if IntelliJ shows that option.
3. Open the Maven tool window.
4. Select **Reload All Maven Projects**.
5. Wait for dependency resolution and indexing to finish.

### 3. Configure the project JDK

In IntelliJ IDEA:

1. Open **File → Project Structure → Project**.
2. Set the Project SDK to Java 17 or newer.
3. Set the language level to 17 or the SDK default.

### 4. Configure Maven in the IDE

Open **Settings → Build Tools → Maven** and select either:

- A locally installed Maven 3.9+ home, or
- IntelliJ's bundled Maven

### 5. Verify the test source root

`src/test/java` should appear as a test source directory. If it does not:

1. Right-click `src/test/java`.
2. Select **Mark Directory As → Test Sources Root**.

### 6. Verify TestNG support

Make sure the IntelliJ TestNG plugin is installed and enabled. Maven provides the TestNG library dependency; the IDE plugin provides TestNG run configuration support.

### 7. Download dependency sources

Use **Download Sources** from the Maven tool window if navigation into TestNG, Selenium, or REST Assured source code is required.

### 8. Confirm compilation

```bash
mvn test
```

This command should compile the framework and report zero executed tests because the external `e2e` group is excluded by default.

## Starting the system under test

The API and UI must be started using the application's own repository and instructions.

Before running tests, verify that the configured addresses are reachable. Example:

```bash
curl http://localhost:8080/api/spots
```

Open the UI URL in a browser and confirm that the garage dashboard loads.

The default configuration assumes:

- API: `http://localhost:8080`
- UI: `http://localhost:8080`

If the UI runs on a separate development server, such as port 3000, override `ui.baseUrl`.

## Configuration reference

| Java system property | Environment variable | Default | Description |
| --- | --- | --- | --- |
| `api.baseUrl` | `API_BASE_URL` | `http://localhost:8080` | Base URL of the running API; `/api` is added by the API client. |
| `ui.baseUrl` | `UI_BASE_URL` | `http://localhost:8080` | URL opened by Selenium. |
| `browser` | `BROWSER` | `chrome` | Browser to use: `chrome` or `firefox`. |
| `headless` | `HEADLESS` | `true` | Run without displaying the browser window. |
| `test.timeoutSeconds` | `TEST_TIMEOUT_SECONDS` | `10` | Explicit UI wait timeout. |

System properties take precedence over environment variables.

## Running the tests

Run commands from the repository root containing `pom.xml`.

### Compile without calling the application

```bash
mvn test
```

This compiles all framework code. The `e2e` TestNG group is excluded, so no API or UI calls are made.

### Run all API tests

```bash
mvn test -Papi-test \
  -Dapi.baseUrl=http://localhost:8080
```

The `api-test` profile selects the TestNG `api` group and enables E2E execution.

### Run all UI tests

```bash
mvn test -Pui-test \
  -Dapi.baseUrl=http://localhost:8080 \
  -Dui.baseUrl=http://localhost:3000
```

UI tests still require the API because they use it for data setup, cleanup, and persisted-state verification.

### Run UI tests with a visible browser

```bash
mvn test -Pui-test \
  -Dapi.baseUrl=http://localhost:8080 \
  -Dui.baseUrl=http://localhost:3000 \
  -Dheadless=false
```

### Run UI tests in Firefox

```bash
mvn test -Pui-test \
  -Dapi.baseUrl=http://localhost:8080 \
  -Dui.baseUrl=http://localhost:3000 \
  -Dbrowser=firefox
```

### Run one test class

```bash
mvn test -Papi-test \
  -Dtest=CarTrackingApiTest \
  -Dapi.baseUrl=http://localhost:8080
```

### Run one test method

```bash
mvn test -Papi-test \
  -Dtest=CarTrackingApiTest#checkOutRecordsTimestampAndFreesAssignedSpot \
  -Dapi.baseUrl=http://localhost:8080
```

### Configure using environment variables

macOS or Linux:

```bash
export API_BASE_URL=http://localhost:8080
export UI_BASE_URL=http://localhost:3000
export BROWSER=chrome
export HEADLESS=true

mvn test -Pui-test
```

Windows PowerShell:

```powershell
$env:API_BASE_URL = "http://localhost:8080"
$env:UI_BASE_URL = "http://localhost:3000"
$env:BROWSER = "chrome"
$env:HEADLESS = "true"

mvn test -Pui-test
```

## TestNG groups and Maven profiles

Every test method has two TestNG groups:

- API tests: `api`, `e2e`
- UI tests: `ui`, `e2e`

The Maven behavior is:

| Command | Included group | E2E behavior |
| --- | --- | --- |
| `mvn test` | No E2E group | Compiles framework; executes no external tests |
| `mvn test -Papi-test` | `api` | Executes API scenarios |
| `mvn test -Pui-test` | `ui` | Executes browser scenarios |

When adding a test, use the appropriate TestNG groups:

```java
@Test(groups = {"api", "e2e"})
public void exampleApiScenario() {
    // Arrange, act, assert
}
```

```java
@Test(groups = {"ui", "e2e"})
public void exampleUiScenario() {
    // Arrange, act, assert
}
```

## Test reports and failure diagnostics

Maven Surefire and TestNG generate reports under:

```text
target/surefire-reports/
```

Important report files include:

- `index.html` — TestNG HTML summary
- `emailable-report.html` — compact TestNG HTML report
- `testng-results.xml` — machine-readable TestNG results
- `TEST-TestSuite.xml` — Surefire XML report used by CI systems

REST Assured logs the request and response when an API validation fails. Selenium exceptions include the locator and timeout information for most UI failures.

The entire `target/` directory is generated and ignored by Git. It can be deleted safely and will be recreated during the next Maven execution.

## Adding or changing API coverage

### Add a new endpoint operation

1. Add one focused method to `GarageApiClient`.
2. Keep the endpoint path and request payload inside the client.
3. Return a REST Assured `Response` so the test can assert scenario-specific fields.
4. Add a typed enum or record under `api/model` when multiple tests share the data structure.
5. Add reusable response assertions under `api/assertions` if they occur in multiple tests.
6. Add the business scenario under `tests/api`.
7. Assign the `api` and `e2e` TestNG groups.
8. Register created resources through `GarageFixture` so cleanup remains automatic.
9. Update `REQUIREMENTS_TRACEABILITY.md`.

Example:

```java
@Test(groups = {"api", "e2e"})
public void exampleScenario() {
    GarageLayout layout = fixture.createLayout("Example");
    String spotId = fixture.createSpot(layout, "EXAMPLE");

    apiClient.getSpot(spotId)
            .then()
            .statusCode(200)
            .body("spotId", equalTo(spotId));
}
```

## Adding or changing UI coverage

### Add a new page object

1. Create the class under `ui/pages`.
2. Extend `BasePage`.
3. Keep locators private and static.
4. Expose business operations rather than raw Selenium elements.
5. Use the reusable wait and interaction methods from `BasePage`.

### Add a new UI scenario

1. Add or reuse a page-object method.
2. Create data with `GarageFixture` through `UiTestSupport`.
3. Perform the browser action through the page object.
4. Verify both visible UI state and persisted API state where appropriate.
5. Assign the `ui` and `e2e` groups.
6. Update the traceability document.

Do not place CSS selectors directly in test classes.

## Changing the application contract

If the real application differs from the assumptions:

- Change endpoint paths and request bodies in `GarageApiClient`.
- Change shared field representations in `api/model`.
- Change UI selectors in `GarageDashboardPage`.
- Change common UI mechanics in `BasePage` only when the behavior applies to multiple pages.
- Update expected status codes and response fields in tests.
- Update `REQUIREMENTS_TRACEABILITY.md` so the documented contract remains accurate.

## IDE navigation troubleshooting

If **Go to declaration**, `Ctrl+B`, `Cmd+B`, or Ctrl/Cmd-click does not navigate to methods:

1. Confirm the repository root was opened.
2. Add `pom.xml` as a Maven project.
3. Reload all Maven projects.
4. Wait until indexing completes.
5. Confirm Java 17 is selected as the project SDK.
6. Confirm `src/test/java` is marked as a test source root.
7. Confirm the TestNG plugin is enabled.
8. Download Maven dependency sources for navigation into library code.
9. If required, use **File → Invalidate Caches → Invalidate and Restart**.

Navigation within this repository does not require dependency source downloads, but the Maven project must be indexed correctly.

## Common troubleshooting

### `mvn: command not found`

Install Maven 3.9+ or configure the IDE to use bundled Maven.

### Plain `mvn test` reports zero tests

This is expected. All external tests are in the `e2e` group, which is excluded by default. Use `-Papi-test` or `-Pui-test`.

### Connection refused

The configured API or UI is not running or the URL is incorrect. Verify `api.baseUrl`, `ui.baseUrl`, and the application processes.

### API tests return `404`

Compare the actual routes with the assumed routes in `REQUIREMENTS_TRACEABILITY.md` and `GarageApiClient`.

### API tests return unexpected `400`, `409`, or JSON assertion failures

Compare the application's payload and validation rules with the documented assumptions. REST Assured will log failed requests and responses.

### Selenium times out locating an element

Verify:

- The UI URL is correct.
- The page loaded successfully.
- The actual `data-testid` attributes match `GarageDashboardPage`.
- The UI refreshed after the API-created test data.
- `test.timeoutSeconds` is appropriate for the environment.

### Browser driver cannot be created

Verify that Chrome or Firefox is installed and that the machine can access the network if Selenium Manager needs to download a driver.

### Tests leave data behind

Cleanup is best-effort. Review cleanup messages, confirm delete endpoints match the application, and manually remove data if the application stopped during execution.

### SLF4J reports that no provider is installed

TestNG may print an SLF4J no-provider warning. It does not prevent test execution; the framework relies on Surefire and REST Assured output rather than an SLF4J logging implementation.

## Design rules for maintainability

- Keep test classes focused on business behavior.
- Keep HTTP mechanics in `GarageApiClient`.
- Keep browser selectors and interactions in page objects.
- Put common Selenium behavior in `BasePage`.
- Put reusable test arrangements in `GarageFixture`.
- Register every created resource for cleanup.
- Use enums and records instead of repeated string values.
- Add reusable domain assertions only when multiple tests need them.
- Avoid dependencies between test methods.
- Do not rely on execution order.
- Keep each test independently executable.
- Use explicit waits; do not add implicit waits or arbitrary sleeps.
- Keep environment-specific values outside source code.
- Update traceability and assumptions whenever coverage or contracts change.

## Current assumptions and scope

Important assumptions include:

- A single garage is in scope.
- Floors and bays support create, read, update, and delete operations.
- New spots start as available.
- Spot status values are `available` and `occupied`.
- Timestamps are server-generated ISO-8601 values with an offset.
- One license plate can have only one active assignment.
- Checked-out car history remains retrievable.
- Authentication is not required.
- Tests run against a dedicated environment where generated test data can be safely created and removed.

See [REQUIREMENTS_TRACEABILITY.md](REQUIREMENTS_TRACEABILITY.md) for the authoritative and complete list.

## Suggested CI execution

A typical pipeline should:

1. Check out the test repository.
2. Install Java 17 and Maven 3.9+.
3. Build and start the Parking Garage API and UI.
4. Wait for application health endpoints to become ready.
5. Run `mvn test -Papi-test`.
6. Run `mvn test -Pui-test` on a worker with Chrome or Firefox.
7. Publish `target/surefire-reports/` as test artifacts.
8. Stop the application and clean up the environment.

Example commands:

```bash
mvn test -Papi-test \
  -Dapi.baseUrl="$API_BASE_URL"

mvn test -Pui-test \
  -Dapi.baseUrl="$API_BASE_URL" \
  -Dui.baseUrl="$UI_BASE_URL" \
  -Dheadless=true
```

Do not run multiple suites against shared mutable data unless the application and fixture strategy have been validated for parallel execution.
=======
# Parking_Application
This repository contains the initial framework setup for Parking Garage Management System
>>>>>>> a5a62445129bbe49cc97a4596f9d54f6f8d746ef
