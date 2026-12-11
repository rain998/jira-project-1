package com.revature.repositoryTests;

import com.revature.planetarium.entities.Planet;
import com.revature.planetarium.repository.planet.PlanetDaoImp;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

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
}
