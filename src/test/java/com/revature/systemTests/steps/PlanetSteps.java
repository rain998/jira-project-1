package com.revature.systemTests.steps;

import com.revature.systemTests.hooks.Hooks;
import com.revature.systemTests.pom.Home;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

import static org.junit.jupiter.api.Assertions.*;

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
            assertTrue(page().newPlanetAppears(),
                    "Expected planet '" + page().submittedName() + "' to appear; alert: "
                            + page().lastAlert());
            assertNull(page().lastAlert(), "Unexpected error alert");
            page().deletePlanet(page().submittedName());
        } else if (expected.equals("invalid")) {
            // A rejected name must not create an additional table row.
            assertEquals(page().previousPlanetCount(),
                    page().planetCount(page().submittedName()),
                    "Invalid planet should not be added");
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
        assertEquals(1,
                page().planetCount(page().submittedName()),
                "Only one planet should be listed");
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
        assertFalse(page().tableContains(name),
                "Another user's planet is visible");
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

        assertTrue(page().newPlanetAppears(),
                "Expected planet '" + page().submittedName() + "' with an image to appear; alert: "
                        + page().lastAlert());
        String source = page().planetImageSource(page().submittedName());
        assertNotNull(source, "Image source is missing");
        assertTrue(source.contains("base64,")
                        && !source.endsWith("base64,null") && source.length() > 40,
                "Image data is missing");
        page().deletePlanet(page().submittedName());
    }
}
