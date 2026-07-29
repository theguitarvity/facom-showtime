package br.ufms.facom.showtime.integration;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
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
class RateTitleIT {

    @Inject
    MongoDatabase database;

    @Test
    void firstRatingSucceedsAndIsAudited() {
        String userId = "user-rate-1";
        String token = DevTokens.issue(userId, "Helena");
        String titleId = watchedTitleId(token, "Parasite");

        given().auth().oauth2(token).contentType("application/json")
                .body("{\"rating\":5,\"review\":\"Obra-prima.\"}")
                .when().put("/api/v1/titles/" + titleId + "/rating")
                .then().statusCode(200)
                .body("rating", equalTo(5))
                .body("review", equalTo("Obra-prima."));

        Document auditEvent = database.getCollection("audit_events")
                .find(Filters.and(
                        Filters.eq("entityType", "Watch"),
                        Filters.eq("actorUserId", userId),
                        Filters.eq("action", "UPDATED")))
                .first();
        assertNotNull(auditEvent, "expected an UPDATED AuditEvent for the rating");
        assertNotNull(auditEvent.getDate("timestamp"));
    }

    @Test
    void ratingWithoutWatchingFirstIsRejected() {
        String token = DevTokens.issue("user-rate-2", "Igor");
        String titleId = anyTitleId(token);

        given().auth().oauth2(token).contentType("application/json")
                .body("{\"rating\":4,\"review\":\"x\"}")
                .when().put("/api/v1/titles/" + titleId + "/rating")
                .then().statusCode(409)
                .contentType("application/problem+json");
    }

    @Test
    void ratingNonExistentTitleIsRejected() {
        String token = DevTokens.issue("user-rate-3", "Julia");

        given().auth().oauth2(token).contentType("application/json")
                .body("{\"rating\":4,\"review\":\"x\"}")
                .when().put("/api/v1/titles/000000000000000000000000/rating")
                .then().statusCode(404)
                .contentType("application/problem+json");
    }

    @Test
    void resubmittingTheSameRatingIsIdempotentNotDuplicated() {
        String token = DevTokens.issue("user-rate-4", "Kaio");
        String titleId = watchedTitleId(token, "The Wire");

        for (int i = 0; i < 2; i++) {
            given().auth().oauth2(token).contentType("application/json")
                    .body("{\"rating\":3,\"review\":\"Bom.\"}")
                    .when().put("/api/v1/titles/" + titleId + "/rating")
                    .then().statusCode(200);
        }

        long count = database.getCollection("watches")
                .countDocuments(Filters.and(Filters.eq("userId", "user-rate-4"), Filters.eq("titleId", titleId)));
        assertEquals(1, count, "resubmitting the same rating must not create a duplicate Watch");
    }

    @Test
    void concurrentRatingRequestsDoNotDuplicateOrCorrupt() throws Exception {
        String userId = "user-rate-5";
        String token = DevTokens.issue(userId, "Léo");
        String titleId = watchedTitleId(token, "Spirited Away");

        Runnable submit = () -> given().auth().oauth2(token).contentType("application/json")
                .body("{\"rating\":4,\"review\":\"Concurrent review.\"}")
                .when().put("/api/v1/titles/" + titleId + "/rating")
                .then().statusCode(200);

        Thread t1 = new Thread(submit);
        Thread t2 = new Thread(submit);
        t1.start();
        t2.start();
        t1.join();
        t2.join();

        long count = database.getCollection("watches")
                .countDocuments(Filters.and(Filters.eq("userId", userId), Filters.eq("titleId", titleId)));
        assertEquals(1, count, "concurrent identical rating requests must not create duplicate/inconsistent records");
    }

    @Test
    void reviewerDisplayNameMatchesTokenClaim() {
        String token = DevTokens.issue("user-rate-6", "Mariana Souza");
        String titleId = watchedTitleId(token, "The Matrix");

        given().auth().oauth2(token).contentType("application/json")
                .body("{\"rating\":5,\"review\":\"Muito bom.\"}")
                .when().put("/api/v1/titles/" + titleId + "/rating")
                .then().statusCode(200);

        given().auth().oauth2(token)
                .when().get("/api/v1/titles/" + titleId + "/ratings")
                .then().statusCode(200)
                .body("reviews.find { it.rating == 5 }.reviewerDisplayName", equalTo("Mariana Souza"));
    }

    @Test
    void differentUsersRatingsAreIsolated() {
        String tokenA = DevTokens.issue("user-rate-7a", "Nina");
        String tokenB = DevTokens.issue("user-rate-7b", "Otto");
        String titleId = watchedTitleId(tokenA, "Breaking Bad");
        watchedTitleId(tokenB, "Breaking Bad");

        given().auth().oauth2(tokenA).contentType("application/json")
                .body("{\"rating\":5,\"review\":\"A's review.\"}")
                .when().put("/api/v1/titles/" + titleId + "/rating")
                .then().statusCode(200);

        given().auth().oauth2(tokenB).contentType("application/json")
                .body("{\"rating\":2,\"review\":\"B's review.\"}")
                .when().put("/api/v1/titles/" + titleId + "/rating")
                .then().statusCode(200);

        String aRating = given().auth().oauth2(tokenA)
                .when().get("/api/v1/users/me/watched")
                .then().extract().path("items.find { it.titleId == '" + titleId + "' }.rating.toString()");

        assertNotEquals("2", aRating, "user A's rating must not be affected by user B's rating for the same title");
    }

    @Test
    void missingTokenIsRejected() {
        given().contentType("application/json")
                .body("{\"rating\":5,\"review\":\"x\"}")
                .when().put("/api/v1/titles/000000000000000000000000/rating")
                .then().statusCode(401)
                .contentType("application/problem+json");
    }

    private String watchedTitleId(String token, String titleName) {
        String titleId = anyTitleIdByName(token, titleName);
        given().auth().oauth2(token)
                .when().post("/api/v1/titles/" + titleId + "/watch")
                .then().statusCode(200);
        return titleId;
    }

    private String anyTitleIdByName(String token, String titleName) {
        return given().auth().oauth2(token)
                .queryParam("q", titleName)
                .when().get("/api/v1/titles")
                .then().extract().path("items[0].id");
    }

    private String anyTitleId(String token) {
        return given().auth().oauth2(token)
                .queryParam("size", 1)
                .when().get("/api/v1/titles")
                .then().extract().path("items[0].id");
    }
}
