package br.ufms.facom.showtime.api.exceptionmapper;

import br.ufms.facom.showtime.domain.watch.WatchNotFoundException;
import br.ufms.facom.showtime.infrastructure.logging.CorrelationIdHolder;

import jakarta.inject.Inject;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

@Provider
public class WatchNotFoundExceptionMapper implements ExceptionMapper<WatchNotFoundException> {

    @Inject
    CorrelationIdHolder correlationIdHolder;

    @Override
    public Response toResponse(WatchNotFoundException exception) {
        ProblemDetail problem = new ProblemDetail("about:blank", "Watch/rating not found", 404,
                exception.getMessage(), correlationIdHolder.get());
        return Response.status(404).type("application/problem+json").entity(problem).build();
    }
}
