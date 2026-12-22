package edu.sst.filmfestivalsubmissionportal.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.util.LinkedHashSet;
import java.util.Set;

/**
 * Request DTO for creating a new film entry owned by an existing filmmaker profile.
 */
public class FilmEntryCreateRequest {

    @NotBlank(message = "Film title is required")
    @Size(max = 200, message = "Film title must not exceed 200 characters")
    private String title;

    @NotBlank(message = "Synopsis is required")
    @Size(max = 4000, message = "Synopsis must not exceed 4000 characters")
    private String synopsis;

    private Set<@NotBlank(message = "Tag must not be blank")
            @Size(max = 60, message = "Tag must not exceed 60 characters") String> tags = new LinkedHashSet<>();

    @NotNull(message = "Filmmaker ID is required")
    @Positive(message = "Filmmaker ID must be positive")
    private Long filmmakerId;

    public FilmEntryCreateRequest() {
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getSynopsis() {
        return synopsis;
    }

    public void setSynopsis(String synopsis) {
        this.synopsis = synopsis;
    }

    public Set<String> getTags() {
        return tags;
    }

    public void setTags(Set<String> tags) {
        this.tags = tags != null ? new LinkedHashSet<>(tags) : new LinkedHashSet<>();
    }

    public Long getFilmmakerId() {
        return filmmakerId;
    }

    public void setFilmmakerId(Long filmmakerId) {
        this.filmmakerId = filmmakerId;
    }
}
