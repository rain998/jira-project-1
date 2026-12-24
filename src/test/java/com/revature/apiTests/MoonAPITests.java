package com.revature.apiTests;

import io.restassured.filter.session.SessionFilter;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Base64;

import static io.restassured.RestAssured.given;
import static io.restassured.RestAssured.sessionId;
import static org.hamcrest.Matchers.*;

public class MoonAPITests extends APITestBase{
    private SessionFilter session;
    @BeforeEach
    void resetAndLogin() throws Exception {
        session = new SessionFilter();

        given()
                .filter(session)
                .contentType(ContentType.JSON)
                .body("""
                        {"username": "Batman","password": "Iamthenight1939"}
                        """)
                .when()
                .post("/login")
                .then()
                .statusCode(200);
    }
    int getPlanetId(String planetName,int id){
        return given()
                .filter(session)
                .pathParam("ownerId",id)
        .when()
                .get("/planetarium/user/{ownerId}/planet")
        .then()
                .statusCode(200)
                .extract().path("find{it.planetName== '"+ planetName + "'}.planetId");
    }



    @Test
    void getMoonOwner() {
        int ownerID = 1;
        given()
                .filter(session)
                .pathParam("ownerId", ownerID)
        .when()
                .get("/planetarium/user/{ownerId}/moon")
        .then()
                .statusCode(200)
                .body("moonId", everyItem(notNullValue()))
                .body("moonName", everyItem(notNullValue()))
                .body("ownerId", everyItem(notNullValue()))
                .body("ownerId", everyItem(equalTo(ownerID)));
    }

    @Test
    void sadGetMoonOwner() {
        int ownerId = 103;
        given()
                .filter(session)
                .pathParam("ownerId", ownerId)
                .when()
                .get("/planetarium/user/{ownerId}/moon")
                .then()
                .statusCode(200)
                .body("$", hasSize(0));
    }

    @ParameterizedTest
    @CsvSource({
            "M,",
            "Moon0000000000000000000000000,",
            "Moon_- Two, jpgExample.jpg",
            "MoonThree, pngExample.png"
    })
    void createMoonValidPaths(String name, String imageFile) throws Exception {
        int ownerID = 1;
        int planetID =getPlanetId("Earth",ownerID);
        String body;
        if (imageFile == null) {
            body = """
                    {"moonName": "%s", "ownerId": %d}
                    """.formatted(name, planetID);
        } else {
            byte[] bytes = Files.readAllBytes(Path.of("src/test/resources/TestImages/" + imageFile));
            String image = Base64.getEncoder().encodeToString(bytes);
            body = """
                    {"moonName": "%s", "ownerId": %d, "imageData": "%s"}
                    """.formatted(name, planetID, image);
        }
        given()
                .filter(session)
                .contentType(ContentType.JSON)
                .body(body)
                .pathParam("planetId", planetID)
        .when()
                .post("/planetarium/planet/{planetId}/moon")
        .then()
                .statusCode(201);
    }

    @ParameterizedTest
    @CsvSource({
            "'',1,,Invalid moon name",
            "Moon$,1,,Invalid moon name",
            "Moon000000000000000000000000000,1,,Invalid moon name",
            "Luna,1,,Invalid moon name",
            "moonTwo,-1,,Invalid planet identifier",
            "moonThree,1, GIFExample.gif,Invalid file type"
    })
    void createMoonInvalidPaths(String name, int id, String imageFile, String expectedMessage) throws Exception {
        String body;
        if (imageFile == null) {
            body = """
                    {"moonName": "%s", "ownerId": %d}
                    """.formatted(name, id);
        } else {
            byte[] bytes = Files.readAllBytes(Path.of("src/test/resources/TestImages/" + imageFile));
            String image = Base64.getEncoder().encodeToString(bytes);
            body = """
                    {"moonName": "%s", "ownerId": %d, "imageData": "%s"}
                    """.formatted(name, id, image);
        }
        given()
                .filter(session)
                .contentType(ContentType.JSON)
                .body(body)
                .pathParam("planetId", id)
        .when()
                .post("/planetarium/planet/{planetId}/moon")
        .then()
                .statusCode(400)
                .body(equalTo(expectedMessage));

    }

    @Test
    void createMoonWithoutLoggingIn() {
        int ownerID = 1;
        int planetID =getPlanetId("Earth",ownerID);
        String body = """
                {"moonName": "ABC", "ownerId": 1}""";

        given()
                .contentType(ContentType.JSON)
                .body(body)
                .pathParam("planetId", planetID)
                .when()
                .post("/planetarium/planet/{planetId}/moon")
                .then()
                .statusCode(401);
    }

    @Test
    void createMoonLoggedInAsSomeoneElse() {
        int ownerID = 2;
        int planetID =getPlanetId("Mars",ownerID);
        String body = """
                {"moonName": "ABC", "ownerId": 2}""";

        given()
                .filter(session)
                .contentType(ContentType.JSON)
                .body(body)
                .pathParam("planetId", planetID)
                .when()
                .post("/planetarium/planet/{planetId}/moon")
                .then()
                .statusCode(401);
    }

    @Test
    void DeleteMoonValid(){
        given()
                .filter(session)
                .pathParam("identifier","Luna")
        .when()
                .delete("/planetarium/moon/{identifier}")
        .then()
                .statusCode(204);
        //this is an extra check to see if the planet is actually gone
        given()
                .filter(session)
        .pathParam("ownerId",1)
                .when()
                .get("/planetarium/user/{ownerId}/moon")
        .then()
                .statusCode(200)
                .body("moonName",not(hasItem("Luna")));

    }
    @ParameterizedTest
    @CsvSource({
            "Luna2,Could not delete the moon",
            "Titan,Invalid planet identifier"
    })
    void DeleteMoonInvalid(String PName, String expectedMessage){
        given()
                .filter(session)
                .pathParam("identifier",PName)
        .when()
                .delete("/planetarium/moon/{identifier}")
        .then()
                .statusCode(400)
                .body(equalTo(expectedMessage));
    }
    @Test
    void DeleteMoonWithoutLogin(){
        given()
                .pathParam("identifier","Luna")
                .when()
                .delete("/planetarium/moon/{identifier}")
                .then()
                .statusCode(401);
    }

}
