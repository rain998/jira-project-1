package com.revature.apiTests;

import com.revature.planetarium.utility.test.Utility;
import com.revature.systemTests.hooks.Hooks;
import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvFileSource;
import org.junit.jupiter.params.provider.CsvSource;
import io.restassured.filter.session.SessionFilter;

import static io.restassured.RestAssured.given;
import static io.restassured.RestAssured.sessionId;
import static org.hamcrest.Matchers.*;

public class UserAPITests {
    @BeforeAll
    static void setup(){
        RestAssured.baseURI ="http://localhost:8080";
        Hooks.startApp();
    }
    @BeforeEach
    void resetDB() throws Exception{
        Utility.resetTestDatabase();
    }
    @AfterAll
    static void stop(){
        Hooks.stopApp();
    }

    @Test
    void loginWithValidCredentials(){
        String body = """
            {"username": "Batman", "password": "Iamthenight1939"}""";

        given()
                .contentType(ContentType.JSON)
                .body(body)
        .when()
                .post("/login")
        .then()
                .statusCode(200)
                .body("id",notNullValue())
                .body("username",equalTo("Batman"))
                .body("password",nullValue());
    }
    @ParameterizedTest
    @CsvSource({
            "Batman, WrongPassword",
            "WrongUser, Iamthenight1939"
    })

    void loginWithInvalidCredentials(String user, String pass){
        String body = """
            {"username": "%s", "password": "%s"}""".formatted(user,pass);
        given()
                .contentType(ContentType.JSON)
                .body(body)
        .when()
                .post("/login")
        .then()
                .statusCode(400)
                .body(equalTo("Invalid credentials"));

    }
    @ParameterizedTest
    @CsvSource({
            "%NewUser2, Password123, Invalid username",
            "NewUser3, %Password123, Invalid password"
    })
    void badRegistrationAPITest(String user, String pass, String expectedMessage){
        String body = """
                {"username": "%s", "password": "%s"}""".formatted(user,pass);
        given()
                .contentType(ContentType.JSON)
                .body(body)
        .when()
                .post("/register")
        .then()
                .statusCode(400)
                .body(equalTo(expectedMessage));
    }
    @Test
    void goodRegistrationAPITest(){
        String body = """
            {"username": "UserName4", "password": "Password123"}
            """;
        given()
                .contentType(ContentType.JSON)
                .body(body)
        .when()
                .post("/register")
        .then()
                .statusCode(201)
                .body(equalTo("User created successfully"));
    }
    @Test
    void logoutAPITest(){
        SessionFilter session = new SessionFilter();
        String body = """
                {"username": "Batman", "password": "Iamthenight1939"}
                """;

        given()
                .filter(session)
                .contentType(ContentType.JSON)
                .body(body)
        .when()
                .post("/login")
        .then()
                .statusCode(200);
        given()
                .filter(session)
        .when()
                .post("/logout")
        .then()
                .statusCode(401)
                .body(equalTo("Logged out"));

    }
}
