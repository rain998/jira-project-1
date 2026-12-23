package com.revature.systemTests.pom;

import org.openqa.selenium.Alert;
import org.openqa.selenium.By;
import org.openqa.selenium.NoAlertPresentException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.List;   //MoonCount

/** Selenium actions and page data for the logged-in Planetarium home page. */
public class Home {
    private static final Duration WAIT = Duration.ofSeconds(8);
    private final WebDriver driver;
    private final WebDriverWait wait;
    private String submittedName;
    private String lastAlert;
    private int previousPlanetCount;

    // Login fields and actions live in Login.java from the main branch.
    @FindBy(id = "locationSelect") private WebElement locationSelect;
    @FindBy(id = "planetNameInput") private WebElement planetNameInput;
    @FindBy(id = "planetImageInput") private WebElement planetImageInput;
    @FindBy(id = "deleteInput") private WebElement deleteInput;
    @FindBy(id = "deleteButton") private WebElement deleteButton;
    @FindBy(id = "logoutButton") private WebElement logoutButton;


    //Moon fields and actions
    @FindBy(id = "moonNameInput" )
    private WebElement moonNameInput;

    @FindBy( id ="orbitedPlanetInput")
    private WebElement orbitedPlanetInput;

    @FindBy( id = "moonImageInput")
    private WebElement moonImageInput;

    @FindBy( id = "celestialTable") //Output Table - with Type, ID Name , Owner
    private WebElement celestialTable;

    @FindBy( className ="submit-button")
    private WebElement submitMoonButton;



    public Home(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, WAIT);
        PageFactory.initElements(driver, this);
    }

    public void waitForBatmanHome() {
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("celestialTable")));
        // Earth is Batman's seed planet; it confirms his data has loaded.
        wait.until(d -> planetCount("Earth") == 1);
    }

    public void waitForHome() {
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("celestialTable")));
        wait.until(d -> d.findElements(By.cssSelector("#celestialTable tr")).size() > 1);
    }

    public void logout() {
        logoutButton.click();
    }

    public void submitPlanet(String name) {
        rememberSubmission(name);
        choosePlanet();
        planetNameInput.sendKeys(name);
        driver.findElement(By.xpath("//button[normalize-space()='Submit Planet']")).click();
        lastAlert = alertIfPresent();
    }

    public void submitPlanetWithImage(String name, String format) throws Exception {
        rememberSubmission(name);
        choosePlanet();
        planetNameInput.sendKeys(name);
        planetImageInput.sendKeys(createImageFile(format).toString());
        driver.findElement(By.xpath("//button[normalize-space()='Submit Planet']")).click();
        lastAlert = alertIfPresent();
    }

    private void rememberSubmission(String name) {
        submittedName = name;
        previousPlanetCount = planetCount(name);
        lastAlert = null;
    }

    private void choosePlanet() {
        new Select(locationSelect).selectByValue("planet");
    }

    public String submittedName() { return submittedName; }
    public String lastAlert() { return lastAlert; }
    public int previousPlanetCount() { return previousPlanetCount; }

    public int planetCount(String name) {
        int count = 0;
        for (WebElement row : driver.findElements(By.cssSelector("#celestialTable tr"))) {
            var cells = row.findElements(By.tagName("td"));
            if (cells.size() >= 3 && cells.get(0).getText().equals("planet")
                    && cells.get(2).getText().equals(name)) count++;
        }
        return count;
    }

    public boolean newPlanetAppears() {
        try {
            wait.until(d -> planetCount(submittedName) > previousPlanetCount);
            return true;
        } catch (org.openqa.selenium.TimeoutException e) {
            return false;
        }
    }

    public void waitForPlanet(String name) {
        wait.until(d -> planetCount(name) > 0);
    }

    public boolean tableContains(String name) {
        return driver.findElement(By.id("celestialTable")).getText().contains(name);
    }

    public String planetImageSource(String name) {
        // Look up the image from the planet row, not from an unrelated image on the page.
        WebElement row = driver.findElement(By.xpath("//table[@id='celestialTable']//tr[td[1][normalize-space()='planet'] and td[3][normalize-space()='" + name + "']]"));
        return row.findElement(By.tagName("img")).getAttribute("src");
    }

    public void deletePlanet(String name) {
        choosePlanet();
        deleteInput.clear();
        deleteInput.sendKeys(name);
        deleteButton.click();
        String error = alertIfPresent();
        if (error != null) throw new AssertionError("Could not delete " + name + ": " + error);
    }

    private String alertIfPresent() {
        try {
            Alert alert = new WebDriverWait(driver, Duration.ofSeconds(2))
                    .until(ExpectedConditions.alertIsPresent());
            String text = alert.getText();
            alert.accept();
            return text;
        } catch (org.openqa.selenium.TimeoutException | NoAlertPresentException ignored) {
            return null;
        }
    }

    private Path createImageFile(String format) throws Exception {
        BufferedImage image = new BufferedImage(1, 1, BufferedImage.TYPE_INT_RGB);
        String extension = format.equals("JPEG") ? "jpg" : format.toLowerCase();
        Path file = Files.createTempFile("planetarium-", "." + extension);
        if (!ImageIO.write(image, extension, file.toFile())) {
            throw new IllegalArgumentException("Unsupported image format: " + format);
        }
        file.toFile().deleteOnExit();
        return file;
    }



    //Moon Methods
    public int moonCount(String moonName){
        int count =0;
        List<WebElement> rows = celestialTable.findElements(By.tagName("tr")); //table row Horizontal

        for(WebElement row :  rows){
            List<WebElement> cells = row.findElements(By.tagName("td")); //Table data cell
            //Are there at least 3 columns in table
            if(cells.size()>=3){

                if(cells.get(0).getText().equals("moon") //Checks type-name (matching type to moon)
                    && cells.get(2).getText().equals(moonName)){ //Checks if Name matches Given name
                    count++;
                }
            }
        }
        return count;
    }


    //MOON - SIMULATE ACTIONS REAL USER
    //Dropdown Selecting type (Moon/Planet) matches Moon
    public void selectMoon(){
        Select moonSelect = new Select(locationSelect);
        moonSelect.selectByVisibleText("Moon");
    }

    public void enterMoonName(String moonName){
        moonNameInput.clear();
        moonNameInput.sendKeys(moonName);
    }

    public void enterOrbitedPlanet(String planetId){
        orbitedPlanetInput.clear();
        orbitedPlanetInput.sendKeys(planetId);
    }

    public void clickSubmitMoon(){
        submitMoonButton.click();
    }


    public void submittMoon(String moonName){
        selectMoon();
        enterMoonName(moonName);
        enterOrbitedPlanet("1");
        clickSubmitMoon();
        lastAlert = alertIfPresent();
    }

    // MID4 - Submit moon for a specified planet
    public void submittMoon(String moonName, String planetId) {
        selectMoon();
        enterMoonName(moonName);
        enterOrbitedPlanet(planetId);
        clickSubmitMoon();
        lastAlert = alertIfPresent();
    }

    public String moonOwner(String moonName) {

        List<WebElement> rows =
                celestialTable.findElements(By.tagName("tr"));

        for (WebElement row : rows) {

            List<WebElement> cells =
                    row.findElements(By.tagName("td"));

            if (cells.size() >= 4) {

                if (cells.get(0).getText().equals("moon")
                        && cells.get(2).getText().equals(moonName)) {

                    return cells.get(3).getText();
                }
            }
        }

        return null;
    }


    //MID5
    public String planetId(String planetName) {

        List<WebElement> rows =
                celestialTable.findElements(By.tagName("tr"));

        for (WebElement row : rows) {
            List<WebElement> cells =
                    row.findElements(By.tagName("td"));

            if (cells.size() >= 4) {
                if (cells.get(0).getText().equals("planet")
                        && cells.get(2).getText().equals(planetName)) {
                    return cells.get(1).getText();
                }
            }
        }
        return null;
    }


    // MID6 and MID8 - Submit moon with an image
