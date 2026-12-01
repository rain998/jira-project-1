package com.revature.pom;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;

import java.time.Duration;

public class Login {
    // Initializing driver
    private WebDriver driver;

    // Setting base URL
    private final String LOGIN_URL = "http://localhost:8080";

    // Fetching necessary elements
    @FindBy(id = "usernameInput")
    private WebElement usernameInput;
    @FindBy(id = "passwordInput")
    private WebElement passwordInput;
    @FindBy(css = "form#loginForm input[type='submit']")
    private WebElement submitButton;
    @FindBy(linkText = "Create an Account")
    private WebElement registrationLink;

    // Constructor to initialize driver
    public Login(WebDriver driver) {
        this.driver = driver;
        PageFactory.initElements(driver, this);
    }

    // Navigate to the login page
    public void openLoginPage() {
        driver.get(LOGIN_URL);
    }

    // Navigate to the planetarium page without logging in
    public void unauthorizedNavigateToPlanetarium() {
        driver.get(LOGIN_URL + "/planetarium");
    }

    // Navigate to the registration page
    public void navigateToRegistration() {
        registrationLink.click();
    }

    // Steps for logging in
    private void enterUsername(String username) {
        usernameInput.sendKeys(username);
    }
    private void enterPassword(String password) {
        passwordInput.sendKeys(password);
    }
    private void clickSubmit() {
        submitButton.click();
    }
    public void login(String username, String password) {
        this.enterUsername(username);
        this.enterPassword(password);
        this.clickSubmit();
    }

    // Navigate to registration


    // Logging out (probably should be in the Home POM class)
    public void logout() {
        driver.findElement(By.id("logoutButton")).click();
    }

    // Sets delay (will change this later)
    public void waitHalfSecond() {
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(0, 500_000_000L));
    }
}
