package br.ufms.facom.showtime.api.exceptionmapper;

import br.ufms.facom.showtime.infrastructure.logging.CorrelationIdHolder;

import jakarta.inject.Inject;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

@Provider
public class ValidationExceptionMapper implements ExceptionMapper<IllegalArgumentException> {

    @Inject
    CorrelationIdHolder correlationIdHolder;

    @Override
    public Response toResponse(IllegalArgumentException exception) {
        ProblemDetail problem = new ProblemDetail("about:blank", "Invalid request", 400,
                exception.getMessage(), correlationIdHolder.get());
        return Response.status(400).type("application/problem+json").entity(problem).build();
    }
}
