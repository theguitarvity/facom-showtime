package br.ufms.facom.showtime.api.resource;

import java.time.Duration;

import br.ufms.facom.showtime.api.dto.DevTokenRequest;
import br.ufms.facom.showtime.api.dto.DevTokenResponse;

import io.smallrye.jwt.build.Jwt;

import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

/**
 * Development-only JWT issuer — no external IdP for this project
 * (constitution → Technical Constraints & Stack, "Autenticação"). Public
 * endpoint, never requires a prior token.
 */
@Path("/api/v1/auth/dev-token")
public class DevTokenResource {

    private static final String ISSUER = "https://showtime.facom.ufms.br/dev-issuer";

    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public DevTokenResponse issue(DevTokenRequest request) {
        String token = Jwt.issuer(ISSUER)
                .subject(request.userId())
                .claim("name", request.displayName())
                .expiresIn(Duration.ofHours(4))
                .sign();
        return new DevTokenResponse(token);
    }
}
