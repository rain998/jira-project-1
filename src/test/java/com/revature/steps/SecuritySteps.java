package com.revature.steps;

import static com.revature.TestRunner.*;

import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

import static org.junit.jupiter.api.Assertions.*;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;

import java.util.List;

public class SecuritySteps {
    @Given("The user is on the login page")
    public void the_user_is_on_the_login_page() {
        loginPage.openLoginPage();
    }

    @When("The user logs in with credentials: {string}, {string}")
    public void the_user_logs_in_with_credentials(String username, String password) {
        loginPage.enterUsername(username);
        loginPage.enterPassword(password);
        loginPage.clickSubmit();
    }

    @Then("The password should not be visible in the DOM: {string}")
    public void the_password_should_not_be_visible_in_the_dom(String password) {
        String xpath = "//*[text()='" + password + "']";
        loginPage.waitHalfSecond();
        List<WebElement> check = driver.findElements(By.xpath(xpath));
        boolean result = check.isEmpty();
        loginPage.logout();
        assertTrue(result);

    }

    @Then("Other user resources should not be visible: {string}")
    public void other_user_resources_should_not_be_visible(String planet) {
        String xpath = "//td[text()='" + planet + "']";
        loginPage.waitHalfSecond();
        List<WebElement> check = driver.findElements(By.xpath(xpath));
        boolean result = check.isEmpty();
        loginPage.logout();
        assertTrue(result);
    }

    @When("The user attempts to access planetarium without logging in")
    public void the_user_attempts_to_access_planetarium_without_logging_in() {
        loginPage.unauthorizedNavigateToPlanetarium();
    }
    @Then("Login page should be displayed")
    public void login_page_should_be_displayed() {
        loginPage.waitHalfSecond();
        assertAll(
                "Grouped Assertions",
                () -> assertEquals("Planetarium Login", driver.getTitle()),
                () -> assertTrue(driver.findElements(By.id("celestialTable")).isEmpty())
        );
    }
}
