# Planet tests

This branch runs the planet scenarios from `src/test/resources/features/planetTests.feature`.
`TestRunner` selects that feature only, so teammates' unfinished features are not run.
The scenarios use Selenium in headless Chrome; the browser window does not appear.

## Files

- `steps/PlanetSteps.java` links feature wording to assertions and page actions.
- `TestRunner.java` selects the planet feature and starts/closes a fresh Chrome session
  for each scenario using Cucumber hooks.
- `pom/PlanetariumPage.java` contains Planetarium page elements and Selenium actions,
  including login, submitting planets, reading table rows, and deleting test planets.
  Teammates can reuse the runner's browser hooks and add page objects for other features.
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
