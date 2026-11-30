package com.revature;

import com.revature.pom.PlanetariumPage;
import io.cucumber.java.After;
import io.cucumber.java.Before;
import org.junit.platform.suite.api.ConfigurationParameter;
import org.junit.platform.suite.api.IncludeEngines;
import org.junit.platform.suite.api.SelectClasspathResource;
import org.junit.platform.suite.api.Suite;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;

import java.nio.file.Path;
import java.time.Duration;

import static io.cucumber.core.options.Constants.GLUE_PROPERTY_NAME;
import static io.cucumber.core.options.Constants.PLUGIN_PROPERTY_NAME;

/** Selects the planet feature and owns Chrome's lifecycle for each scenario. */
@Suite
@IncludeEngines("cucumber")
@SelectClasspathResource("features/planetTests.feature")
// Include this package so Cucumber finds both these hooks and the steps subpackage.
@ConfigurationParameter(key = GLUE_PROPERTY_NAME, value = "com.revature")
@ConfigurationParameter(key = PLUGIN_PROPERTY_NAME,
        value = "pretty, html:target/reports/cucumber-report.html, junit:target/reports/cucumber-report.xml")
public class TestRunner {
    private WebDriver driver;
    private static PlanetariumPage page;

    public static PlanetariumPage page() {
        if (page == null) throw new IllegalStateException("Chrome has not started for this scenario");
        return page;
    }

    @Before
    public void openBrowser() {
        System.setProperty("webdriver.chrome.driver",
                Path.of("drivers", "chromedriver-win64", "chromedriver.exe").toAbsolutePath().toString());

        ChromeOptions options = new ChromeOptions();
        options.addArguments("--headless=new", "--window-size=1280,900");
        driver = new ChromeDriver(options);
        driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(20));

        String baseUrl = System.getProperty("planetarium.url", "http://localhost:8080");
        page = new PlanetariumPage(driver, baseUrl);
    }

    @After
    public void closeBrowser() {
        try {
            if (driver != null) driver.quit();
        } finally {
            page = null;
            driver = null;
        }
    }
}
