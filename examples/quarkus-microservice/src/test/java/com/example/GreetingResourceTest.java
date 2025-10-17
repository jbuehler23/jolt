package com.example;

import io.quarkus.test.junit.QuarkusTest;
import io.restassured.RestAssured;
import org.junit.jupiter.api.Test;

import static org.hamcrest.CoreMatchers.containsString;

@QuarkusTest
class GreetingResourceTest {

    @Test
    void testHelloEndpoint() {
        RestAssured.given()
            .when().get("/api/hello")
            .then()
            .statusCode(200)
            .body(containsString("Hello"));
    }

    @Test
    void testHealthEndpoint() {
        RestAssured.given()
            .when().get("/api/health")
            .then()
            .statusCode(200)
            .body(containsString("UP"));
    }
}
