package com.revature.repositoryTests;

import com.revature.planetarium.entities.Planet;
import com.revature.planetarium.repository.planet.PlanetDaoImp;
import com.revature.utility.Image;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

import static com.revature.planetarium.utility.test.Utility.resetTestDatabase;


public class PlanetRepoTests {
    // The planet class object that we will use
    private PlanetDaoImp planet;

    @BeforeEach
    public void setup() {
        // Initializing the planet class before each test
        planet = new PlanetDaoImp();

        // Resetting the database
        try {
            resetTestDatabase();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    // Tests for Planet Retrieval for User (TE-64)
    @Test
    public void happyPlanetRetrievalForUser() {
        // The id of the owner to test for
        final int OWNER_ID = 1;

        try {
            // Calling the method
            List<Planet> response = planet.readPlanetsByOwner(OWNER_ID);

            // Asserting Planet objects returned inside a List object
            Assertions.assertInstanceOf(List.class, response, "Expected response to be a List");
            Assertions.assertFalse(response.isEmpty(), "Expected response to have at least one item");
            Assertions.assertInstanceOf(Planet.class, response.getFirst(), "Expected response to have Planet items");
        } catch (SQLException e) {
            Assertions.fail("SQLException occurred. " + e.getMessage());
        }
    }
    @Test
    public void sadPlanetRetrievalForUser() {
        // The id of the owner to test for
        final int OWNER_ID = 103;

        try {
            // Calling the method to test
            List<Planet> response = planet.readPlanetsByOwner(OWNER_ID);

            // Asserting an empty List object is returned
            Assertions.assertInstanceOf(List.class, response, "Expected response to be a List");
            Assertions.assertTrue(response.isEmpty(), "Expected response to be empty");
        } catch (SQLException e) {
            Assertions.fail("SQLException occurred. " + e.getMessage());
        }
    }

    // Tests for Planet retrieval by name
    @Test
    public void happyPlanetRetrievalByName() {
        // The name to test for
        final String PLANET_NAME = "Earth";

        try {
            // Calling the method to test
            Optional<Planet> response = planet.readPlanet(PLANET_NAME);

            // Asserting an Optional object containing a Planet is returned
            Assertions.assertInstanceOf(Optional.class, response, "Expected response to be an Optional");
            Assertions.assertTrue(response.isPresent(), "Expected response to contain an element");
            Assertions.assertInstanceOf(Planet.class, response.get(), "Expected response to have a Planet inside the Optional");
        } catch (SQLException e) {
            Assertions.fail("SQLException occurred. " + e.getMessage());
        }
    }
    @Test
    public void sadPlanetRetrievalByName() {
        // The name to test for
        final String PLANET_NAME = "Nidavellir";

        try {
            // Calling the method to test
            Optional<?> response = planet.readPlanet(PLANET_NAME);

            // Asserting an empty Optional object is returned
            Assertions.assertInstanceOf(Optional.class, response, "Expected response to be an Optional");
            Assertions.assertTrue(response.isEmpty(), "Expected response to be empty");
        } catch (SQLException e) {
            Assertions.fail("SQLException occurred. " + e.getMessage());
        }
    }

    // TE-63: A valid planet is saved and returned with an ID.
    @Test
    public void happyPlanetCreation() throws SQLException {
        String name = "Ab3_-0000000000000000000000000";
        Planet newPlanet = new Planet(0, name, 1);

        Optional<Planet> result = planet.createPlanet(newPlanet);

        Assertions.assertTrue(result.isPresent(), "30-character name should be accepted");
        Assertions.assertTrue(result.get().getPlanetId() > 0, "Created planet should have an ID");
        Assertions.assertEquals(name, result.get().getPlanetName(), "Returned planet should have the submitted name");
        Assertions.assertEquals(1, result.get().getOwnerId(), "Returned planet should have the submitted owner ID");

        // Check the database, not only the returned object.
        Optional<Planet> saved = planet.readPlanet(name);
        Assertions.assertTrue(saved.isPresent(), "Planet should be saved in the database");
        Assertions.assertEquals(result.get().getPlanetId(),
                saved.get().getPlanetId(), "Saved planet ID should match the returned ID");
    }

    // TE-63: A one-character name is the shortest valid planet name.
    @Test
    public void happyPlanetCreationOneCharacterName() throws SQLException {
        String name = "P";
        Planet newPlanet = new Planet(0, name, 1);

        Optional<Planet> created = planet.createPlanet(newPlanet);

        Assertions.assertTrue(created.isPresent(), "One-character name should be accepted");
        Assertions.assertTrue(created.get().getPlanetId() > 0, "Created planet should have an ID");
        Assertions.assertEquals(name, created.get().getPlanetName(), "Returned planet should have the submitted name");
        Assertions.assertEquals(1, created.get().getOwnerId(), "Returned planet should have the submitted owner ID");

        // Check the database, not only the returned object.
        Optional<Planet> saved = planet.readPlanet(name);
        Assertions.assertTrue(saved.isPresent(), "Planet should be saved in the database");
        Assertions.assertEquals(created.get().getPlanetId(),
                saved.get().getPlanetId(), "Saved planet ID should match the returned ID");
    }

    @ParameterizedTest
    @CsvSource(value = {
            "TestPlanet,1,JPG-Planet.jpg",
            "TestPlanet,1,PNG-Planet.png"
    })
    public void happyPlanetCreationWithImage(String name, int ownerId, String filename) {
        try {
            Planet testPlanet = new Planet(0, name, ownerId);
            if (filename != null) {
                String image = Image.convertImageToBase64String(filename);
                testPlanet.setImageData(image);
            }
            var created = planet.createPlanet(testPlanet);
            Assertions.assertTrue(created.isPresent(), "One-character name should be accepted");
            Assertions.assertTrue(created.get().getPlanetId() > 0, "Created planet should have an ID");
            Assertions.assertEquals(name, created.get().getPlanetName(), "Returned planet should have the submitted name");
            Assertions.assertEquals(1, created.get().getOwnerId(), "Returned planet should have the submitted owner ID");

            // Check the database, not only the returned object.
            Optional<Planet> saved = planet.readPlanet(name);
            Assertions.assertTrue(saved.isPresent(), "Planet should be saved in the database");
            Assertions.assertEquals(created.get().getPlanetId(),
                    saved.get().getPlanetId(), "Saved planet ID should match the returned ID");
        } catch (Exception e) {
            Assertions.fail(e.getMessage());
        }
    }

    // TE-63: An empty name is below the minimum length and must be rejected.
    @Test
    public void sadPlanetCreationEmptyName() throws SQLException {
        SQLException error = Assertions.assertThrows(SQLException.class,
                () -> planet.createPlanet(new Planet(0, "", 1)));

        Assertions.assertTrue(error.getMessage().contains("name_length_check"));
        Assertions.assertTrue(planet.readPlanet("").isEmpty(), "Invalid planet should not be saved");
    }

    // TE-63: Spaces are permitted characters, even when the whole name is spaces.
    @Test
    public void happyPlanetCreationSpacesOnlyName() throws SQLException {
        String name = "     ";
        Planet newPlanet = new Planet(0, name, 1);

        Optional<Planet> created = planet.createPlanet(newPlanet);

        Assertions.assertTrue(created.isPresent(), "Spaces-only name should be accepted");
        Assertions.assertTrue(created.get().getPlanetId() > 0, "Created planet should have an ID");
        Assertions.assertEquals(name, created.get().getPlanetName(), "Returned planet should have the submitted name");
        Assertions.assertEquals(1, created.get().getOwnerId(), "Returned planet should have the submitted owner ID");

        // Check the database, not only the returned object.
        Optional<Planet> saved = planet.readPlanet(name);
        Assertions.assertTrue(saved.isPresent(), "Planet should be saved in the database");
        Assertions.assertEquals(created.get().getPlanetId(),
                saved.get().getPlanetId(), "Saved planet ID should match the returned ID");
    }

    // TE-63: A name already in the database must be rejected.
    @Test
    public void sadPlanetCreationDuplicateName() {
        Planet duplicate = new Planet(0, "Earth", 1);

        SQLException error = Assertions.assertThrows(
                SQLException.class,
                () -> planet.createPlanet(duplicate)
        );

        Assertions.assertTrue(error.getMessage().toLowerCase()
                .contains("unique"));
    }

    // TE-63: A name over 30 characters must be rejected.
    @Test
    public void sadPlanetCreationNameTooLong() {
        Planet tooLong = new Planet(0, "P".repeat(31), 1);

        SQLException error = Assertions.assertThrows(
                SQLException.class,
                () -> planet.createPlanet(tooLong)
        );

        Assertions.assertTrue(error.getMessage()
                .contains("name_length_check"));
    }

    @ParameterizedTest
    @CsvSource(value = {
            "Planet_- 2%,1,,name_character_check",
            "TestPlanet,1,GIF-Planet.gif,image_type_check",
            "TestPlanet,-1,,foreign"
    })
    public void sadPlanetCreationTests(String name, int ownerId, String filename, String message) {
        try {
            Planet testPlanet = new Planet(0, name, ownerId);

            if (filename != null) {
                String image = Image.convertImageToBase64String(filename);
                testPlanet.setImageData(image);
            }

            SQLException error = Assertions.assertThrows(
                    SQLException.class,
                    () -> planet.createPlanet(testPlanet)
            );
            Assertions.assertTrue(error.getMessage().contains(message));
        } catch (IOException e) {
            Assertions.fail(e.getMessage());
        }
    }

    // TE-66: Deleting an existing planet removes its database row.
    @Test
    public void happyPlanetDeletion() throws SQLException {
        String name = "PlanetToDelete";
        Optional<Planet> created =
                planet.createPlanet(new Planet(0, name, 1));
        Assertions.assertTrue(created.isPresent());

        boolean deleted = planet.deletePlanet(name);

        Assertions.assertTrue(deleted);
        Assertions.assertTrue(planet.readPlanet(name).isEmpty());
    }

    // TE-66: Deleting a name that is not present returns false.
    @Test
    public void sadPlanetDeletionNameNotFound() throws SQLException {
        boolean deleted = planet.deletePlanet("NoSuchPlanet");

        Assertions.assertFalse(deleted);
    }
}
