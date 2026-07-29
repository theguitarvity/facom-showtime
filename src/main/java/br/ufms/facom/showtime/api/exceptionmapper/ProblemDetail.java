package br.ufms.facom.showtime.api.exceptionmapper;

/** application/problem+json (RFC 7807) body — see contracts/api.openapi.yaml Problem schema. */
public record ProblemDetail(String type, String title, int status, String detail, String correlationId) {
}
