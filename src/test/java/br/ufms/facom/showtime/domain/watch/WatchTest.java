package br.ufms.facom.showtime.domain.watch;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.time.Instant;

import org.junit.jupiter.api.Test;

class WatchTest {

    @Test
    void markingAsWatchedSetsWatchedAtWithNoRating() {
        Instant now = Instant.now();

        Watch watch = Watch.markAsWatched("user-1", "title-1", now);

        assertNotNull(watch.getWatchedAt());
        assertNull(watch.getRating());
        assertNull(watch.getReview());
        assertNull(watch.getReviewerDisplayName());
        assertFalse(watch.isRated());
    }
}
