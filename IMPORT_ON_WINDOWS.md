# Import this project into Eclipse on Windows

## Prerequisites

1. Install a 64-bit Java 17 JDK. Temurin 17 is a suitable distribution.
2. Install the current Eclipse IDE for Java Developers. Eclipse includes Maven integration (m2e).
3. Install Google Chrome or Mozilla Firefox if you intend to run the UI tests.
4. Make sure the Parking Garage API and UI application are running. This repository contains tests only; it does not start the application under test.

Verify Java from Command Prompt or PowerShell:

```powershell
java -version
javac -version
```

Both commands must report version 17.

## Extract and import

1. Copy `Practice-Project-Eclipse-Windows.zip` to the Windows computer.
2. Right-click the ZIP and select **Extract All**. Do not open or import the project while it is still inside the ZIP.
3. Start Eclipse and select a workspace directory that is not inside the extracted project.
4. Select **File > Import**.
5. Select **Maven > Existing Maven Projects**, then click **Next**.
6. For **Root Directory**, select the extracted `Practice-Project-Eclipse` directory.
7. Confirm that Eclipse finds `pom.xml` with artifact ID `parking-garage-test-automation`.
8. Click **Finish** and allow Maven to download and index the dependencies.

If Eclipse asks which JDK to use:

1. Open **Window > Preferences > Java > Installed JREs**.
2. Add the installed Java 17 JDK and make it the default.
3. Right-click the project and select **Maven > Update Project**.
4. Enable **Force Update of Snapshots/Releases**, then click **OK**.

## Confirm the import

The project should contain:

```text
src/test/java
pom.xml
Maven Dependencies
JRE System Library [JavaSE-17]
```

There should be no red error markers after Maven dependency resolution completes.

## Configure the system under test

The tests default to `http://localhost:8080`. Override these values when the application runs elsewhere:

| Variable | Default | Purpose |
| --- | --- | --- |
| `API_BASE_URL` | `http://localhost:8080` | Parking Garage REST API |
| `UI_BASE_URL` | `http://localhost:8080` | Parking Garage browser UI |
| `BROWSER` | `chrome` | `chrome` or `firefox` |
| `HEADLESS` | `true` | Run the browser without a visible window |
| `TEST_TIMEOUT_SECONDS` | `10` | UI wait timeout |

To configure these in Eclipse:

1. Select **Run > Run Configurations**.
2. Create or select a **Maven Build** configuration.
3. Open the **Environment** tab.
4. Add the required variables.

## Run the tests from Eclipse

Plain `mvn test` intentionally excludes all end-to-end tests.

### API tests

1. Right-click the project and select **Run As > Maven build...**.
2. Enter `clean test` in **Goals**.
3. Enter `api-test` in **Profiles**.
4. Click **Run**.

Equivalent command:

```powershell
mvn clean test -Papi-test
```

### UI tests

1. Right-click the project and select **Run As > Maven build...**.
2. Enter `clean test` in **Goals**.
3. Enter `ui-test` in **Profiles**.
4. Set the environment variables described above if the defaults are unsuitable.
5. Click **Run**.

Equivalent command:

```powershell
mvn clean test -Pui-test
```

Selenium Manager normally downloads or locates the compatible browser driver automatically. Internet access may be required on the first run.

## Common fixes

- **Java release 17 is not supported:** Eclipse is using an older JDK. Configure Java 17 under **Installed JREs**, then run **Maven > Update Project**.
- **Dependencies remain unresolved:** Confirm that Windows can reach Maven Central and that any corporate proxy is configured under **Window > Preferences > Maven > User Settings**.
- **Connection refused:** Start the Parking Garage application or correct `API_BASE_URL` and `UI_BASE_URL`.
- **Browser cannot start:** Install or update Chrome/Firefox, confirm internet access for Selenium Manager, and retry.
- **Tests do not run with a normal Maven test:** Use the `api-test` or `ui-test` profile; end-to-end tests are intentionally excluded by default.
