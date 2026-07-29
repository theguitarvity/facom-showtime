package br.ufms.facom.showtime.api.exceptionmapper;

import br.ufms.facom.showtime.domain.watch.WatchRequiredException;
import br.ufms.facom.showtime.infrastructure.logging.CorrelationIdHolder;

import jakarta.inject.Inject;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

@Provider
public class WatchRequiredExceptionMapper implements ExceptionMapper<WatchRequiredException> {

    @Inject
    CorrelationIdHolder correlationIdHolder;

    @Override
    public Response toResponse(WatchRequiredException exception) {
        ProblemDetail problem = new ProblemDetail("about:blank", "Watch record required before rating", 409,
                exception.getMessage(), correlationIdHolder.get());
        return Response.status(409).type("application/problem+json").entity(problem).build();
    }
}
