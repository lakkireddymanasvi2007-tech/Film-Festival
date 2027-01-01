package edu.sst.filmfestivalsubmissionportal.dto;

import edu.sst.filmfestivalsubmissionportal.validation.TrimmedSize;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.LinkedHashSet;
import java.util.Set;

/**
 * Request DTO for full replacement (PUT) of an existing filmmaker profile.
 */
public class FilmmakerProfileReplaceRequest {

    @NotBlank(message = "Filmmaker name is required")
    @TrimmedSize(min = 2, max = 100, message = "Filmmaker name must be between 2 and 100 characters after trimming")
    private String name;

    @NotBlank(message = "Contact email is required")
    @Email(message = "Contact email must be a valid email address")
    @Size(max = 254, message = "Contact email must not exceed 254 characters")
    private String contactEmail;

    @NotBlank(message = "Bio is required")
    @TrimmedSize(min = 5, max = 1000, message = "Bio must be between 5 and 1000 characters after trimming")
    private String bio;

    @NotNull(message = "Genre tags array is required")
    @Size(min = 0, max = 10, message = "Genre tags must contain between 0 and 10 elements")
    private Set<@NotBlank(message = "Genre tag must not be blank")
            @TrimmedSize(min = 1, max = 40, message = "Genre tag must be between 1 and 40 characters after trimming") String> genreTags;

    public FilmmakerProfileReplaceRequest() {
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name != null ? name.trim() : null;
    }

    public String getContactEmail() {
        return contactEmail;
    }

    public void setContactEmail(String contactEmail) {
        this.contactEmail = contactEmail != null ? contactEmail.trim() : null;
    }

    public String getBio() {
        return bio;
    }

    public void setBio(String bio) {
        this.bio = bio != null ? bio.trim() : null;
    }

    public Set<String> getGenreTags() {
        return genreTags;
    }

    public void setGenreTags(Set<String> genreTags) {
        if (genreTags == null) {
            this.genreTags = null;
            return;
        }
        Set<String> trimmed = new LinkedHashSet<>();
        for (String tag : genreTags) {
            trimmed.add(tag != null ? tag.trim() : null);
        }
        this.genreTags = trimmed;
    }
}
