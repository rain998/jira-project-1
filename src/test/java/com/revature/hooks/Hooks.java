package com.revature.hooks;

import com.revature.pom.PageObjectManager;
import io.cucumber.java.BeforeAll;
import io.cucumber.java.AfterAll;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;

import java.time.Duration;

public class Hooks {

    public static WebDriver driver;
    public static PageObjectManager pages;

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
}