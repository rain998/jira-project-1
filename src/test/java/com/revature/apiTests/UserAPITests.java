package com.revature.apiTests;

import io.restassured.http.ContentType;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import io.restassured.filter.session.SessionFilter;
import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

public class UserAPITests extends APITestBase{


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
            "Thisusernameiswayyyyyyyyyyyyyyyytolong,Password123,Invalid username",
            "Ab3_,Password123,Invalid username",
            ",Password123,Invalid username",
            "1User,Password123,Invalid username",
            "Batman,Password123,Invalid username",
            "Newuser99,Thispasswordiswayyyyyyyyyyyyyyytoolong123, Invalid password",
            "NewUser4,Pas0,Invalid password",
            "NewUser5,PASSW0RD, Invalid password",
            "NewUser5,1Password, Invalid password",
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
    @ParameterizedTest
    @CsvSource({
            "Ab3_-,Password123",
            "Ab3_-0000000000000000000000000,Password123",
            "Username,Pass0",
            "Username,Password-_00000000000000000000"
    })
    void goodRegistrationAPITest(String username, String password){
        String body = """
            {"username": "%s", "password": "%s"}
            """.formatted(username,password);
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
