package com.revature.systemTests.steps;

import static com.revature.systemTests.hooks.Hooks.*;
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
        pages.getLoginPage().openLoginPage();
    }

    @When("The user logs in with credentials: {string}, {string}")
    public void the_user_logs_in_with_credentials(String username, String password) {
        pages.getLoginPage().login(username, password);
    }

    @Then("The password should not be visible in the DOM: {string}")
    public void the_password_should_not_be_visible_in_the_dom(String password) {
        pages.getHomePage().waitForHome();
        String xpath = "//*[contains(text(), '" + password + "')]";
        List<WebElement> check = driver.findElements(By.xpath(xpath));
        boolean result = check.isEmpty();
        pages.getHomePage().logout();
        assertTrue(result);

    }

    @Then("Other user resources should not be visible: {string}")
    public void other_user_resources_should_not_be_visible(String planet) {
        pages.getHomePage().waitForHome();
        String xpath = "//td[text()='" + planet + "']";
        List<WebElement> check = driver.findElements(By.xpath(xpath));
        boolean result = check.isEmpty();
        pages.getHomePage().logout();
        assertTrue(result);
    }

    @When("The user attempts to access planetarium without logging in")
    public void the_user_attempts_to_access_planetarium_without_logging_in() {
        pages.getLoginPage().unauthorizedNavigateToPlanetarium();
    }
    @Then("Login page should be displayed")
    public void login_page_should_be_displayed() {
        assertAll(
                "Grouped Assertions",
                () -> assertEquals("Planetarium Login", driver.getTitle()),
                () -> assertTrue(driver.findElements(By.id("celestialTable")).isEmpty())
        );
    }

    @Then("The user should still be on the login page")
    public void the_user_should_still_be_on_the_login_page() {
        assertEquals("Invalid credentials", pages.getLoginPage().getAlertText());
        pages.getLoginPage().clearAlertBox();
    }
}