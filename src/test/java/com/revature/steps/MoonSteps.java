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



    //Verify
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


}
