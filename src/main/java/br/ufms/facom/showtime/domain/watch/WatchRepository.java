package br.ufms.facom.showtime.domain.watch;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import br.ufms.facom.showtime.domain.common.PageResult;

public interface WatchRepository {

    /**
     * Atomic upsert keyed by (userId, titleId). {@code watchedAt}/{@code createdAt}
     * are only ever set on insert (never overwritten on repeat calls), which is
     * what makes marking as watched idempotent (FR-004) without a preceding read.
     */
    MarkResult markAsWatched(String userId, String titleId, Instant now);

    Optional<Watch> findByUserAndTitle(String userId, String titleId);

    /** Atomic update of an existing record only — never creates one (FR-006). */
    Optional<Watch> updateRating(String userId, String titleId, int rating, String review,
            String reviewerDisplayName, Instant now);

    /** Atomic update of an existing record only — never creates one. */
    Optional<Watch> clearRating(String userId, String titleId, Instant now);

    PageResult<Watch> findByUser(String userId, int page, int size);

    /** All Watch records for a title that carry a rating (public listing, FR-012). */
    List<Watch> findRatedByTitle(String titleId);

    record MarkResult(Watch watch, boolean created) {
    }
}
