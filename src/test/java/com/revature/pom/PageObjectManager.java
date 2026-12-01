package com.revature.pom;

import org.openqa.selenium.WebDriver;
/*
    I used this class as a manager for all of the POMs.
    As the POM class files are created, they can be added here
    without being added to the TestRunner
 */
public class PageObjectManager {
    // POM objects go here
    private final Login loginPage;

    // Constructor initializes all the objects
    public PageObjectManager(WebDriver driver) {
        loginPage = new Login(driver);

    }

    // Getters will return the object to be used
    public Login getLoginPage() {
        return loginPage;
    }
}
