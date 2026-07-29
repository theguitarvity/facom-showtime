package br.ufms.facom.showtime.api.dto;

import java.util.List;

import br.ufms.facom.showtime.domain.common.PageResult;

public record PagedResponseDto<T>(List<T> items, int page, int size, long totalElements) {

    public static <S, T> PagedResponseDto<T> of(PageResult<S> pageResult, java.util.function.Function<S, T> mapper) {
        return new PagedResponseDto<>(
                pageResult.items().stream().map(mapper).toList(),
                pageResult.page(),
                pageResult.size(),
                pageResult.totalElements());
    }
}
