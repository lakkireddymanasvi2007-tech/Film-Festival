package edu.sst.filmfestivalsubmissionportal.dto;

import com.fasterxml.jackson.annotation.JsonIgnore;
import edu.sst.filmfestivalsubmissionportal.validation.TrimmedSize;
import edu.sst.filmfestivalsubmissionportal.validation.ValidPatchNonNullFields;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.util.LinkedHashSet;
import java.util.Set;

/**
 * Request DTO for partial updates (PATCH) to a filmmaker profile.
 * <p>
 * Presence strategy: each field tracks whether Jackson (or a caller) invoked its setter
 * via a corresponding {@code *Provided} flag. If omitted from JSON, the flag stays {@code false};
 * if explicitly sent as {@code null}, the setter runs with {@code null} and sets the flag to {@code true}.
 */
@ValidPatchNonNullFields
public class FilmmakerProfilePatchRequest {

    @Pattern(regexp = ".*\\S.*", message = "Filmmaker name must not be blank")
    @TrimmedSize(min = 2, max = 100, message = "Filmmaker name must be between 2 and 100 characters after trimming")
    private String name;

    @JsonIgnore
    private boolean nameProvided;

    @Pattern(regexp = ".*\\S.*", message = "Contact email must not be blank")
    @Email(message = "Contact email must be a valid email address")
    @Size(max = 254, message = "Contact email must not exceed 254 characters")
    private String contactEmail;

    @JsonIgnore
    private boolean contactEmailProvided;

    @Pattern(regexp = ".*\\S.*", message = "Bio must not be blank")
    @TrimmedSize(min = 5, max = 1000, message = "Bio must be between 5 and 1000 characters after trimming")
    private String bio;

    @JsonIgnore
    private boolean bioProvided;

    @Size(min = 0, max = 10, message = "Genre tags must contain between 0 and 10 elements")
    private Set<@NotBlank(message = "Genre tag must not be blank")
            @TrimmedSize(min = 1, max = 40, message = "Genre tag must be between 1 and 40 characters after trimming") String> genreTags;

    @JsonIgnore
    private boolean genreTagsProvided;

    public FilmmakerProfilePatchRequest() {
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name != null ? name.trim() : null;
        this.nameProvided = true;
    }

    @JsonIgnore
    public boolean isNameProvided() {
        return nameProvided;
    }

    public String getContactEmail() {
        return contactEmail;
    }

    public void setContactEmail(String contactEmail) {
        this.contactEmail = contactEmail != null ? contactEmail.trim() : null;
        this.contactEmailProvided = true;
    }

    @JsonIgnore
    public boolean isContactEmailProvided() {
        return contactEmailProvided;
    }

    public String getBio() {
        return bio;
    }

    public void setBio(String bio) {
        this.bio = bio != null ? bio.trim() : null;
        this.bioProvided = true;
    }

    @JsonIgnore
    public boolean isBioProvided() {
        return bioProvided;
    }

    public Set<String> getGenreTags() {
        return genreTags;
    }

    public void setGenreTags(Set<String> genreTags) {
        if (genreTags == null) {
            this.genreTags = null;
        } else {
            Set<String> trimmed = new LinkedHashSet<>();
            for (String tag : genreTags) {
                trimmed.add(tag != null ? tag.trim() : null);
            }
            this.genreTags = trimmed;
        }
        this.genreTagsProvided = true;
    }

    @JsonIgnore
    public boolean isGenreTagsProvided() {
        return genreTagsProvided;
    }
}
