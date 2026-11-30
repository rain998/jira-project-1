package com.revature.steps;

import io.cucumber.java.en.Given;
import io.cucumber.java.en.When;
import io.cucumber.java.en.Then;
import org.openqa.selenium.By;
import org.openqa.selenium.support.ui.Select;
import static org.junit.Assert.*;

public class PlanetSteps {
    @Given("I log in as Batman")
    public void login() { BrowserSupport.loginAsBatman(); }

    @When("I submit a planet named {string}")
    public void planet(String name) {
        // Remember the previous count so an existing row cannot cause a false pass.
        BrowserSupport.submittedName = name;
        BrowserSupport.previousMatches = BrowserSupport.matchingRows("planet", name);
        new Select(BrowserSupport.element("locationSelect")).selectByValue("planet");
        BrowserSupport.element("planetNameInput").sendKeys(name);
        BrowserSupport.browser.findElement(By.xpath("//button[normalize-space()='Submit Planet']")).click();
        BrowserSupport.alertText = BrowserSupport.alertIfPresent();
    }

    @Then("the planet submission should be {string} in the browser")
    public void planetResult(String expected) { BrowserSupport.checkCelestialResult("planet", expected); }

    @Then("the planet should appear in Batman's table")
    public void visible() { BrowserSupport.wait.until(org.openqa.selenium.support.ui.ExpectedConditions.textToBePresentInElementLocated(By.id("celestialTable"), BrowserSupport.submittedName)); }

    @When("I submit a planet named {string} again")
    public void duplicate(String name) { planet(name); }

    @Then("the duplicate planet should be rejected")
    public void duplicateRejected() {
        String name = BrowserSupport.submittedName;
        assertEquals("Only one planet should be listed", 1, BrowserSupport.matchingRows("planet", name));
        BrowserSupport.delete("planet", name);
    }

    @When("I log out and log in as Superman")
    public void switchUser() {
        BrowserSupport.element("logoutButton").click();
        BrowserSupport.wait.until(org.openqa.selenium.support.ui.ExpectedConditions.visibilityOfElementLocated(By.id("usernameInput")));
        BrowserSupport.loginAs("Superman", "Iamop1938");
    }

    @Then("I should not see the planet named {string}")
    public void hiddenFromOtherUser(String name) {
        // Switch back to the owner before removing the test planet.
        assertFalse("Another user's planet is visible", BrowserSupport.browser.findElement(By.id("celestialTable")).getText().contains(name));
        BrowserSupport.loginAsBatman();
        BrowserSupport.delete("planet", name);
    }

    @When("I submit a planet named {string} with a {word} image")
    public void planetWithImage(String name, String format) throws Exception {
        BrowserSupport.submittedName = name;
        BrowserSupport.previousMatches = BrowserSupport.matchingRows("planet", name);
        BrowserSupport.choose("planet");
        BrowserSupport.element("planetNameInput").sendKeys(name);
        BrowserSupport.element("planetImageInput").sendKeys(BrowserSupport.imageFile(format).toString());
        BrowserSupport.browser.findElement(By.xpath("//button[normalize-space()='Submit Planet']")).click();
        BrowserSupport.alertText = BrowserSupport.alertIfPresent();
    }

    @Then("the planet image submission should be {string} in the browser")
    public void imageResult(String expected) { BrowserSupport.checkImageResult("planet", expected); }
}