// MID6 and MID8 - Submit moon with an image
    public void submitMoonWithImage(String moonName, String format)
            throws Exception {

        selectMoon();
        enterMoonName(moonName);
        enterOrbitedPlanet("1");

        moonImageInput.sendKeys(createMoonImageFile(format).toString());

        clickSubmitMoon();
        lastAlert = alertIfPresent();
    }


    // MID6 and MID8 - Retrieve the associated moon image
    public String moonImageSource(String moonName) {

        List<WebElement> rows =
                celestialTable.findElements(By.tagName("tr"));

        for (WebElement row : rows) {

            List<WebElement> cells =
                    row.findElements(By.tagName("td"));

            if (cells.size() >= 3) {

                if (cells.get(0).getText().equals("moon")
                        && cells.get(2).getText().equals(moonName)) {

                    List<WebElement> images =
                            row.findElements(By.tagName("img"));

                    if (!images.isEmpty()) {
                        return images.get(0).getAttribute("src");
                    }
                }
            }
        }

        return null;
    }

    //Generate Moon Image
    private Path createMoonImageFile(String format) throws Exception {
        BufferedImage image = new BufferedImage(100, 100, BufferedImage.TYPE_INT_RGB);
        String extension = format.equals("JPEG") ? "jpg" : format.toLowerCase();
        Path file = Files.createTempFile("moon-", "." + extension);
        if (!ImageIO.write(image, extension, file.toFile())) {
            throw new IllegalArgumentException("Unsupported image format: " + format);
        }
        file.toFile().deleteOnExit();
        return file;
    }

    //Waits until at least one moon with that name exists.
    //MID6 and MID8
    public void waitForMoon(String moonName) {
        wait.until(d -> moonCount(moonName) > 0);
    }

    //Waits until the exact expected number of moons exists.
    //MID1, MID2 and MID3
    public void waitForMoonCount(String moonName, int expectedCount) {
        wait.until(d -> moonCount(moonName) == expectedCount);
    }


}
