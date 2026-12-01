package com.revature.pom;

import org.openqa.selenium.WebDriver;

/** One place to create page objects for a browser session. */
public class PageObjectManager {
    private final Login loginPage;
    private final Home homePage;

    public PageObjectManager(WebDriver driver) {
        loginPage = new Login(driver);
        homePage = new Home(driver);
    }

    public Login getLoginPage() { return loginPage; }
    public Home getHomePage() { return homePage; }
}
