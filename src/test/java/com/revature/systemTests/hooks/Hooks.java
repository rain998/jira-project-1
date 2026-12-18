package com.revature.systemTests.hooks;

import com.revature.systemTests.pom.PageObjectManager;
import io.cucumber.java.*;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.Duration;
import java.util.concurrent.TimeUnit;

public class Hooks {

    public static WebDriver driver;
    public static PageObjectManager pages;
    public static int screenshotCount;
    public static String currentScenario;
    public static Process appProcess;
    private static final String BASE_URL = "http://localhost:8080";
    private static final HttpClient client = HttpClient.newHttpClient();

    private static void waitForApp() throws Exception {
        HttpRequest request = HttpRequest.newBuilder().uri(URI.create(BASE_URL)).GET().build();
        long timeout = System.currentTimeMillis() + 30_000;
        while (System.currentTimeMillis() < timeout) {
            if (!appProcess.isAlive()) {
                throw new RuntimeException("Application process terminated unexpectedly.");
            }
            try {
                HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
                if (response.statusCode() < 500) {
                    return;
                }
            } catch (IOException e) {
                // Server isn't ready yet, trying again
            }
            Thread.sleep(500);
        }
        throw new RuntimeException("Application failed to start within 30 seconds");
    }

    // This hook starts the application before running the tests
    @BeforeAll
    public static void startApp() {
        try {
            // Start the application
            ProcessBuilder process = new ProcessBuilder("java", "-jar", "application/Planetarium.jar");
            process.environment().put("ENVIRONMENT", "test");
            process.inheritIO();
            appProcess = process.start();

            // Waiting for application to be ready
            waitForApp();

            // Resetting the database
            resetDatabase();

        } catch (IOException e) {
            System.out.println("Error starting application. " + e.getMessage());
        } catch (InterruptedException e) {
            System.out.println("Process interrupted while waiting for app to start. " + e.getMessage());
        } catch (Exception e) {
            System.out.println(e.getMessage());
        }
    }

    // This hook stops the application after tests run
    @AfterAll
    public static void stopApp() {
        if (appProcess.isAlive()) {
            appProcess.destroy(); // stops the app

            try {
                if (!appProcess.waitFor(5, TimeUnit.SECONDS)) { // if app takes over 5 seconds to gracefully stop
                    appProcess.destroyForcibly(); // stop it forcibly
                }
            } catch (InterruptedException e) { // if the waiting process is interrupted
                appProcess.destroyForcibly(); // stop it forcibly
                Thread.currentThread().interrupt(); // end the thread
            }
        }
    }

    // This hook resets the database before running the tests
    private static void resetDatabase() {
        try {
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create("http://localhost:8080/reset"))
                    .POST(HttpRequest.BodyPublishers.noBody())
                    .build();

            HttpResponse<String> response = client.send(
                    request,
                    HttpResponse.BodyHandlers.ofString()
            );

            if (response.statusCode() / 100 != 2)  {
                throw new RuntimeException("Database reset failed: " + response.statusCode());
            }
        } catch (IOException e) {
            throw new RuntimeException("Unable to communicate with the application.", e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException("Database reset request was interrupted.", e);
        }
    }

    // Initializing the tests
    @BeforeAll
    public static void setup() {

        driver = new ChromeDriver();

        driver.manage().timeouts()
                .pageLoadTimeout(Duration.ofSeconds(20));

        driver.manage().window().maximize();

        pages = new PageObjectManager(driver);
    }

    @AfterAll
    public static void tearDown() {

        try {
            if (driver != null) {
                driver.quit();
            }
        } finally {
            pages = null;
            driver = null;
        }
    }

    // Screenshot setup before each scenario
    @Before
    public static void setupScreenshot(Scenario scenario) {
        if (!scenario.getName().equalsIgnoreCase(currentScenario)) {
            screenshotCount = 0;
            currentScenario = scenario.getName();
        }
    }

    // Capturing screenshot after each scenario if it failed
    @After
    public static void captureScreenshot(Scenario scenario) {
        if (scenario.isFailed()) {
            if (driver instanceof TakesScreenshot screenshotDriver) {
                try {
                    byte[] screenshot = screenshotDriver.getScreenshotAs(OutputType.BYTES); // saving screenshot as array
                    Path directory = Paths.get("reports", "screenshots"); // getting /reports/screenshots path
                    Files.createDirectories(directory); // creating the directory if it does not exist
                    String filename = scenario.getName() + screenshotCount + ".png"; // creating filename
                    Path screenshotPath = directory.resolve(filename); // combining path with filename
                    Files.write(screenshotPath, screenshot); // saving the screenshot
                } catch (IOException e) {
                    System.out.println("Error saving screenshot. " + e.getMessage());
                }
            }
        }
    }
}
