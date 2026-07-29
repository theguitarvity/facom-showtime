package br.ufms.facom.showtime.application.usecase;

import java.time.Instant;
import java.util.Map;

import br.ufms.facom.showtime.domain.audit.AuditEvent;
import br.ufms.facom.showtime.domain.audit.AuditEventRepository;
import br.ufms.facom.showtime.domain.watch.Watch;
import br.ufms.facom.showtime.domain.watch.WatchNotFoundException;
import br.ufms.facom.showtime.domain.watch.WatchRepository;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

/** FR-010, FR-015: remove only the rating/review, preserving the watched record. */
@ApplicationScoped
public class DeleteRatingUseCase {

    @Inject
    WatchRepository watchRepository;

    @Inject
    AuditEventRepository auditEventRepository;

    @Inject
    CurrentUserProvider currentUserProvider;

    public void execute(String titleId) {
        String userId = currentUserProvider.userId();
        Instant now = Instant.now();

        Watch cleared = watchRepository.clearRating(userId, titleId, now)
                .orElseThrow(() -> new WatchNotFoundException(titleId));

        auditEventRepository.save(AuditEvent.of(
                "Watch", cleared.getId(), AuditEvent.Action.UPDATED, userId, now, snapshotOf(cleared)));
    }

    private static Map<String, Object> snapshotOf(Watch watch) {
        return Map.of(
                "userId", watch.getUserId(),
                "titleId", watch.getTitleId(),
                "rating", "null (rating removed)");
    }
}
