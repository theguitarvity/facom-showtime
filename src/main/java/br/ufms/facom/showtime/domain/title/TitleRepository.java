package br.ufms.facom.showtime.domain.title;

import java.util.Optional;

import br.ufms.facom.showtime.domain.common.PageResult;

public interface TitleRepository {

    PageResult<Title> search(String query, TitleType type, String genre, int page, int size);

    Optional<Title> findById(String id);

    boolean existsById(String id);
}
