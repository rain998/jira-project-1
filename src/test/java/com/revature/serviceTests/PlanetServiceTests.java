package com.revature.serviceTests;

import com.revature.planetarium.entities.Planet;
import com.revature.planetarium.exceptions.PlanetFail;
import com.revature.planetarium.repository.planet.PlanetDaoImp;
import com.revature.planetarium.service.planet.PlanetServiceImp;
import com.revature.utility.Image;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvFileSource;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import java.io.IOException;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@ExtendWith(MockitoExtension.class)
public class PlanetServiceTests {
    @Mock
    private PlanetDaoImp planetDao;

    @InjectMocks
    private PlanetServiceImp planetService;

    // Tests for Planet Creation (TE-76)--------------------------------------------------------------------------------
    @ParameterizedTest
    @CsvFileSource(resources = "/testData/serviceTestData/happyPlanetCreation.csv", numLinesToSkip = 1)
    public void happyPlanetCreation(String planetName, int ownerId, String filename) {
        try {
            // Initializing test planet
            Planet testPlanet = new Planet(0, planetName, ownerId);

            // Adding image if test data has image
            if (filename != null) {
                String image = Image.convertImageToBase64String(filename);
                testPlanet.setImageData(image);
            }

            // Mocking readPlanet to return an empty Optional since the planet will be new
            Mockito.when(planetDao.readPlanet(planetName)).thenReturn(Optional.empty());
            // Mocking createPlanet to return a Planet within an Optional (the result when a planet is successfully created in DB)
            Mockito.when(planetDao.createPlanet(testPlanet)).thenReturn(Optional.of(testPlanet));

            // Calling the method to be tested
            var response = planetService.createPlanet(ownerId, testPlanet);

            // Asserting the response is true
            Assertions.assertTrue(response, "Expected the return value to be true");
        } catch (IOException e) {
            Assertions.fail("Test Error: Something went wrong when uploading image. " + e.getMessage());
        } catch (SQLException e) {
            Assertions.fail("Test Error: A SQLException occurred. planetDao was not properly stubbed");
        }
    }

    @ParameterizedTest
    @CsvFileSource(resources = "/testData/serviceTestData/sadPlanetCreation.csv", numLinesToSkip = 1)
    public void sadPlanetCreation(String planetName, int ownerId, String filename, String message) {
        // Checking if planetName is null
        if (planetName == null) {
            planetName = "";
        }

        // Initializing test planet
        Planet testPlanet = new Planet(0, planetName, ownerId);

        // Initializing constant of the current owner (used to check if ownerId parameter and OWNER matches)
        final int OWNER = 1;

        try {
            // Adding image if test data has image
            if (filename != null) {
                String image = Image.convertImageToBase64String(filename);
                testPlanet.setImageData(image);
            }

            // Mocking readPlanet to return an Optional
            Mockito.lenient().when(planetDao.readPlanet(planetName)).thenAnswer(invocation -> {
                // Getting the planet name from method invocation
                String name = invocation.getArgument(0);

                // Checking name. If the name matches a seed planet, return the seed planet object
                //  because it already exists in the database
                if (name.equals("Mars")) {
                    Planet mars = new Planet(2, "Mars", 2);
                    return Optional.of(mars);
                } else if (name.equals("Earth")) {
                    Planet earth = new Planet(1, "Earth", 1);
                    return Optional.of(earth);
                } else {
                    // Otherwise, the planet is a new entry so it shouldn't exist in the database
                    return Optional.empty();
                }
            });

            // Calling the method and expecting a PlanetFail exception
            PlanetFail exception = Assertions.assertThrows(
                    PlanetFail.class,
                    () -> planetService.createPlanet(OWNER, testPlanet)
            );

            // Asserting the error message is correct
            Assertions.assertEquals(message, exception.getMessage(), "Expected error message to match");
        } catch (IOException e) {
            Assertions.fail("Test Error: Something went wrong when uploading image. " + e.getMessage());
        } catch (SQLException e) {
            Assertions.fail("Test Error: A SQLException occurred. planetDao was not properly stubbed");
        }
    }

