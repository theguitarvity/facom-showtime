package br.ufms.facom.showtime.domain.title;

import java.util.List;
import java.util.Objects;

/**
 * Read model for the catalog. Administered separately (seed/import) — this
 * feature only consults it, never writes to it.
 */
public final class Title {

    private final String id;
    private final String name;
    private final TitleType type;
    private final String synopsis;
    private final int releaseYear;
    private final List<String> genres;

    public Title(String id, String name, TitleType type, String synopsis, int releaseYear, List<String> genres) {
        this.id = id;
        this.name = Objects.requireNonNull(name, "name");
        this.type = Objects.requireNonNull(type, "type");
        this.synopsis = synopsis;
        this.releaseYear = releaseYear;
        this.genres = genres == null ? List.of() : List.copyOf(genres);
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public TitleType getType() {
        return type;
    }

    public String getSynopsis() {
        return synopsis;
    }

    public int getReleaseYear() {
        return releaseYear;
    }

    public List<String> getGenres() {
        return genres;
    }
}
