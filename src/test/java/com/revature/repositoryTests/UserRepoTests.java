package com.revature.repositoryTests;

import com.revature.planetarium.entities.User;
import com.revature.planetarium.repository.user.UserDaoImp;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvFileSource;

import java.io.IOException;
import java.sql.SQLException;
import java.util.Optional;

import static com.revature.planetarium.utility.test.Utility.resetTestDatabase;

public class UserRepoTests {
    // The user class object being tested
    private final UserDaoImp user = new UserDaoImp();

    @BeforeEach
    public void setup() {
        // Reset the database
        try {
            resetTestDatabase();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    // Tests for User creation (TE-61)
    @ParameterizedTest
    @CsvFileSource(resources = "/testData/repoTestData/happyUserCreation.csv", numLinesToSkip = 1)
    public void happyUserCreation(String username, String password) {
        // Test user info
        User testUser = new User(0, username, password);

        try {
            // Calling the method
            var response = user.createUser(testUser);

            // Asserting User object returned with assigned id inside Optional object
            Assertions.assertInstanceOf(Optional.class, response, "Expected response to be an Optional");
            Assertions.assertTrue(response.isPresent(), "Expected response to contain an element");
            var element = response.get();
            Assertions.assertInstanceOf(User.class, element, "Expected response to have a User element");
            Assertions.assertTrue(element.getId() > 0, "Expected element to have an assigned id > 0");
        } catch (SQLException e) {
            Assertions.fail("A SQLException occurred. " + e.getMessage());
        }
    }

    @ParameterizedTest
    @CsvFileSource(resources = "/testData/repoTestData/sadUserCreation.csv", numLinesToSkip = 1)
    public void sadUserCreation(String username, String password, String message) {
        // Test user info
        User testUser = new User(0, username, password);

        // Asserting a SQLException is thrown and the message is correct
        SQLException exception = Assertions.assertThrows(
                SQLException.class,
                () -> user.createUser(testUser)
        );
        Assertions.assertTrue(exception.getMessage().contains(message), "Expected SQL error message to contain match");
    }

    @Test
    public void happyUserRetrieval() {
        // Test user info
        final String USERNAME = "Batman";

        try {
            // Calling the method
            var response = user.findUserByUsername(USERNAME);

            // Asserting User object is returned inside Optional object
            Assertions.assertInstanceOf(Optional.class, response, "Expected response to be an Optional");
            Assertions.assertTrue(response.isPresent(), "Expected response to contain an element");
            Assertions.assertInstanceOf(User.class, response.get(), "Expected response to have a User inside the Optional");
        } catch (SQLException e) {
            Assertions.fail("SQLException occurred: " + e.getMessage());
        }
    }

    @Test
    public void sadUserRetrieval() {
        // Test user info
        final String USERNAME = "Wonder Woman";

        try {
            // Calling the method
            var response = user.findUserByUsername(USERNAME);

            // Asserting an empty Optional is returned
            Assertions.assertInstanceOf(Optional.class, response, "Expected response to be an Optional");
            Assertions.assertTrue(response.isEmpty(), "Expected response to be empty");
        } catch (SQLException e) {
            Assertions.fail("SQLException occurred: " + e.getMessage());
        }
    }
}
