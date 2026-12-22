package edu.sst.filmfestivalsubmissionportal.dto;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.util.LinkedHashSet;
import java.util.Set;

/**
 * Request DTO for partial updates (PATCH) to a film entry.
 * <p>
 * Presence strategy: each field tracks whether Jackson (or a caller) invoked its setter
 * via a corresponding {@code *Provided} flag, distinguishing omitted fields ({@code false})
 * from explicitly supplied {@code null} values ({@code true}).
 */
public class FilmEntryPatchRequest {

    @Pattern(regexp = ".*\\S.*", message = "Film title must not be blank")
    @Size(max = 200, message = "Film title must not exceed 200 characters")
    private String title;

    @JsonIgnore
    private boolean titleProvided;

    @Pattern(regexp = ".*\\S.*", message = "Synopsis must not be blank")
    @Size(max = 4000, message = "Synopsis must not exceed 4000 characters")
    private String synopsis;

    @JsonIgnore
    private boolean synopsisProvided;

    private Set<@NotBlank(message = "Tag must not be blank")
            @Size(max = 60, message = "Tag must not exceed 60 characters") String> tags;

    @JsonIgnore
    private boolean tagsProvided;

    @Positive(message = "Filmmaker ID must be positive")
    private Long filmmakerId;

    @JsonIgnore
    private boolean filmmakerIdProvided;

    public FilmEntryPatchRequest() {
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
        this.titleProvided = true;
    }

    @JsonIgnore
    public boolean isTitleProvided() {
        return titleProvided;
    }

    public String getSynopsis() {
        return synopsis;
    }

    public void setSynopsis(String synopsis) {
        this.synopsis = synopsis;
        this.synopsisProvided = true;
    }

    @JsonIgnore
    public boolean isSynopsisProvided() {
        return synopsisProvided;
    }

    public Set<String> getTags() {
        return tags;
    }

    public void setTags(Set<String> tags) {
        this.tags = tags != null ? new LinkedHashSet<>(tags) : null;
        this.tagsProvided = true;
    }

    @JsonIgnore
    public boolean isTagsProvided() {
        return tagsProvided;
    }

    public Long getFilmmakerId() {
        return filmmakerId;
    }

    public void setFilmmakerId(Long filmmakerId) {
        this.filmmakerId = filmmakerId;
        this.filmmakerIdProvided = true;
    }

    @JsonIgnore
    public boolean isFilmmakerIdProvided() {
        return filmmakerIdProvided;
    }
}
