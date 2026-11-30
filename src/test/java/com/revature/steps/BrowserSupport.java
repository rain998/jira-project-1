package com.revature.steps;

import io.cucumber.java.After;
import io.cucumber.java.Before;
import org.openqa.selenium.Alert;
import org.openqa.selenium.By;
import org.openqa.selenium.NoAlertPresentException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;
import java.nio.file.Path;
import java.nio.file.Files;
import java.time.Duration;
import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;
import static org.junit.Assert.*;

/** Browser setup and common Planetarium page actions used by the planet scenarios.
 * Each scenario gets a fresh Chrome session so tests do not share browser state.
 */
public class BrowserSupport {
    static final String BASE = System.getProperty("planetarium.url", "http://localhost:8080");
    static WebDriver browser;
    static WebDriverWait wait;
    static String submittedName;
    static String alertText;
    static int previousMatches;

    @Before
    public void openBrowser() {
        ChromeOptions options = new ChromeOptions();
        options.addArguments("--headless=new", "--window-size=1280,900");
        System.setProperty("webdriver.chrome.driver", Path.of("drivers", "chromedriver-win64", "chromedriver.exe").toAbsolutePath().toString());
        browser = new ChromeDriver(options);
        browser.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(20));
        wait = new WebDriverWait(browser, Duration.ofSeconds(8));
        submittedName = alertText = null;
        previousMatches = 0;
    }

    @After
    public void closeBrowser() {
        if (browser != null) browser.quit();
        browser = null;
    }

    static WebElement element(String id) { return wait.until(ExpectedConditions.visibilityOfElementLocated(By.id(id))); }

    static String alertIfPresent() {
        try {
            Alert alert = new WebDriverWait(browser, Duration.ofSeconds(2)).until(ExpectedConditions.alertIsPresent());
            String text = alert.getText();
            alert.accept();
            return text;
        } catch (org.openqa.selenium.TimeoutException | NoAlertPresentException ignored) { return null; }
    }

    static void loginAsBatman() {
        loginAs("Batman", "Iamthenight1939");
        // Earth is seed data owned by Batman, so this also confirms his table loaded.
        wait.until(d -> matchingRows("planet", "Earth") == 1);
    }

    static void loginAs(String username, String password) {
        browser.get(BASE + "/");
        element("usernameInput").sendKeys(username);
        element("passwordInput").sendKeys(password);
        browser.findElement(By.cssSelector("input[type=submit]")).click();
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("celestialTable")));
        wait.until(d -> browser.findElements(By.cssSelector("#celestialTable tr")).size() > 1);
    }

    static void choose(String type) { new Select(element("locationSelect")).selectByValue(type); }

    static int matchingRows(String type, String name) {
        int count = 0;
        for (WebElement row : browser.findElements(By.cssSelector("#celestialTable tr"))) {
            var cells = row.findElements(By.tagName("td"));
            if (cells.size() >= 3 && cells.get(0).getText().equals(type) && cells.get(2).getText().equals(name)) count++;
        }
        return count;
    }

    static void delete(String type, String name) {
        // Valid test objects are removed so later scenarios can reuse their names.
        choose(type);
        WebElement input = element("deleteInput");
        input.clear();
        input.sendKeys(name);
        element("deleteButton").click();
        assertNull("Could not delete " + name, alertIfPresent());
    }

    static Path imageFile(String format) throws Exception {
        // Create a real image file for Selenium's file input, rather than a fake path.
        BufferedImage image = new BufferedImage(1, 1, BufferedImage.TYPE_INT_RGB);
        String extension = format.equals("JPEG") ? "jpg" : format.toLowerCase();
        Path file = Files.createTempFile("planetarium-", "." + extension);
        if (!ImageIO.write(image, extension, file.toFile())) throw new IllegalArgumentException("Unsupported image format: " + format);
        file.toFile().deleteOnExit();
        return file;
    }

    static void checkCelestialResult(String type, String expected) {
        // Compare the table before and after submission; an alert alone is insufficient.
        if (expected.equals("valid")) {
            try {
                wait.until(d -> matchingRows(type, submittedName) > previousMatches);
            } catch (org.openqa.selenium.TimeoutException e) {
                fail("Expected " + type + " '" + submittedName + "' to appear after submission; alert: " + alertText);
            }
            assertNull("Unexpected error alert", alertText);
            delete(type, submittedName);
        } else if (expected.equals("invalid")) {
            assertEquals("Invalid " + type + " should not be added", previousMatches, matchingRows(type, submittedName));
        } else fail("Unknown expected result: " + expected);
    }

    static void checkImageResult(String type, String expected) {
        if (!expected.equals("valid")) {
            checkCelestialResult(type, expected);
            return;
        }
        try {
            wait.until(d -> matchingRows(type, submittedName) > previousMatches);
        } catch (org.openqa.selenium.TimeoutException e) {
            fail("Expected " + type + " '" + submittedName + "' with an image to appear; alert: " + alertText);
        }
        WebElement row = browser.findElement(By.xpath("//table[@id='celestialTable']//tr[td[1][normalize-space()='" + type + "'] and td[3][normalize-space()='" + submittedName + "']]"));
        String source = row.findElement(By.tagName("img")).getAttribute("src");
        assertNotNull("Image source is missing", source);
        assertTrue("Image data is missing", source.contains("base64,") && !source.endsWith("base64,null") && source.length() > 40);
        delete(type, submittedName);
    }
}
