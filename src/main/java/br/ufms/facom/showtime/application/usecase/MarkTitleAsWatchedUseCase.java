package br.ufms.facom.showtime.application.usecase;

import java.time.Instant;
import java.util.Map;

import br.ufms.facom.showtime.domain.audit.AuditEvent;
import br.ufms.facom.showtime.domain.audit.AuditEventRepository;
import br.ufms.facom.showtime.domain.title.TitleNotFoundException;
import br.ufms.facom.showtime.domain.title.TitleRepository;
import br.ufms.facom.showtime.domain.watch.Watch;
import br.ufms.facom.showtime.domain.watch.WatchRepository;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

/** FR-003, FR-004, FR-014, FR-017: mark a title as watched, idempotently and auditably. */
@ApplicationScoped
public class MarkTitleAsWatchedUseCase {

    @Inject
    TitleRepository titleRepository;

    @Inject
    WatchRepository watchRepository;

    @Inject
    AuditEventRepository auditEventRepository;

    @Inject
    CurrentUserProvider currentUserProvider;

    public Watch execute(String titleId) {
        if (!titleRepository.existsById(titleId)) {
            throw new TitleNotFoundException(titleId);
        }

        String userId = currentUserProvider.userId();
        Instant now = Instant.now();

        WatchRepository.MarkResult result = watchRepository.markAsWatched(userId, titleId, now);

        if (result.created()) {
            auditEventRepository.save(AuditEvent.of(
                    "Watch", result.watch().getId(), AuditEvent.Action.CREATED, userId, now, snapshotOf(result.watch())));
        }

        return result.watch();
    }

    private static Map<String, Object> snapshotOf(Watch watch) {
        return Map.of(
                "userId", watch.getUserId(),
                "titleId", watch.getTitleId(),
                "watchedAt", watch.getWatchedAt().toString());
    }
}
