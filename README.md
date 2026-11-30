# Planet tests

This branch runs the planet scenarios from `src/test/resources/features/planetTests.feature`.
`TestRunner` selects that feature only, so teammates' unfinished features are not run.
The scenarios use Selenium in headless Chrome; the browser window does not appear.

## Files

- `PlanetSteps.java` links the feature wording to browser actions and assertions.
- `BrowserSupport.java` starts and closes Chrome for each scenario, logs in, reads alerts,
  checks table rows, creates image files, and removes planets created by valid tests.
  It has no moon-specific actions. Its `type` parameter keeps common table logic reusable.
- `application/Planetarium.jar` is the application under test.
- `application/setup-reset.sql` recreates the sample SQLite database.

## Run locally

Use two PowerShell windows in this folder. First, stop any running Planetarium server.
Resetting overwrites `application/planetarium.db`, including any added data:

```powershell
cd C:\Users\Brand\Documents\RevatureFiles\PlanetTestsOnly\jira-project-1
powershell -ExecutionPolicy Bypass -File .\reset-test-db.ps1
java -jar .\application\Planetarium.jar --planetarium-url localhost:8080 --database-url jdbc:sqlite:application/planetarium.db
```

Leave that server window open. In the second window:

```powershell
cd C:\Users\Brand\Documents\RevatureFiles\PlanetTestsOnly\jira-project-1
mvn test
```

Open `target/reports/cucumber-report.html` after the run. The expected PNG image
scenario currently fails against the supplied JAR; that records a product behavior
different from the requirement, not a missing step definition.
