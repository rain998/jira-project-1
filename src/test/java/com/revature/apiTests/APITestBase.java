package com.revature.apiTests;

import com.revature.planetarium.utility.test.Utility;
import com.revature.systemTests.hooks.Hooks;
import io.restassured.RestAssured;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;

public class APITestBase {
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
}
