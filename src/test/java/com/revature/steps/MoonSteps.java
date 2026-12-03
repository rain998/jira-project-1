package com.revature.steps;

import com.revature.hooks.Hooks;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.junit.jupiter.api.Assertions;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;

public class MoonSteps {

    private  String submittedMoonName;
    private int previousMoonCount;




    @Given("User is logged into Planetarium")
    public void login() {
        Hooks.pages.getLoginPage().openLoginPage();
        Hooks.pages.getLoginPage().login("Batman", "Iamthenight1939");
        Hooks.pages.getHomePage().waitForBatmanHome();
    }


    @Given("The user has an existing planet")
    public void existingPlanet() {
        //Assertions.assertEquals(expected, actualCountOfEarth);
        Assertions.assertEquals(1,
                Hooks.pages.getHomePage().planetCount("Earth"));
    }




    //MID3 Moons should have unique names
    @Given("A moon with name {string} already exists")
    public void moonNameExists(String moonName) {

        if(Hooks.pages.getHomePage().moonCount(moonName) == 0){
            Hooks.pages.getHomePage().submittMoon(moonName);
        }
        //does this expect it to be existant
        Assertions.assertEquals(1,
                Hooks.pages.getHomePage().moonCount(moonName));
    }


    // MID1 and MID2 - Moon name length and characters
    @When("The user submits a moon with name {string}")
    public void createMoonName(String moonName) {
    submittedMoonName = moonName;

    previousMoonCount =
            Hooks.pages.getHomePage()
                    .moonCount(moonName);

    //Creates moon regardless whether is valid or invalid or duplicate
    Hooks.pages.getHomePage().submittMoon(moonName);
    }



    //Verify MID1 and MID2 - Moon name length and characters
    @Then("The moon name should be {string}")
    public void moonNameValidation(String result) {
        int actualMoonCount =
                Hooks.pages.getHomePage().moonCount(submittedMoonName);

        if (result.equals("valid")) {

            Assertions.assertEquals(previousMoonCount + 1, actualMoonCount);

        } else if (result.equals("invalid")) {

            Assertions.assertEquals(previousMoonCount, actualMoonCount);
        } else {
            Assertions.fail("Unknown expected result: " + result);
        }
    }




    // MID4 - Moon ownership
    @When("The user submits a moon named {string} for planet {string}")
    public void createMoonForPlanet(String moonName, String planetId) {
        Hooks.pages.getHomePage().submittMoon(moonName, planetId);
    }

    @Then("The moon {string} should belong to planet {string}")
    public void verifyMoonOwner(String moonName, String planetId) {
        Assertions.assertEquals(1,
                Hooks.pages.getHomePage().moonCount(moonName));

        Assertions.assertEquals(planetId,
                Hooks.pages.getHomePage().moonOwner(moonName));
    }


    // MID5 - Cascade deletion
    @Given("The user creates a planet named {string}")
    public void createTestPlanet(String planetName) {
        Hooks.pages.getHomePage().submitPlanet(planetName);
        Hooks.pages.getHomePage().waitForPlanet(planetName);

        Assertions.assertEquals(1,
                Hooks.pages.getHomePage().planetCount(planetName));
    }

    @Given("The user creates a moon named {string} for planet {string}")
    public void createAssociatedMoon(String moonName, String planetName) {
        String planetId =
                Hooks.pages.getHomePage().planetId(planetName);

        Assertions.assertNotNull(planetId);

        Hooks.pages.getHomePage().submittMoon(moonName, planetId);
        Assertions.assertEquals(1,
                Hooks.pages.getHomePage().moonCount(moonName));

        Assertions.assertEquals(planetId,
                Hooks.pages.getHomePage().moonOwner(moonName));
    }

    @When("The user deletes the planet {string}")
    public void deleteAssociatedPlanet(String planetName) {
        Hooks.pages.getHomePage().deletePlanet(planetName);

        Assertions.assertEquals(0,
                Hooks.pages.getHomePage().planetCount(planetName));
    }

    @Then("The moon {string} should no longer exist")
    public void verifyMoonDeleted(String moonName) {
        Assertions.assertEquals(0,
                Hooks.pages.getHomePage().moonCount(moonName));
    }

    // MID6 and MID8 - Submit moon with an image
    @When("The user submits a moon named {string} with a {string} image")
    public void createMoonWithImage(String moonName, String format)
            throws Exception {

        submittedMoonName = moonName;

        previousMoonCount =
                Hooks.pages.getHomePage().moonCount(moonName);

        Hooks.pages.getHomePage()
                .submitMoonWithImage(moonName, format);
    }


    // MID6 - Verify associated image
    @Then("The moon {string} should have an associated image")
    public void verifyMoonImage(String moonName) {

        Hooks.pages.getHomePage().waitForMoon(moonName);
        Assertions.assertEquals(previousMoonCount + 1,
                Hooks.pages.getHomePage().moonCount(moonName));

        Assertions.assertNull(
                Hooks.pages.getHomePage().lastAlert());

        String imageSource =
                Hooks.pages.getHomePage().moonImageSource(moonName);

        Assertions.assertNotNull(imageSource);

        Assertions.assertTrue(imageSource.contains("base64,"));

        Assertions.assertFalse(imageSource.endsWith("base64,null"));

        Assertions.assertTrue(
                imageSource.length() >
                        imageSource.indexOf("base64,") + 7);
    }


    // MID8 - Verify supported and unsupported image formats
    @Then("The moon image submission should be {string}")
    public void verifyMoonImageFormat(String result) {

        if (result.equals("valid")) {

            verifyMoonImage(submittedMoonName);

        } else if (result.equals("invalid")) {

            Assertions.assertEquals(previousMoonCount,
                    Hooks.pages.getHomePage()
                            .moonCount(submittedMoonName));

        } else {

            Assertions.fail("Unknown expected result: " + result);
        }
    }

}
