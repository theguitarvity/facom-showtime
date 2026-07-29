package br.ufms.facom.showtime.integration;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

import br.ufms.facom.showtime.infrastructure.security.jwt.JwtIdentityProvider;

import io.quarkus.test.junit.QuarkusTest;
import io.quarkus.test.security.TestSecurity;
import io.quarkus.test.security.jwt.Claim;
import io.quarkus.test.security.jwt.JwtSecurity;

import jakarta.inject.Inject;

@QuarkusTest
class JwtIdentityProviderIT {

    @Inject
    JwtIdentityProvider identityProvider;

    @Test
    @TestSecurity(user = "user-1")
    @JwtSecurity(claims = { @Claim(key = "name", value = "Ana") })
    void extractsSubjectAndDisplayNameFromClaims() {
        assertEquals("user-1", identityProvider.userId());
        assertEquals("Ana", identityProvider.displayName());
    }

    @Test
    @TestSecurity(user = "user-2")
    void missingDisplayNameClaimThrows() {
        assertThrows(IllegalStateException.class, identityProvider::displayName);
    }
}
