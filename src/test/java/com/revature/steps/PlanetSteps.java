package com.revature.steps;

import com.revature.hooks.Hooks;
import com.revature.pom.Home;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

import static org.junit.Assert.*;

/** Cucumber wording and assertions for the planet feature. */
public class PlanetSteps {
    private Home page() { return Hooks.pages.getHomePage(); }

    @Given("I log in as Batman")
    public void login() {
        Hooks.pages.getLoginPage().openLoginPage();
        Hooks.pages.getLoginPage().login("Batman", "Iamthenight1939");
        page().waitForBatmanHome();
    }

    @When("I submit a planet named {string}")
    public void submitPlanet(String name) { page().submitPlanet(name); }

    @Then("the planet submission should be {string} in the browser")
    public void checkSubmission(String expected) {
        if (expected.equals("valid")) {
            assertTrue("Expected planet '" + page().submittedName() + "' to appear; alert: "
                    + page().lastAlert(), page().newPlanetAppears());
            assertNull("Unexpected error alert", page().lastAlert());
            page().deletePlanet(page().submittedName());
        } else if (expected.equals("invalid")) {
            // A rejected name must not create an additional table row.
            assertEquals("Invalid planet should not be added", page().previousPlanetCount(),
                    page().planetCount(page().submittedName()));
        } else {
            fail("Unknown expected result: " + expected);
        }
    }

    @Then("the planet should appear in Batman's table")
    public void planetVisible() { page().waitForPlanet(page().submittedName()); }

    @When("I submit a planet named {string} again")
    public void submitDuplicate(String name) { page().submitPlanet(name); }

    @Then("the duplicate planet should be rejected")
    public void duplicateRejected() {
        assertEquals("Only one planet should be listed", 1,
                page().planetCount(page().submittedName()));
        page().deletePlanet(page().submittedName());
    }

    @When("I log out and log in as Superman")
    public void switchUser() {
        page().logout();
        Hooks.pages.getLoginPage().openLoginPage();
        Hooks.pages.getLoginPage().login("Superman", "Iamop1938");
        page().waitForHome();
    }

    @Then("I should not see the planet named {string}")
    public void hiddenFromOtherUser(String name) {
        assertFalse("Another user's planet is visible", page().tableContains(name));
        // Restore Batman's login to remove the planet created by this scenario.
        login();
        page().deletePlanet(name);
    }

    @When("I submit a planet named {string} with a {word} image")
    public void submitPlanetWithImage(String name, String format) throws Exception {
        page().submitPlanetWithImage(name, format);
    }

    @Then("the planet image submission should be {string} in the browser")
    public void checkImageSubmission(String expected) {
        if (expected.equals("invalid")) {
            checkSubmission(expected);
            return;
        }
        if (!expected.equals("valid")) fail("Unknown expected result: " + expected);

        assertTrue("Expected planet '" + page().submittedName() + "' with an image to appear; alert: "
                + page().lastAlert(), page().newPlanetAppears());
        String source = page().planetImageSource(page().submittedName());
        assertNotNull("Image source is missing", source);
        assertTrue("Image data is missing", source.contains("base64,")
                && !source.endsWith("base64,null") && source.length() > 40);
        page().deletePlanet(page().submittedName());
    }
}
