package br.ufms.facom.showtime.integration;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;

import org.junit.jupiter.api.Test;

import io.quarkus.test.common.QuarkusTestResource;
import io.quarkus.test.junit.QuarkusTest;

@QuarkusTest
@QuarkusTestResource(MongoTestResource.class)
class CatalogDetailIT {

    @Test
    void returnsFullDetailForExistingTitle() {
        String token = DevTokens.issue("user-detail-1", "Diego");

        String titleId = given().auth().oauth2(token)
                .queryParam("q", "The Matrix")
                .when().get("/api/v1/titles")
                .then().statusCode(200)
                .extract().path("items[0].id");

        given().auth().oauth2(token)
                .when().get("/api/v1/titles/" + titleId)
                .then().statusCode(200)
                .body("name", equalTo("The Matrix"))
                .body("type", equalTo("MOVIE"))
                .body("releaseYear", equalTo(1999));
    }

    @Test
    void returns404ForNonExistentTitle() {
        String token = DevTokens.issue("user-detail-2", "Eva");

        given().auth().oauth2(token)
                .when().get("/api/v1/titles/000000000000000000000000")
                .then().statusCode(404)
                .contentType("application/problem+json");
    }

    @Test
    void missingTokenIsRejected() {
        given()
                .when().get("/api/v1/titles/000000000000000000000000")
                .then().statusCode(401)
                .contentType("application/problem+json");
    }
}
