package com.revature.systemTests.pom;

import org.openqa.selenium.WebDriver;
/*
    I used this class as a manager for all of the POMs.
    As the POM class files are created, they can be added here
    without being added to the TestRunner
 */
public class PageObjectManager {
    // POM objects go here
    //private final Registration registrationPage;
    private final Login loginPage;
    private final Home homePage;

    // Constructor initializes all the objects
    public PageObjectManager(WebDriver driver) {
        loginPage = new Login(driver);
        homePage = new Home(driver);
    }

    // Getters will return the object to be used
    //    public Registration getRegistrationPage() {return registrationPage;}
    public Login getLoginPage() {
        return loginPage;
    }
    public Home getHomePage() {return homePage;}
}

/*
    To use the PageObjectManager, use the statement
    pages.<getThePageYouAreLookingFor>().method();
 */

