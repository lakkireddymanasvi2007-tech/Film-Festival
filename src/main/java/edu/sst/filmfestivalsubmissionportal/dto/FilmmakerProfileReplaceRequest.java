package edu.sst.filmfestivalsubmissionportal.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.util.LinkedHashSet;
import java.util.Set;

/**
 * Request DTO for full replacement (PUT) of an existing filmmaker profile.
 */
public class FilmmakerProfileReplaceRequest {

    @NotBlank(message = "Filmmaker name is required")
    @Size(max = 120, message = "Filmmaker name must not exceed 120 characters")
    private String name;

    @NotBlank(message = "Contact email is required")
    @Email(message = "Contact email must be a valid email address")
    @Size(max = 255, message = "Contact email must not exceed 255 characters")
    private String contactEmail;

    @Size(max = 2000, message = "Bio must not exceed 2000 characters")
    private String bio;

    private Set<@NotBlank(message = "Genre tag must not be blank")
            @Size(max = 60, message = "Genre tag must not exceed 60 characters") String> genreTags = new LinkedHashSet<>();

    public FilmmakerProfileReplaceRequest() {
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getContactEmail() {
        return contactEmail;
    }

    public void setContactEmail(String contactEmail) {
        this.contactEmail = contactEmail;
    }

    public String getBio() {
        return bio;
    }

    public void setBio(String bio) {
        this.bio = bio;
    }

    public Set<String> getGenreTags() {
        return genreTags;
    }

    public void setGenreTags(Set<String> genreTags) {
        this.genreTags = genreTags != null ? new LinkedHashSet<>(genreTags) : new LinkedHashSet<>();
    }
}
