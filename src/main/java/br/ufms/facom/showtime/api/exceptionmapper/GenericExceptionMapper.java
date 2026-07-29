package br.ufms.facom.showtime.api.exceptionmapper;

import org.jboss.logging.Logger;

import br.ufms.facom.showtime.infrastructure.logging.CorrelationIdHolder;

import jakarta.inject.Inject;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

/** Fallback for anything not covered by a specific mapper — never leaks a raw stack trace (Principle VI). */
@Provider
public class GenericExceptionMapper implements ExceptionMapper<Exception> {

    private static final Logger LOG = Logger.getLogger(GenericExceptionMapper.class);

    @Inject
    CorrelationIdHolder correlationIdHolder;

    @Override
    public Response toResponse(Exception exception) {
        String correlationId = correlationIdHolder.get();
        LOG.errorf(exception, "Unhandled exception [correlationId=%s]", correlationId);
        ProblemDetail problem = new ProblemDetail("about:blank", "Internal Server Error", 500,
                "An unexpected error occurred", correlationId);
        return Response.status(500).type("application/problem+json").entity(problem).build();
    }
}
