package br.ufms.facom.showtime.api.exceptionmapper;

import br.ufms.facom.showtime.infrastructure.logging.CorrelationIdHolder;

import io.quarkus.security.UnauthorizedException;

import jakarta.inject.Inject;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

/** Thrown by Quarkus Security when no credentials are present for an @Authenticated resource. */
@Provider
public class UnauthorizedExceptionMapper implements ExceptionMapper<UnauthorizedException> {

    @Inject
    CorrelationIdHolder correlationIdHolder;

    @Override
    public Response toResponse(UnauthorizedException exception) {
        ProblemDetail problem = new ProblemDetail("about:blank", "Unauthorized", 401,
                "Missing bearer token", correlationIdHolder.get());
        return Response.status(401).type("application/problem+json").entity(problem).build();
    }
}
