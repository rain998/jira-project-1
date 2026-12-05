package com.revature.hooks;

import com.revature.pom.PageObjectManager;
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

public class Hooks {

    public static WebDriver driver;
    public static PageObjectManager pages;
    public static int screenshotCount;
    public static String currentScenario;

    @BeforeAll
    public static void setup() {

        driver = new ChromeDriver();

        driver.manage().timeouts()
                .pageLoadTimeout(Duration.ofSeconds(20));

        driver.manage().window().maximize();

        pages = new PageObjectManager(driver);
    }

    // This hook resets the database before running the tests
    @BeforeAll
    public static void resetDatabase() {
        try {
            HttpClient client = HttpClient.newHttpClient();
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