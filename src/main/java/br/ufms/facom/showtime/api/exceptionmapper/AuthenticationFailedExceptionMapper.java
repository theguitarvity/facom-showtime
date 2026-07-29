package br.ufms.facom.showtime.api.exceptionmapper;

import br.ufms.facom.showtime.infrastructure.logging.CorrelationIdHolder;

import io.quarkus.security.AuthenticationFailedException;

import jakarta.inject.Inject;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

/** Thrown by SmallRye JWT when the bearer token is malformed or fails signature verification. */
@Provider
public class AuthenticationFailedExceptionMapper implements ExceptionMapper<AuthenticationFailedException> {

    @Inject
    CorrelationIdHolder correlationIdHolder;

    @Override
    public Response toResponse(AuthenticationFailedException exception) {
        ProblemDetail problem = new ProblemDetail("about:blank", "Unauthorized", 401,
                "Invalid bearer token", correlationIdHolder.get());
        return Response.status(401).type("application/problem+json").entity(problem).build();
    }
}
