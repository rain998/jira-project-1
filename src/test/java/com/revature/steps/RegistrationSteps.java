package com.revature.steps;

import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.openqa.selenium.WebDriver;
import com.revature.poms.Registration;
import static org.junit.jupiter.api.Assertions.*;


public class RegistrationSteps {

    private WebDriver driver = Hooks.driver;
    private Registration registrationPage;
    private String alertMessage;
    // Given statement about what we're testing
    @Given("The registration system is available")
    public void registrationSystemIsAvailable(){
        registrationPage = new Registration(driver);
        registrationPage.openRegistrationPage();
    }

    // Username tests
    @When("A user registers with username: {string} and password: {string}")
    public void usernameValidation(String username,String password) {
        alertMessage = registrationPage.Register(username, password);
    }

    @Then("Username validation should be: {string}")
    public void usernameValidationResult(String result) {
        if (result.equalsIgnoreCase("invalid")) {
            assertNotNull(alertMessage);
            assertTrue(alertMessage.toLowerCase().contains("username"));
        } else {
            assertEquals("Account created successfully", alertMessage);
        }
    }

    // Password tests
    @When("A user registers with password: {string} and username: {string}")
    public void passwordValidation(String password,String username) {

        alertMessage = registrationPage.Register(username, password);

    }

    @Then("Password validation should be: {string}")
    public void passwordValidationResult(String result) {
        if (result.equalsIgnoreCase("invalid")) {
            assertNotNull(alertMessage);
            assertTrue(alertMessage.toLowerCase().contains("password"));
        } else {
            assertEquals("Account created successfully", alertMessage);
        }
    }
}
