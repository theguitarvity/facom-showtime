package br.ufms.facom.showtime.domain.watch;

import java.time.Instant;
import java.util.Objects;

/**
 * Unifies "watched" and "rating" in a single record per (userId, titleId).
 * A {@code Watch} instance always has a non-null {@code watchedAt} — there is
 * no way to construct one without it, which is exactly how "rating requires
 * having watched" is enforced: {@link #rate} can only be called on an
 * already-existing instance.
 */
public final class Watch {

    public static final int MIN_RATING = 1;
    public static final int MAX_RATING = 5;

    private final String id;
    private final String userId;
    private final String titleId;
    private final Instant watchedAt;
    private final Integer rating;
    private final String review;
    private final String reviewerDisplayName;
    private final Instant createdAt;
    private final Instant updatedAt;

    private Watch(String id, String userId, String titleId, Instant watchedAt, Integer rating, String review,
            String reviewerDisplayName, Instant createdAt, Instant updatedAt) {
        this.id = id;
        this.userId = Objects.requireNonNull(userId, "userId");
        this.titleId = Objects.requireNonNull(titleId, "titleId");
        this.watchedAt = Objects.requireNonNull(watchedAt, "watchedAt");
        this.rating = rating;
        this.review = review;
        this.reviewerDisplayName = reviewerDisplayName;
        this.createdAt = Objects.requireNonNull(createdAt, "createdAt");
        this.updatedAt = Objects.requireNonNull(updatedAt, "updatedAt");
    }

    public static Watch markAsWatched(String userId, String titleId, Instant now) {
        return new Watch(null, userId, titleId, now, null, null, null, now, now);
    }

    /** Reconstructs a Watch from persisted state (e.g. a Mongo document). */
    public static Watch reconstitute(String id, String userId, String titleId, Instant watchedAt, Integer rating,
            String review, String reviewerDisplayName, Instant createdAt, Instant updatedAt) {
        return new Watch(id, userId, titleId, watchedAt, rating, review, reviewerDisplayName, createdAt, updatedAt);
    }

    /** Requires an existing watched record; validates the rating range (FR-005). */
    public Watch rate(int rating, String review, String reviewerDisplayName, Instant now) {
        assertValidRating(rating);
        Objects.requireNonNull(review, "review");
        Objects.requireNonNull(reviewerDisplayName, "reviewerDisplayName");
        return new Watch(id, userId, titleId, watchedAt, rating, review, reviewerDisplayName, createdAt, now);
    }

    /** Clears the rating/review, preserving watchedAt (FR-010). */
    public Watch clearRating(Instant now) {
        return new Watch(id, userId, titleId, watchedAt, null, null, null, createdAt, now);
    }

    public static void assertValidRating(int rating) {
        if (rating < MIN_RATING || rating > MAX_RATING) {
            throw new IllegalArgumentException(
                    "rating must be between " + MIN_RATING + " and " + MAX_RATING + " but was " + rating);
        }
    }

    public boolean isRated() {
        return rating != null;
    }

    public String getId() {
        return id;
    }

    public String getUserId() {
        return userId;
    }

    public String getTitleId() {
        return titleId;
    }

    public Instant getWatchedAt() {
        return watchedAt;
    }

    public Integer getRating() {
        return rating;
    }

    public String getReview() {
        return review;
    }

    public String getReviewerDisplayName() {
        return reviewerDisplayName;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }
}
