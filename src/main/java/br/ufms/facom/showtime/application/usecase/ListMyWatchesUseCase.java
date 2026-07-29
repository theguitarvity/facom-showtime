package br.ufms.facom.showtime.application.usecase;

import br.ufms.facom.showtime.domain.common.PageResult;
import br.ufms.facom.showtime.domain.watch.Watch;
import br.ufms.facom.showtime.domain.watch.WatchRepository;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

/** FR-011: the authenticated user's own watched/rated titles, paginated. */
@ApplicationScoped
public class ListMyWatchesUseCase {

    @Inject
    WatchRepository watchRepository;

    @Inject
    CurrentUserProvider currentUserProvider;

    public PageResult<Watch> execute(Integer page, Integer size) {
        int effectivePage = page == null || page < 0 ? 0 : page;
        int effectiveSize = size == null || size < 1 ? SearchCatalogUseCase.DEFAULT_SIZE
                : Math.min(size, SearchCatalogUseCase.MAX_SIZE);
        return watchRepository.findByUser(currentUserProvider.userId(), effectivePage, effectiveSize);
    }
}
