package com.revature.hooks;

import com.revature.pom.PageObjectManager;
import io.cucumber.java.AfterAll;
import io.cucumber.java.BeforeAll;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;

import java.nio.file.Path;
import java.time.Duration;

/** Starts one visible Chrome session for the suite, as in the main branch. */
public class Hooks {
    public static WebDriver driver;
    public static PageObjectManager pages;

    @BeforeAll
    public static void setup() {
        //System.setProperty("webdriver.chrome.driver",
                //Path.of("drivers", "chromedriver-win64", "chromedriver.exe").toAbsolutePath().toString());
        driver = new ChromeDriver();
        driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(20));
        driver.manage().window().maximize();
        pages = new PageObjectManager(driver);
    }

    @AfterAll
    public static void tearDown() {
        try {
            if (driver != null) driver.quit();
        } finally {
            pages = null;
            driver = null;
        }
    }
}
