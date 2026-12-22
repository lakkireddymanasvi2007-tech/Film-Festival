package edu.sst.filmfestivalsubmissionportal.dto;

import com.fasterxml.jackson.annotation.JsonIgnore;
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
public class FilmmakerProfilePatchRequest {

    @Pattern(regexp = ".*\\S.*", message = "Filmmaker name must not be blank")
    @Size(max = 120, message = "Filmmaker name must not exceed 120 characters")
    private String name;

    @JsonIgnore
    private boolean nameProvided;

    @Email(message = "Contact email must be a valid email address")
    @Size(max = 255, message = "Contact email must not exceed 255 characters")
    private String contactEmail;

    @JsonIgnore
    private boolean contactEmailProvided;

    @Size(max = 2000, message = "Bio must not exceed 2000 characters")
    private String bio;

    @JsonIgnore
    private boolean bioProvided;

    private Set<@NotBlank(message = "Genre tag must not be blank")
            @Size(max = 60, message = "Genre tag must not exceed 60 characters") String> genreTags;

    @JsonIgnore
    private boolean genreTagsProvided;

    public FilmmakerProfilePatchRequest() {
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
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
        this.contactEmail = contactEmail;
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
        this.bio = bio;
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
        this.genreTags = genreTags != null ? new LinkedHashSet<>(genreTags) : null;
        this.genreTagsProvided = true;
    }

    @JsonIgnore
    public boolean isGenreTagsProvided() {
        return genreTagsProvided;
    }
}
