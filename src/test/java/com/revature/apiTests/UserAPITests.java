package com.revature.apiTests;

import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

public class UserAPITests {
    @BeforeAll
    static void setup(){
        RestAssured.baseURI ="http://localhost:8080";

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
}
