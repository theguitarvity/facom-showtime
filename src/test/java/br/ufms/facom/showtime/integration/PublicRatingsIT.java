package br.ufms.facom.showtime.integration;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.everyItem;
import static org.hamcrest.Matchers.hasKey;
import static org.hamcrest.Matchers.not;

import java.util.List;
import java.util.UUID;

import org.bson.Document;
import org.junit.jupiter.api.Test;

import com.mongodb.client.MongoDatabase;

import io.quarkus.test.common.QuarkusTestResource;
import io.quarkus.test.junit.QuarkusTest;

import jakarta.inject.Inject;

/**
 * Uses a freshly-inserted, uniquely-named title per test (rather than the
 * shared catalog seed) so exact count/average/order assertions can't be
 * contaminated by other integration test classes rating the same seeded
 * titles in the shared test database.
 */
@QuarkusTest
@QuarkusTestResource(MongoTestResource.class)
class PublicRatingsIT {

    @Inject
    MongoDatabase database;

    @Test
    void averageAndReviewsReflectAllUsersRatings() {
        String tokenA = DevTokens.issue("user-public-1a", "Wesley");
        String tokenB = DevTokens.issue("user-public-1b", "Wesley Real Name");
        String titleId = insertTestTitle();

        watchAndRate(tokenA, titleId, 4, "Bom.");
        watchAndRate(tokenB, titleId, 2, "Regular.");

        given().auth().oauth2(tokenA)
                .when().get("/api/v1/titles/" + titleId + "/ratings")
                .then().statusCode(200)
                .body("averageRating", equalTo(3.0f))
                .body("reviews.size()", equalTo(2));
    }

    @Test
    void reviewsNeverExposeUserIdOrEmail() {
        String token = DevTokens.issue("user-public-2", "Xavier");
        String titleId = insertTestTitle();

        watchAndRate(token, titleId, 5, "Otimo.");

        given().auth().oauth2(token)
                .when().get("/api/v1/titles/" + titleId + "/ratings")
                .then().statusCode(200)
                .body("reviews", everyItem(not(hasKey("userId"))))
                .body("reviews", everyItem(not(hasKey("email"))))
                .body("reviews.reviewerDisplayName", org.hamcrest.Matchers.hasItem("Xavier"));
    }

    @Test
    void reviewerDisplayNameMatchesTokenClaimUsedAtRatingTime() {
        String token = DevTokens.issue("user-public-3", "Yasmin Costa");
        String titleId = insertTestTitle();

        watchAndRate(token, titleId, 5, "Linda animacao.");

        given().auth().oauth2(token)
                .when().get("/api/v1/titles/" + titleId + "/ratings")
                .then().statusCode(200)
                .body("reviews[0].reviewerDisplayName", equalTo("Yasmin Costa"));
    }

    @Test
    void noRatingsYetReturnsEmptyListAndNoAverage() {
        String token = DevTokens.issue("user-public-4", "Zeca");
        String titleId = insertTestTitle();

        given().auth().oauth2(token)
                .when().get("/api/v1/titles/" + titleId + "/ratings")
                .then().statusCode(200)
                .body("reviews.size()", equalTo(0))
                .body("averageRating", equalTo(null));
    }

    @Test
    void missingTokenIsRejected() {
        given()
                .when().get("/api/v1/titles/000000000000000000000000/ratings")
                .then().statusCode(401)
                .contentType("application/problem+json");
    }

    private void watchAndRate(String token, String titleId, int rating, String review) {
        given().auth().oauth2(token)
                .when().post("/api/v1/titles/" + titleId + "/watch")
                .then().statusCode(200);
        given().auth().oauth2(token).contentType("application/json")
                .body("{\"rating\":" + rating + ",\"review\":\"" + review + "\"}")
                .when().put("/api/v1/titles/" + titleId + "/rating")
                .then().statusCode(200);
    }

    private String insertTestTitle() {
        Document doc = new Document()
                .append("name", "Test Title " + UUID.randomUUID())
                .append("type", "MOVIE")
                .append("synopsis", "Fixture title for PublicRatingsIT.")
                .append("releaseYear", 2000)
                .append("genres", List.of("Test"));
        database.getCollection("titles").insertOne(doc);
        return doc.getObjectId("_id").toHexString();
    }
}
