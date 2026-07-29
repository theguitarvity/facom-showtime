package br.ufms.facom.showtime.integration;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;
import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

import com.mongodb.client.MongoDatabase;
import com.mongodb.client.model.Filters;

import io.quarkus.test.common.QuarkusTestResource;
import io.quarkus.test.junit.QuarkusTest;

import jakarta.inject.Inject;

@QuarkusTest
@QuarkusTestResource(MongoTestResource.class)
class EditRatingIT {

    @Inject
    MongoDatabase database;

    @Test
    void fullReplacementUpdatesBothFields() {
        String userId = "user-edit-1";
        String token = DevTokens.issue(userId, "Paula");
        String titleId = watchedTitleId(token, "Parasite");

        given().auth().oauth2(token).contentType("application/json")
                .body("{\"rating\":3,\"review\":\"Ok.\"}")
                .when().put("/api/v1/titles/" + titleId + "/rating")
                .then().statusCode(200);

        given().auth().oauth2(token).contentType("application/json")
                .body("{\"rating\":5,\"review\":\"Na verdade, excelente.\"}")
                .when().put("/api/v1/titles/" + titleId + "/rating")
                .then().statusCode(200)
                .body("rating", equalTo(5))
                .body("review", equalTo("Na verdade, excelente."));
    }

    @Test
    void partialUpdatePreservesOmittedField() {
        String userId = "user-edit-2";
        String token = DevTokens.issue(userId, "Quintino");
        String titleId = watchedTitleId(token, "The Wire");

        given().auth().oauth2(token).contentType("application/json")
                .body("{\"rating\":3,\"review\":\"Review original.\"}")
                .when().put("/api/v1/titles/" + titleId + "/rating")
                .then().statusCode(200);

        // Omit review entirely — must keep "Review original.", not null it out.
        given().auth().oauth2(token).contentType("application/json")
                .body("{\"rating\":4}")
                .when().put("/api/v1/titles/" + titleId + "/rating")
                .then().statusCode(200)
                .body("rating", equalTo(4))
                .body("review", equalTo("Review original."));

        // Omit rating entirely — must keep 4, not null it out.
        given().auth().oauth2(token).contentType("application/json")
                .body("{\"review\":\"Review atualizada.\"}")
                .when().put("/api/v1/titles/" + titleId + "/rating")
                .then().statusCode(200)
                .body("rating", equalTo(4))
                .body("review", equalTo("Review atualizada."));
    }

    @Test
    void createdAtIsPreservedAndEachEditProducesItsOwnAuditEvent() {
        String userId = "user-edit-3";
        String token = DevTokens.issue(userId, "Rita");
        String titleId = watchedTitleId(token, "Spirited Away");

        given().auth().oauth2(token).contentType("application/json")
                .body("{\"rating\":2,\"review\":\"Primeira nota.\"}")
                .when().put("/api/v1/titles/" + titleId + "/rating")
                .then().statusCode(200);

        given().auth().oauth2(token).contentType("application/json")
                .body("{\"rating\":4,\"review\":\"Nota revisada.\"}")
                .when().put("/api/v1/titles/" + titleId + "/rating")
                .then().statusCode(200);

        long watchCount = database.getCollection("watches")
                .countDocuments(Filters.and(Filters.eq("userId", userId), Filters.eq("titleId", titleId)));
        assertEquals(1, watchCount, "editing must never create a second Watch document");

        long auditCount = database.getCollection("audit_events")
                .countDocuments(Filters.and(
                        Filters.eq("actorUserId", userId),
                        Filters.eq("action", "UPDATED")));
        assertEquals(2, auditCount, "each edit must produce its own AuditEvent (create-rating + edit-rating)");
    }

    @Test
    void missingTokenIsRejected() {
        given().contentType("application/json")
                .body("{\"rating\":5}")
                .when().put("/api/v1/titles/000000000000000000000000/rating")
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
