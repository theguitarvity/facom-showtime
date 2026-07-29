package br.ufms.facom.showtime.domain.watch;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.Instant;

import org.junit.jupiter.api.Test;

class WatchRatingTest {

    @Test
    void ratingRequiresAnExistingWatch() {
        // There is no constructor path to a rating without first calling
        // markAsWatched() — this test documents that the type design enforces it.
        Watch watch = Watch.markAsWatched("user-1", "title-1", Instant.now());

        Watch rated = watch.rate(5, "Excelente.", "Ana", Instant.now());

        assertEquals(5, rated.getRating());
        assertEquals("Excelente.", rated.getReview());
        assertEquals("Ana", rated.getReviewerDisplayName());
        assertEquals(watch.getWatchedAt(), rated.getWatchedAt());
    }

    @Test
    void ratingOutOfRangeIsRejected() {
        Watch watch = Watch.markAsWatched("user-1", "title-1", Instant.now());

        assertThrows(IllegalArgumentException.class, () -> watch.rate(0, "x", "Ana", Instant.now()));
        assertThrows(IllegalArgumentException.class, () -> watch.rate(6, "x", "Ana", Instant.now()));
    }
}
