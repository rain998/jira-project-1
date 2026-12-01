package com.revature.hooks;
import com.revature.pom.PageObjectManager;
import io.cucumber.java.BeforeAll;
import io.cucumber.java.AfterAll;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;

public class Hooks {
    public static WebDriver driver;
    public static PageObjectManager pages;
    @BeforeAll
    public static void setup(){
        driver = new ChromeDriver();
        pages = new PageObjectManager(driver);
        driver.manage().window().maximize();
    }

    @AfterAll
    public static void tearDown(){
        if (driver != null ){
            driver.quit();
        }
    }

}
