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

    // You can add more tests below
}
