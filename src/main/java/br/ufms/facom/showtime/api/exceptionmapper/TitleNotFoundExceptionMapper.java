package br.ufms.facom.showtime.api.exceptionmapper;

import br.ufms.facom.showtime.domain.title.TitleNotFoundException;
import br.ufms.facom.showtime.infrastructure.logging.CorrelationIdHolder;

import jakarta.inject.Inject;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

@Provider
public class TitleNotFoundExceptionMapper implements ExceptionMapper<TitleNotFoundException> {

    @Inject
    CorrelationIdHolder correlationIdHolder;

    @Override
    public Response toResponse(TitleNotFoundException exception) {
        ProblemDetail problem = new ProblemDetail("about:blank", "Title not found", 404,
                exception.getMessage(), correlationIdHolder.get());
        return Response.status(404).type("application/problem+json").entity(problem).build();
    }
}
