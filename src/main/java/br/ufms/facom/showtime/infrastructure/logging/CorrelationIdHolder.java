package br.ufms.facom.showtime.infrastructure.logging;

import java.util.UUID;

import jakarta.enterprise.context.RequestScoped;

/** One correlation id per HTTP request, used in error responses and logs. */
@RequestScoped
public class CorrelationIdHolder {

    private final String correlationId = UUID.randomUUID().toString();

    public String get() {
        return correlationId;
    }
}
