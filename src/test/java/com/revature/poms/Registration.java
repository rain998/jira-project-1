package com.revature.poms;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.Alert;
import org.openqa.selenium.NoAlertPresentException;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.TimeoutException;
import java.time.Duration;

public class Registration {
    private WebDriver driver;

    public void openRegistrationPage() {
        driver.get("http://localhost:8080/register");
    }

    //page elements
    private By usernameField =  By.id("usernameInput");
    private By passwordField = By.id("passwordInput");
    private By registration  =  By.cssSelector("input[type='submit'][value='Create']");


    public Registration(WebDriver driver ){
        this.driver =  driver;
    }
    public String Register(String username, String password) {

        driver.findElement(usernameField).sendKeys(username);
        driver.findElement(passwordField).sendKeys(password);
        driver.findElement(registration).click();

        try {
            WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(5));

            Alert alert = wait.until(ExpectedConditions.alertIsPresent());

            String alertMessage = alert.getText();

            System.out.println("ALERT DETECTED: " + alertMessage);

            alert.accept();

            return alertMessage;

        } catch (TimeoutException e) {

            System.out.println("NO ALERT DETECTED");
            System.out.println("Current URL: " + driver.getCurrentUrl());
            System.out.println("Page title: " + driver.getTitle());

            return null;
        }
    }
}


