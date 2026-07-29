package br.ufms.facom.showtime.integration;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.greaterThanOrEqualTo;

import org.junit.jupiter.api.Test;

import io.quarkus.test.common.QuarkusTestResource;
import io.quarkus.test.junit.QuarkusTest;

@QuarkusTest
@QuarkusTestResource(MongoTestResource.class)
class MyWatchedListIT {

    @Test
    void listsOwnWatchedAndRatedTitlesPaginated() {
        String token = DevTokens.issue("user-history-1", "Ursula");
        String titleId = given().auth().oauth2(token)
                .queryParam("q", "The Matrix")
                .when().get("/api/v1/titles")
                .then().extract().path("items[0].id");

        given().auth().oauth2(token)
                .when().post("/api/v1/titles/" + titleId + "/watch")
                .then().statusCode(200);

        given().auth().oauth2(token)
                .when().get("/api/v1/users/me/watched")
                .then().statusCode(200)
                .body("items.size()", greaterThanOrEqualTo(1))
                .body("items.find { it.titleId == '" + titleId + "' }.titleId", equalTo(titleId));
    }

    @Test
    void emptyHistoryReturnsEmptyListNotError() {
        String token = DevTokens.issue("user-history-2-never-watched-anything", "Vitor");

        given().auth().oauth2(token)
                .when().get("/api/v1/users/me/watched")
                .then().statusCode(200)
                .body("items.size()", equalTo(0));
    }

    @Test
    void missingTokenIsRejected() {
        given()
                .when().get("/api/v1/users/me/watched")
                .then().statusCode(401)
                .contentType("application/problem+json");
    }
}
