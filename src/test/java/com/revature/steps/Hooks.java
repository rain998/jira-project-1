package com.revature.steps;
import io.cucumber.java.BeforeAll;
import io.cucumber.java.AfterAll;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.firefox.FirefoxDriver;

public class Hooks {
    public static WebDriver driver;
    @BeforeAll
    public static void setup(){
        driver =new FirefoxDriver();
        driver.manage().window().maximize();


    }

    @AfterAll
    public static void tearDown(){
        if (driver != null ){
            driver.quit();
        }
    }

}
