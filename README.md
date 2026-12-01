# Planet tests

This branch runs the planet scenarios from `src/test/resources/features/planetTests.feature`.
`TestRunner` selects that feature only, so teammates' unfinished features are not run.
The scenarios use one visible Chrome window for the full Cucumber run.

## Files

- `steps/PlanetSteps.java` links feature wording to assertions and page actions.
- `TestRunner.java` selects the planet feature and tells Cucumber where steps and hooks live.
- `hooks/Hooks.java` starts Chrome once before all scenarios and closes it after all
  scenarios, as in the downloaded main branch. It creates the page manager.
- `pom/PageObjectManager.java` provides the `Login` and `Home` page objects.
- `pom/Login.java` is the unchanged login page object from the downloaded main branch.
- `pom/Home.java` contains logged-in Planetarium actions: submitting planets,
  reading table rows, deleting test planets, and logging out.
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