    // This tests for all validation passing but the DAO does not return a planet object
    @Test
    public void sadPlanetCreation2() {
        // Initializing test planet
        Planet testPlanet = new Planet(0, "Cybertron", 1);

        try {
            // Mocking readPlanet to return an empty Optional since the planet will be new
            Mockito.when(planetDao.readPlanet("Cybertron")).thenReturn(Optional.empty());
            // Mocking createPlanet to return an empty Optional
            Mockito.when(planetDao.createPlanet(testPlanet)).thenReturn(Optional.empty());

            // Calling the method and expecting a PlanetFail exception
            PlanetFail exception = Assertions.assertThrows(
                    PlanetFail.class,
                    () -> planetService.createPlanet(1, testPlanet)
            );

            // Asserting the error message is correct
            Assertions.assertEquals("Failed to create Planet", exception.getMessage(), "Expected error message to match");
        } catch (SQLException e) {
            Assertions.fail("A SQLException occurred. " + e.getMessage());
        }
    }

    // Tests for Planet Retrieval for User (TE-77)----------------------------------------------------------------------
    @Test
    public void happyPlanetRetrievalForUser() {
        // Initializing test data
        List<Planet> planets = new ArrayList<>();
        Planet testPlanet = new Planet(1, "Earth", 1);
        planets.add(testPlanet);

        // User ID to test for
        final int OWNER_ID = 1;

        try {

            // Mocking readPlanetsByOwner to return a Planet within an ArrayList
            Mockito.when(planetDao.readPlanetsByOwner(OWNER_ID)).thenReturn(planets);

            // Calling the method
            var response = planetService.selectByOwner(OWNER_ID);

            // Asserting Planet object is returned inside an ArrayList
            Assertions.assertInstanceOf(ArrayList.class, response, "Expected response to be an ArrayList");
            Assertions.assertFalse(response.isEmpty(), "Expected response to contain an element");
            Assertions.assertInstanceOf(Planet.class, response.getFirst(), "Expected response to contain Planet objects");
        } catch (SQLException e) {
            Assertions.fail("A SQLException occurred. Planet DAO was not properly stubbed.");
        }
    }

    @Test
    public void sadPlanetRetrievalForUser() {
        // User ID to test for
        final int OWNER_ID = 103;

        try {
            // Mocking readPlanetsByOwner to return an empty List
            Mockito.when(planetDao.readPlanetsByOwner(OWNER_ID)).thenReturn(List.of());

            // Calling the method
            var response = planetService.selectByOwner(OWNER_ID);

            // Asserting an empty List object returned
            Assertions.assertInstanceOf(List.class, response, "Expected response to be a List");
            Assertions.assertTrue(response.isEmpty(), "Expected response to be empty");
        } catch (SQLException e) {
            Assertions.fail("A SQLException occurred. Planet DAO was not properly stubbed.");
        }
    }

    // Tests for Planet Deletion (TE-78)--------------------------------------------------------------------------------
    @Test
    public void happyPlanetDeletion() {
        // Initializing test data
        final int OWNER_ID = 1;
        final String PLANET_NAME = "Earth";
        List<Planet> planetList = new ArrayList<>();
        Planet testPlanet = new Planet(1, "Earth", 1);
        planetList.add(testPlanet);

        try {
            // Mocking readPlanetsByOwner to return a planet within an ArrayList
            Mockito.when(planetDao.readPlanetsByOwner(OWNER_ID)).thenReturn(planetList);
            // Mocking deletePlanet to return true (simulating the planet has successfully been removed from database)
            Mockito.when(planetDao.deletePlanet(PLANET_NAME)).thenReturn(true);

            // Calling the method
            var response = planetService.deletePlanet(OWNER_ID, PLANET_NAME);

            // Asserting the response is true
            Assertions.assertTrue(response, "Expected response to be true");
        } catch (SQLException e) {
            Assertions.fail("A SQLException occurred. Planet DAO was not properly stubbed.");
        }
    }

