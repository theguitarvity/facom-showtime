package br.ufms.facom.showtime.application.usecase;

import br.ufms.facom.showtime.domain.common.PageResult;
import br.ufms.facom.showtime.domain.title.Title;
import br.ufms.facom.showtime.domain.title.TitleRepository;
import br.ufms.facom.showtime.domain.title.TitleType;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

/** FR-001: search/filter/paginate the catalog. */
@ApplicationScoped
public class SearchCatalogUseCase {

    public static final int DEFAULT_SIZE = 20;
    public static final int MAX_SIZE = 100;

    @Inject
    TitleRepository titleRepository;

    public PageResult<Title> execute(String query, TitleType type, String genre, Integer page, Integer size) {
        int effectivePage = page == null || page < 0 ? 0 : page;
        int effectiveSize = size == null || size < 1 ? DEFAULT_SIZE : Math.min(size, MAX_SIZE);
        return titleRepository.search(query, type, genre, effectivePage, effectiveSize);
    }
}
