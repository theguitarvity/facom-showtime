package br.ufms.facom.showtime.api.dto;

import java.util.List;

import br.ufms.facom.showtime.domain.title.Title;

public record TitleDto(String id, String name, String type, String synopsis, int releaseYear, List<String> genres) {

    public static TitleDto from(Title title) {
        return new TitleDto(title.getId(), title.getName(), title.getType().name(), title.getSynopsis(),
                title.getReleaseYear(), title.getGenres());
    }
}
