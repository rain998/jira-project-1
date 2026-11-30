package com.revature.pom;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;

import java.time.Duration;

public class LoginPagePOM {
    private WebDriver driver;

    private final String LOGIN_URL = "http://localhost:8080";

    @FindBy(id = "usernameInput")
    private WebElement usernameInput;
    @FindBy(id = "passwordInput")
    private WebElement passwordInput;
    @FindBy(css = "form#loginForm input[type='submit']")
    private WebElement submitButton;

    public LoginPagePOM(WebDriver driver) {
        this.driver = driver;
        PageFactory.initElements(driver, this);
    }

    public void openLoginPage() {
        driver.get(LOGIN_URL);
    }

    public void unauthorizedNavigateToPlanetarium() {
        driver.get(LOGIN_URL + "/planetarium");
    }

    public void enterUsername(String username) {
        usernameInput.sendKeys(username);
    }
    public void enterPassword(String password) {
        passwordInput.sendKeys(password);
    }
    public void clickSubmit() {
        submitButton.click();
    }

    public void logout() {
        driver.findElement(By.id("logoutButton")).click();
    }

    public void waitHalfSecond() {
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(0, 500_000_000L));
    }
}
