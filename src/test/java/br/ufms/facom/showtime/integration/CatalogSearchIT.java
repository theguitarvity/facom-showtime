package br.ufms.facom.showtime.integration;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.greaterThanOrEqualTo;
import static org.hamcrest.Matchers.lessThanOrEqualTo;

import org.junit.jupiter.api.Test;

import io.quarkus.test.common.QuarkusTestResource;
import io.quarkus.test.junit.QuarkusTest;

@QuarkusTest
@QuarkusTestResource(MongoTestResource.class)
class CatalogSearchIT {

    @Test
    void searchesByNameFilterAndPagination() {
        String token = DevTokens.issue("user-catalog-1", "Ana");

        given().auth().oauth2(token)
                .queryParam("q", "Matrix")
                .when().get("/api/v1/titles")
                .then().statusCode(200)
                .body("items.size()", greaterThanOrEqualTo(1))
                .body("items[0].name", equalTo("The Matrix"));

        given().auth().oauth2(token)
                .queryParam("type", "SERIES")
                .when().get("/api/v1/titles")
                .then().statusCode(200)
                .body("items.type", org.hamcrest.Matchers.everyItem(equalTo("SERIES")));

        given().auth().oauth2(token)
                .queryParam("genre", "Drama")
                .when().get("/api/v1/titles")
                .then().statusCode(200)
                .body("items.genres", org.hamcrest.Matchers.hasItem(org.hamcrest.Matchers.hasItem("Drama")));
    }

    @Test
    void oversizedSizeParamIsClampedNotRejected() {
        String token = DevTokens.issue("user-catalog-2", "Bia");

        given().auth().oauth2(token)
                .queryParam("size", 1000)
                .when().get("/api/v1/titles")
                .then().statusCode(200)
                .body("size", lessThanOrEqualTo(100));
    }

    @Test
    void emptySearchReturnsEmptyListNotError() {
        String token = DevTokens.issue("user-catalog-3", "Caio");

        given().auth().oauth2(token)
                .queryParam("q", "no-such-title-xyz")
                .when().get("/api/v1/titles")
                .then().statusCode(200)
                .body("items.size()", equalTo(0));
    }

    @Test
    void missingTokenIsRejected() {
        given()
                .when().get("/api/v1/titles")
                .then().statusCode(401)
                .contentType("application/problem+json");
    }

    @Test
    void malformedTokenIsRejected() {
        given().header("Authorization", "Bearer not-a-real-jwt")
                .when().get("/api/v1/titles")
                .then().statusCode(401)
                .contentType("application/problem+json");
    }
}
