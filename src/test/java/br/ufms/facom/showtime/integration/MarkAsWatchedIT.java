package br.ufms.facom.showtime.integration;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.notNullValue;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import org.bson.Document;
import org.junit.jupiter.api.Test;

import com.mongodb.client.MongoDatabase;
import com.mongodb.client.model.Filters;

import io.quarkus.test.common.QuarkusTestResource;
import io.quarkus.test.junit.QuarkusTest;

import jakarta.inject.Inject;

@QuarkusTest
@QuarkusTestResource(MongoTestResource.class)
class MarkAsWatchedIT {

    @Inject
    MongoDatabase database;

    @Test
    void markingAsWatchedIsIdempotentAndAudited() {
        String userId = "user-watch-1";
        String token = DevTokens.issue(userId, "Fabio");
        String titleId = given().auth().oauth2(token)
                .queryParam("q", "Breaking Bad")
                .when().get("/api/v1/titles")
                .then().extract().path("items[0].id");

        given().auth().oauth2(token)
                .when().post("/api/v1/titles/" + titleId + "/watch")
                .then().statusCode(200)
                .body("titleId", equalTo(titleId))
                .body("watchedAt", notNullValue())
                .body("rating", equalTo(null));

        Document auditEvent = database.getCollection("audit_events")
                .find(Filters.and(
                        Filters.eq("entityType", "Watch"),
                        Filters.eq("actorUserId", userId),
                        Filters.eq("action", "CREATED")))
                .first();
        assertNotNull(auditEvent, "expected a CREATED AuditEvent for the mark-as-watched action");
        assertNotNull(auditEvent.getDate("timestamp"));

        String firstWatchedAt = given().auth().oauth2(token)
                .when().post("/api/v1/titles/" + titleId + "/watch")
                .then().statusCode(200)
                .extract().path("watchedAt");

        String secondWatchedAt = given().auth().oauth2(token)
                .when().post("/api/v1/titles/" + titleId + "/watch")
                .then().statusCode(200)
                .extract().path("watchedAt");

        assertEquals(firstWatchedAt, secondWatchedAt,
                "repeating mark-as-watched must not change watchedAt (idempotent, FR-004)");
    }

    @Test
    void returns404ForNonExistentTitle() {
        String token = DevTokens.issue("user-watch-2", "Gabi");

        given().auth().oauth2(token)
                .when().post("/api/v1/titles/000000000000000000000000/watch")
                .then().statusCode(404)
                .contentType("application/problem+json");
    }

    @Test
    void missingTokenIsRejected() {
        given()
                .when().post("/api/v1/titles/000000000000000000000000/watch")
                .then().statusCode(401)
                .contentType("application/problem+json");
    }
}
