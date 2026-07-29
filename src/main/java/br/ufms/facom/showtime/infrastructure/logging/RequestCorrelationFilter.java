package br.ufms.facom.showtime.infrastructure.logging;

import java.io.IOException;

import org.jboss.logmanager.MDC;

import jakarta.annotation.Priority;
import jakarta.inject.Inject;
import jakarta.ws.rs.container.ContainerRequestContext;
import jakarta.ws.rs.container.ContainerRequestFilter;
import jakarta.ws.rs.ext.Provider;

/** Puts the per-request correlation id into MDC so JSON logs can be correlated to error responses. */
@Provider
@Priority(1)
public class RequestCorrelationFilter implements ContainerRequestFilter {

    @Inject
    CorrelationIdHolder correlationIdHolder;

    @Override
    public void filter(ContainerRequestContext requestContext) throws IOException {
        MDC.put("correlationId", correlationIdHolder.get());
    }
}
