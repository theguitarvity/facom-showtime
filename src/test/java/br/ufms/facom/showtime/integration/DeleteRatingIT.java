package br.ufms.facom.showtime.integration;

import static io.restassured.RestAssured.given;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

import org.bson.Document;
import org.junit.jupiter.api.Test;

import com.mongodb.client.MongoDatabase;
import com.mongodb.client.model.Filters;

import io.quarkus.test.common.QuarkusTestResource;
import io.quarkus.test.junit.QuarkusTest;

import jakarta.inject.Inject;

@QuarkusTest
@QuarkusTestResource(MongoTestResource.class)
class DeleteRatingIT {

    @Inject
    MongoDatabase database;

    @Test
    void deletingRatingKeepsWatchedRecord() {
        String userId = "user-delete-1";
        String token = DevTokens.issue(userId, "Sofia");
        String titleId = watchedTitleId(token, "The Matrix");

        given().auth().oauth2(token).contentType("application/json")
                .body("{\"rating\":4,\"review\":\"Boa.\"}")
                .when().put("/api/v1/titles/" + titleId + "/rating")
                .then().statusCode(200);

        given().auth().oauth2(token)
                .when().delete("/api/v1/titles/" + titleId + "/rating")
                .then().statusCode(204);

        Document watch = database.getCollection("watches")
                .find(Filters.and(Filters.eq("userId", userId), Filters.eq("titleId", titleId)))
                .first();
        assertNotNull(watch, "the Watch record itself must survive rating deletion");
        assertNotNull(watch.getDate("watchedAt"));
        assertNull(watch.getInteger("rating"));
        assertNull(watch.getString("review"));

        Document auditEvent = database.getCollection("audit_events")
                .find(Filters.and(
                        Filters.eq("entityType", "Watch"),
                        Filters.eq("actorUserId", userId),
                        Filters.eq("action", "UPDATED")))
                .sort(new Document("timestamp", -1))
                .first();
        assertNotNull(auditEvent, "deleting a rating must also produce an AuditEvent");
    }

    @Test
    void deletingWhenNoWatchExistsReturns404() {
        String token = DevTokens.issue("user-delete-2", "Tiago");
        String titleId = given().auth().oauth2(token)
                .queryParam("q", "The Wire")
                .when().get("/api/v1/titles")
                .then().extract().path("items[0].id");

        given().auth().oauth2(token)
                .when().delete("/api/v1/titles/" + titleId + "/rating")
                .then().statusCode(404)
                .contentType("application/problem+json");
    }

    @Test
    void missingTokenIsRejected() {
        given()
                .when().delete("/api/v1/titles/000000000000000000000000/rating")
                .then().statusCode(401)
                .contentType("application/problem+json");
    }

    private String watchedTitleId(String token, String titleName) {
        String titleId = given().auth().oauth2(token)
                .queryParam("q", titleName)
                .when().get("/api/v1/titles")
                .then().extract().path("items[0].id");
        given().auth().oauth2(token)
                .when().post("/api/v1/titles/" + titleId + "/watch")
                .then().statusCode(200);
        return titleId;
    }
}
