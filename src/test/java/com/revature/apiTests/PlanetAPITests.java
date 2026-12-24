package com.revature.apiTests;

import io.restassured.filter.session.SessionFilter;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import java.nio.file.Path;
import java.nio.file.Files;
import java.util.Base64;
import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

public class PlanetAPITests extends APITestBase {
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

    @Test
    void getPlanetOwnerId() {
        int ownerID = 1;
        given()
                .filter(session)
                .pathParam("ownerId", ownerID)
        .when()
                .get("/planetarium/user/{ownerId}/planet")
        .then()
                .statusCode(200)
                .body("planetId", everyItem(notNullValue()))
                .body("planetName", everyItem(notNullValue()))
                .body("ownerId", everyItem(notNullValue()))
                .body("ownerId", everyItem(equalTo(ownerID)));
    }

    @Test
    void sadGetPlanetOwnerId() {
        int ownerID = 103;
        given()
                .filter(session)
                .pathParam("ownerId", ownerID)
                .when()
                .get("/planetarium/user/{ownerId}/planet")
                .then()
                .statusCode(200)
                .body("$", hasSize(0));
    }

    @ParameterizedTest
    @CsvSource({
            "P,",
            "Planet00000000000000000000000, jpgExample.jpg",
            "Planet_- 2, pngExample.png"
    })
    void createPlanetValidPaths(String name, String imageFile) throws Exception {
        int ownerID = 1;
        String body;
        if (imageFile == null) {
            body = """
                    {"planetName": "%s", "ownerId": %d}
                    """.formatted(name, ownerID);
        } else {
            byte[] bytes = Files.readAllBytes(Path.of("src/test/resources/TestImages/" + imageFile));
            String image = Base64.getEncoder().encodeToString(bytes);
            body = """
                    {"planetName": "%s", "ownerId": %d, "imageData": "%s"}
                    """.formatted(name, ownerID, image);
        }
        given()
                .filter(session)
                .contentType(ContentType.JSON)
                .body(body)
                .pathParam("ownerId", ownerID)
                .when()
                .post("/planetarium/user/{ownerId}/planet")
                .then()
                .statusCode(201);
    }

    @ParameterizedTest
    @CsvSource({
            "'',1,,Invalid planet name",
            "Planet0000000000000000000000000,1,,Invalid planet name",
            "Planet_- 2%,1,,Invalid planet name",
            "Mars,1,,Invalid planet name",
            "planetTwo,-1,,Invalid owner identifier",
            "PlanetThree,1, GIFExample.gif,Invalid file type"
    })
    void createPlanetInvalidPaths(String name, int id, String imageFile, String expectedMessage) throws Exception {
        String body;
        if (imageFile == null) {
            body = """
                    {"planetName": "%s", "ownerId": %d}
                    """.formatted(name, id);
        } else {
            byte[] bytes = Files.readAllBytes(Path.of("src/test/resources/TestImages/" + imageFile));
            String image = Base64.getEncoder().encodeToString(bytes);
            body = """
                    {"planetName": "%s", "ownerId": %d, "imageData": "%s"}
                    """.formatted(name, id, image);
        }
        given()
                .filter(session)
                .contentType(ContentType.JSON)
                .body(body)
                .pathParam("ownerId", id)
                .when()
                .post("/planetarium/user/{ownerId}/planet")
                .then()
                .statusCode(400)
                .body(equalTo(expectedMessage));

    }

    @Test
    void createPlanetWithoutLoggingIn() {
        int ownerId = 1;
        String body = """
                {"planetName": "TestPlanet", "ownerId": 1}""";

        given()
                .contentType(ContentType.JSON)
                .body(body)
                .pathParam("ownerId", ownerId)
                .when()
                .post("planetarium/user/{ownerId}/planet")
                .then()
                .statusCode(401);
    }

    @Test
    void createPlanetLoggedInAsSomeoneElse() {
        int ownerId = 2;
        String body = """
                {"planetName": "TestPlanet", "ownerId": 2}""";

        given()
                .filter(session)
                .contentType(ContentType.JSON)
                .body(body)
                .pathParam("ownerId", ownerId)
                .when()
                .post("planetarium/user/{ownerId}/planet")
                .then()
                .statusCode(401);
    }

    @Test
    void DeletePlanetValid(){
        given()
                .filter(session)
                .pathParam("ownerId",1)
                .pathParam("identifier","Earth")
        .when()
                .delete("/planetarium/user/{ownerId}/planet/{identifier}")
        .then()
                .statusCode(204);
        //this is an extra check to see if the planet is actually gone
        given()
                .filter(session)
                .pathParam("ownerId",1)
        .when()
                .get("/planetarium/user/{ownerId}/planet/")
        .then()
                .statusCode(200)
                .body("planetName",not(hasItem("Earth")));

    }
    @ParameterizedTest
    @CsvSource({
         "1,Earth2,Invalid planet name",
         "1,Mars,Invalid planet name"
    })
    void DeleteInvalid(int id,String PName, String expectedMessage){
        given()
                .filter(session)
                .pathParam("ownerId",id)
                .pathParam("identifier",PName)
        .when()
                .delete("/planetarium/user/{ownerId}/planet/{identifier}")
        .then()
                .statusCode(400)
                .body(equalTo(expectedMessage));
    }

    @Test
    void DeletePlanetWithoutLogin(){
        given()
                .pathParams("ownerId", 1)
                .pathParam("identifier","Earth")
                .when()
                .delete("/planetarium/user/{ownerId}/planet/{identifier}")
                .then()
                .statusCode(401);
    }

    @Test
    void DeletePlanetBelongingToAnotherUser(){
        given()
                .filter(session)
                .pathParams("ownerId", 2)
                .pathParam("identifier","Mars")
                .when()
                .delete("/planetarium/user/{ownerId}/planet/{identifier}")
                .then()
                .statusCode(401);
    }

}
