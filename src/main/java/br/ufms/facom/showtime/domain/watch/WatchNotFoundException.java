package br.ufms.facom.showtime.domain.watch;

/**
 * Thrown when an operation targets a (userId, titleId) pair that has no
 * Watch record at all — e.g. deleting a rating that was never created.
 */
public class WatchNotFoundException extends RuntimeException {

    public WatchNotFoundException(String titleId) {
        super("No watch/rating record found for title " + titleId + " for this user");
    }
}
