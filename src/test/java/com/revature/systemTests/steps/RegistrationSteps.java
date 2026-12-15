package com.revature.systemTests.steps;

import com.revature.systemTests.hooks.Hooks;
import com.revature.systemTests.pom.Registration;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import static org.junit.jupiter.api.Assertions.*;

public class RegistrationSteps {
    private Registration registrationPage;
    private String alertmessage;
    // Given statement about what we're testing
    @Given("The registration system is available")
    public void registrationSystemIsAvailable() {
        registrationPage = new Registration(Hooks.driver);
        registrationPage.openRegistrationPage();
        System.out.println("Registration page opened successfully.");
    }

    // Username tests
    @When("A user registers with username: {string} and password: {string}")
    public void usernameValidation(String username,String password) {
        System.out.println("\nTesting username: " + username);
        alertmessage = registrationPage.Register(username,password);
    }
    @Then("Username validation should be: {string}")
    public void usernameValidationResult(String result) {

        if (result.equalsIgnoreCase("valid")) {
            assertNotNull(alertmessage, "Expected a registration success alert.");
        } else {
            assertNotNull(alertmessage, "Expected a username validation alert.");
        }
    }

    // Password tests
    @When("A user registers with password: {string} and username: {string}")
    public void passwordValidation(String username, String password) {
        System.out.println("\nTesting password: " + password);
        alertmessage = registrationPage.Register(username,password);
    }

    @Then("Password validation should be: {string}")
    public void passwordValidationResult(String result) {
        if (result.equalsIgnoreCase("valid")) {
            assertNotNull(alertmessage, "Expected a registration success alert.");
        } else {
            assertNotNull(alertmessage, "Expected a password validation alert.");
        }
    }
}