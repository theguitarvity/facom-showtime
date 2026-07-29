package br.ufms.facom.showtime.integration;

import static io.restassured.RestAssured.given;

/** Test helper: obtains a dev JWT via the public /auth/dev-token endpoint. */
final class DevTokens {

    private DevTokens() {
    }

    static String issue(String userId, String displayName) {
        return given()
                .contentType("application/json")
                .body("{\"userId\":\"" + userId + "\",\"displayName\":\"" + displayName + "\"}")
                .when().post("/api/v1/auth/dev-token")
                .then().statusCode(200)
                .extract().path("token");
    }
}