    // This tests for planet name not existing
    @Test
    public void sadPlanetDeletion1() {
        // Initializing test data
        final int OWNER_ID = 1;
        final String PLANET_NAME = "Jakku";
        List<Planet> planetList = new ArrayList<>();
        Planet testPlanet = new Planet(1, "Earth", 1);
        planetList.add(testPlanet);

        try {
            // Mocking readPlanetsByOwner to return an ArrayList of Planets
            Mockito.when(planetDao.readPlanetsByOwner(OWNER_ID)).thenReturn(planetList);

            // Asserting a PlanetFail exception is thrown when the method is called
            PlanetFail exception = Assertions.assertThrows(
                    PlanetFail.class,
                    () -> planetService.deletePlanet(OWNER_ID, PLANET_NAME)
            );
            // Asserting the error message is correct
            Assertions.assertEquals("Invalid planet name", exception.getMessage());
        } catch (SQLException e) {
            Assertions.fail("A SQLException occurred. Planet DAO was not properly stubbed.");
        }
    }

    // This tests for invalid planet ownership
    @Test
    public void sadPlanetDeletion2() {
        // Initializing test data
        final int OWNER_ID = 1;
        final String PLANET_NAME = "Mars";

        List<Planet> planetList = new ArrayList<>();
        Planet testPlanet = new Planet(1, "Earth", 1);
        planetList.add(testPlanet);

        try {
            // Mocking readPlanetsByOwner to return an ArrayList of Planets
            Mockito.when(planetDao.readPlanetsByOwner(OWNER_ID)).thenReturn(planetList);

            // Asserting a PlanetFail exception is thrown when the method is called
            PlanetFail exception = Assertions.assertThrows(
                    PlanetFail.class,
                    () -> planetService.deletePlanet(OWNER_ID, PLANET_NAME)
            );
            // Asserting the error message is correct
            Assertions.assertEquals("Invalid planet name", exception.getMessage());
        } catch (SQLException e) {
            Assertions.fail("A SQLException occurred. Planet DAO was not properly stubbed.");
        }
    }

    // This tests for all validations passing but DAO returning false
    @Test
    public void sadPlanetDeletion3() {
        // Initializing test data
        final int OWNER_ID = 1;
        final String PLANET_NAME = "Earth";
        List<Planet> planetList = new ArrayList<>();
        Planet testPlanet = new Planet(1, "Earth", 1);
        planetList.add(testPlanet);

        try {
            // Mocking readPlanetsByOwner to return an ArrayList of Planets
            Mockito.when(planetDao.readPlanetsByOwner(OWNER_ID)).thenReturn(planetList);
            // Mocking deletePlanet to return true (simulating the planet has successfully been removed from database)
            Mockito.when(planetDao.deletePlanet(PLANET_NAME)).thenReturn(false);

            // Asserting a PlanetFail exception is thrown when the method is called
            PlanetFail exception = Assertions.assertThrows(
                    PlanetFail.class,
                    () -> planetService.deletePlanet(OWNER_ID, PLANET_NAME)
            );
            // Asserting the error message is correct
            Assertions.assertEquals("Could not delete the planet", exception.getMessage());
        } catch (SQLException e) {
            Assertions.fail("A SQLException occurred. Planet DAO was not properly stubbed.");
        }
    }

    // This tests for the owner not existing (edge case)
    @Test
    public void sadPlanetDeletion4() {
        // Initializing test data
        final int OWNER_ID = 103;
        final String PLANET_NAME = "ZDR";

        try {
            // Mocking readPlanetsByOwner to return an empty List
            Mockito.when(planetDao.readPlanetsByOwner(OWNER_ID)).thenReturn(List.of());

            // Asserting a PlanetFail exception is thrown when the method is called
            PlanetFail exception = Assertions.assertThrows(
                    PlanetFail.class,
                    () -> planetService.deletePlanet(OWNER_ID, PLANET_NAME)
            );
            // Asserting the error message is correct
            Assertions.assertEquals("Invalid planet name", exception.getMessage());
        } catch (SQLException e) {
            Assertions.fail("A SQLException occurred. Planet DAO was not properly stubbed.");
        }
    }
}
