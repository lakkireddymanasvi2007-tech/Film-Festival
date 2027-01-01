package edu.sst.filmfestivalsubmissionportal.dto;

import com.fasterxml.jackson.annotation.JsonIgnore;
import edu.sst.filmfestivalsubmissionportal.validation.TrimmedSize;
import edu.sst.filmfestivalsubmissionportal.validation.ValidPatchNonNullFields;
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
@ValidPatchNonNullFields
public class FilmEntryPatchRequest {

    @Pattern(regexp = ".*\\S.*", message = "Film title must not be blank")
    @TrimmedSize(min = 2, max = 100, message = "Film title must be between 2 and 100 characters after trimming")
    private String title;

    @JsonIgnore
    private boolean titleProvided;

    @Pattern(regexp = ".*\\S.*", message = "Synopsis must not be blank")
    @TrimmedSize(min = 5, max = 1000, message = "Synopsis must be between 5 and 1000 characters after trimming")
    private String synopsis;

    @JsonIgnore
    private boolean synopsisProvided;

    @Size(min = 0, max = 10, message = "Tags must contain between 0 and 10 elements")
    private Set<@NotBlank(message = "Tag must not be blank")
            @TrimmedSize(min = 1, max = 40, message = "Tag must be between 1 and 40 characters after trimming") String> tags;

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
        this.title = title != null ? title.trim() : null;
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
        this.synopsis = synopsis != null ? synopsis.trim() : null;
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
        if (tags == null) {
            this.tags = null;
        } else {
            Set<String> trimmed = new LinkedHashSet<>();
            for (String tag : tags) {
                trimmed.add(tag != null ? tag.trim() : null);
            }
            this.tags = trimmed;
        }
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
