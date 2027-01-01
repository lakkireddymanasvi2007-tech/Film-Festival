package edu.sst.filmfestivalsubmissionportal.dto;

import edu.sst.filmfestivalsubmissionportal.validation.TrimmedSize;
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
    @TrimmedSize(min = 2, max = 100, message = "Film title must be between 2 and 100 characters after trimming")
    private String title;

    @NotBlank(message = "Synopsis is required")
    @TrimmedSize(min = 5, max = 1000, message = "Synopsis must be between 5 and 1000 characters after trimming")
    private String synopsis;

    @NotNull(message = "Tags array is required")
    @Size(min = 0, max = 10, message = "Tags must contain between 0 and 10 elements")
    private Set<@NotBlank(message = "Tag must not be blank")
            @TrimmedSize(min = 1, max = 40, message = "Tag must be between 1 and 40 characters after trimming") String> tags;

    @NotNull(message = "Filmmaker ID is required")
    @Positive(message = "Filmmaker ID must be positive")
    private Long filmmakerId;

    public FilmEntryCreateRequest() {
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title != null ? title.trim() : null;
    }

    public String getSynopsis() {
        return synopsis;
    }

    public void setSynopsis(String synopsis) {
        this.synopsis = synopsis != null ? synopsis.trim() : null;
    }

    public Set<String> getTags() {
        return tags;
    }

    public void setTags(Set<String> tags) {
        if (tags == null) {
            this.tags = null;
            return;
        }
        Set<String> trimmed = new LinkedHashSet<>();
        for (String tag : tags) {
            trimmed.add(tag != null ? tag.trim() : null);
        }
        this.tags = trimmed;
    }

    public Long getFilmmakerId() {
        return filmmakerId;
    }

    public void setFilmmakerId(Long filmmakerId) {
        this.filmmakerId = filmmakerId;
    }
}
