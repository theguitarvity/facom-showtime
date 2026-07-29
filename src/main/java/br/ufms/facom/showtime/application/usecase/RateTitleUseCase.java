package br.ufms.facom.showtime.application.usecase;

import java.time.Instant;
import java.util.Map;
import java.util.Optional;

import br.ufms.facom.showtime.domain.audit.AuditEvent;
import br.ufms.facom.showtime.domain.audit.AuditEventRepository;
import br.ufms.facom.showtime.domain.title.TitleNotFoundException;
import br.ufms.facom.showtime.domain.title.TitleRepository;
import br.ufms.facom.showtime.domain.watch.Watch;
import br.ufms.facom.showtime.domain.watch.WatchRepository;
import br.ufms.facom.showtime.domain.watch.WatchRequiredException;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

/**
 * FR-005 to FR-009, FR-017: create or edit a rating.
 *
 * <p>On the first rating (no prior {@code rating} on the existing Watch),
 * both {@code rating} and {@code review} are required. On an edit, a null
 * field in the input preserves the previous value for that field (FR-009).
 */
@ApplicationScoped
public class RateTitleUseCase {

    @Inject
    TitleRepository titleRepository;

    @Inject
    WatchRepository watchRepository;

    @Inject
    AuditEventRepository auditEventRepository;

    @Inject
    CurrentUserProvider currentUserProvider;

    public Watch execute(String titleId, Integer inputRating, String inputReview) {
        if (!titleRepository.existsById(titleId)) {
            throw new TitleNotFoundException(titleId);
        }

        String userId = currentUserProvider.userId();
        Watch existing = watchRepository.findByUserAndTitle(userId, titleId)
                .orElseThrow(() -> new WatchRequiredException(titleId));

        Integer effectiveRating = inputRating != null ? inputRating : existing.getRating();
        String effectiveReview = inputReview != null ? inputReview : existing.getReview();

        if (!existing.isRated() && (effectiveRating == null || effectiveReview == null)) {
            throw new IllegalArgumentException("rating and review are both required on the first rating");
        }

        String reviewerDisplayName = currentUserProvider.displayName();
        Instant now = Instant.now();

        Watch validated = existing.rate(effectiveRating, effectiveReview, reviewerDisplayName, now);

        Optional<Watch> persisted = watchRepository.updateRating(
                userId, titleId, validated.getRating(), validated.getReview(), validated.getReviewerDisplayName(), now);
        Watch result = persisted.orElseThrow(() -> new WatchRequiredException(titleId));

        auditEventRepository.save(AuditEvent.of(
                "Watch", result.getId(), AuditEvent.Action.UPDATED, userId, now, snapshotOf(result)));

        return result;
    }

    private static Map<String, Object> snapshotOf(Watch watch) {
        return Map.of(
                "userId", watch.getUserId(),
                "titleId", watch.getTitleId(),
                "rating", watch.getRating(),
                "reviewerDisplayName", watch.getReviewerDisplayName());
    }
}
