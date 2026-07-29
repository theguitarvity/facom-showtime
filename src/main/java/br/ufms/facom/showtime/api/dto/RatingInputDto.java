package br.ufms.facom.showtime.api.dto;

/**
 * Both fields are required on the first rating (validated by the use case,
 * not this DTO — see contracts/api.openapi.yaml RatingInput). On an edit,
 * a null field here means "leave the previous value unchanged" (FR-009).
 */
public record RatingInputDto(Integer rating, String review) {
}
