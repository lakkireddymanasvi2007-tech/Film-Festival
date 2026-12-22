package edu.sst.filmfestivalsubmissionportal.dto;

import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Set;

/**
 * Response DTO exposing film entry details and owner summary without returning JPA entities or lazy proxies.
 */
public class FilmEntryResponse {

    private final Long id;
    private final String title;
    private final String synopsis;
    private final Set<String> tags;
    private final Long filmmakerId;
    private final String filmmakerName;

    public FilmEntryResponse(
            Long id,
            String title,
            String synopsis,
            Set<String> tags,
            Long filmmakerId,
            String filmmakerName
    ) {
        this.id = id;
        this.title = title;
        this.synopsis = synopsis;
        this.tags = tags != null
                ? Collections.unmodifiableSet(new LinkedHashSet<>(tags))
                : Collections.emptySet();
        this.filmmakerId = filmmakerId;
        this.filmmakerName = filmmakerName;
    }

    public Long getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getSynopsis() {
        return synopsis;
    }

    public Set<String> getTags() {
        return tags;
    }

    public Long getFilmmakerId() {
        return filmmakerId;
    }

    public String getFilmmakerName() {
        return filmmakerName;
    }
}
