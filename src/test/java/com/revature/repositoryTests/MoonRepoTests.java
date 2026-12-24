package com.revature.repositoryTests;
import com.revature.planetarium.entities.Moon;
import com.revature.planetarium.repository.moon.MoonDaoImp;
import com.revature.utility.Image;
import org.junit.Assert;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

import static com.revature.planetarium.utility.test.Utility.resetTestDatabase;

public class MoonRepoTests {

    //Declaring a Planet DAO obj - The Moon class object that we will use
    private MoonDaoImp moon;

    //RESET
    @BeforeEach
    public void setuo(){

        //Initializing the moon class before each test
        moon = new MoonDaoImp();

        //Resetting the database
        try{
            //Resetting the Database
            resetTestDatabase();
        }catch(IOException e){
            throw new RuntimeException(e);
        }
    }





    // Moon Creation - HAPPYPATH
    @ParameterizedTest
    @ValueSource(strings = {"M", "Europa", "Moon-_ 2", "Moon0000000000000000000000000"})
    public void happyMoonCreation(String name) throws SQLException {

        // Initializing  moon id to 0
        //Because moon has not been inserted to DB. id must equal 0 .SQLite assigns ID during creation
        Moon testMoon = new Moon(0, name, 1);

        // Calling the repository method to create the moon (MoonDaoImp -> createMoon)
        Optional<Moon> response = moon.createMoon(testMoon);

        // Asserting that a Moon object is returned
        Assertions.assertTrue(response.isPresent());
        // Asserting that the database generated a moon ID
        Assertions.assertTrue(response.get().getMoonId() > 0);
        // Asserting that the returned moon name is correct
        Assertions.assertEquals(name, response.get().getMoonName());

        // Checking that the moon exists in the database
        Assertions.assertTrue(moon.readMoon(name).isPresent());
    }


    //Moon Creation with Image -  HappyPath
    @ParameterizedTest
    @CsvSource({
            "TestMoon,JPG-Planet.jpg",
            "TestMoon2,PNG-Planet.png"
    })
    public void happyMoonCreationWithImage(String name, String filename) {

        try {
            // Initializing a new Moon object - moon id equals 0
            Moon testMoon = new Moon(0, name, 1);

            if (filename != null) {
                String image = Image.convertImageToBase64String(filename);
                testMoon.setImageData(image);
            }

            // Calling the repository method to create the moon (MoonDaoImp -> createMoon)
            Optional<Moon> response = moon.createMoon(testMoon);

            // Asserting successful creation and a generated ID
            Assertions.assertTrue(response.isPresent());
            Assertions.assertTrue(response.get().getMoonId() > 0);
            Assertions.assertFalse(response.get().getImageData().isEmpty());
        } catch (Exception e) {
            Assertions.fail(e.getMessage());
        }
    }


    //Moon Creation - SADPATH
    //Invalid Data -> src/main/resources/setup-reset.sql
    @ParameterizedTest
    @CsvSource(value = {
            //hard coded id to 0 upon creation start w name text
            "Luna, 1, UNIQUE",                        //Duplicate name
            "'', 1, name_length_check",              //Empty name
            "1234567890123456789012345678901, 1, name_length_check", //31 characters
            "Moon@, 1, name_character_check",         //Invalid character on name
            "Europa, 103, FOREIGN KEY",               //Invalid planet ID
            "NULL, 1, NOT NULL"                       //Null name
    }, nullValues = "NULL")

    //Moon Creation - SADPATH
    public void sadMoonCreation(String name, int planetId, String message) {

        //Creating a Moon obj with invalid data
        Moon testMoon = new Moon(0, name, planetId);

        //Upon failure SQLException should be thrown
        SQLException exception = Assertions.assertThrows(
                SQLException.class,
                () -> moon.createMoon(testMoon));

        //Checking which database constraint was violated
        Assertions.assertTrue(exception.getMessage().contains(message));
    }

    @Test
    public void sadMoonCreationWithImage() {
        try {
            Moon testMoon = new Moon(0, "TestMoon", 1);
            String image = Image.convertImageToBase64String("GIF-Planet.gif");
            testMoon.setImageData(image);

            //Upon failure SQLException should be thrown
            SQLException exception = Assertions.assertThrows(
                    SQLException.class,
                    () -> moon.createMoon(testMoon));

            //Checking which database constraint was violated
            Assertions.assertTrue(exception.getMessage().contains("image_type_check"));
        } catch (Exception e) {
            Assertions.fail(e.getMessage());
        }
    }


    //Moon Retrieval for Planet - HAPPYPATH
    @Test
    public void happyMoonRetrievalForPlanet() throws SQLException {

        // Retrieving moons associated with an existing planet
        List<Moon> response = moon.readMoonsByPlanet(1);

        // Asserting that the List contains moons
        Assertions.assertFalse(response.isEmpty());

        // Asserting that all returned moons belong to planet ID 1
        Assertions.assertTrue(response.stream()
                .allMatch(m -> m.getOwnerId() == 1));
    }


    //Moon Retrieval for Planet - SADPATH
    @Test
    public void sadMoonRetrievalForPlanet() throws SQLException {

        // Retrieving moons for a nonexistent planet
        List<Moon> response = moon.readMoonsByPlanet(103);

        // Upon failure empty obj returned
        Assertions.assertTrue(response.isEmpty());
    }



    //Moon Retrieval By Name - HAPPYPATH
    @Test
    public void happyMoonRetrievalByName() throws SQLException {
        Optional<Moon> response = moon.readMoon("Luna");

        //Asserting that optional contains a moon
        Assertions.assertTrue(response.isPresent());
        //Asserting that the returned moon name is correct - Luna
        Assertions.assertEquals("Luna", response.get().getMoonName());
    }


    //Moon Retrieval By Name - SADPATH
    @Test
    public void sadMoonRetrievalByName() throws SQLException {
        //Upon failure....
        Optional<Moon> response = moon.readMoon("NonexistentMoon");
        //Empty obj returned
        Assertions.assertTrue(response.isEmpty());
    }



    //Moon Deletion - HAPPYPATH
    @Test
    public void happyMoonDeletion() throws SQLException {

        //Deleting an existing moon - Luna
        boolean response = moon.deleteMoon("Luna");

        //Upon success true returned
        Assertions.assertTrue(response);

        //Checking that Luna no longer exists
        Assertions.assertTrue(moon.readMoon("Luna").isEmpty());
    }


    //Moon Deletion - SADPATH
    @Test
    public void sadMoonDeletion() throws SQLException {

        //Deleting a nonexistent moon
        boolean response = moon.deleteMoon("NonexistentMoon");

        //Upon failure false returned
        Assertions.assertFalse(response);
    }




}
