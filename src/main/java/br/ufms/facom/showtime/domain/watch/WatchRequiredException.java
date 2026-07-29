package br.ufms.facom.showtime.domain.watch;

/**
 * Thrown when a user attempts to rate a title they have not marked as
 * watched yet (FR-006).
 */
public class WatchRequiredException extends RuntimeException {

    public WatchRequiredException(String titleId) {
        super("Title " + titleId + " has not been marked as watched by this user");
    }
}
