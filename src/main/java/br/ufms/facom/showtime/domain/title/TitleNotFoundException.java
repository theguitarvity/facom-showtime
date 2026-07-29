package br.ufms.facom.showtime.domain.title;

/**
 * Thrown when a titleId referenced by a write or read operation does not
 * exist in the catalog (FR-017).
 */
public class TitleNotFoundException extends RuntimeException {

    public TitleNotFoundException(String titleId) {
        super("Title not found: " + titleId);
    }
}
