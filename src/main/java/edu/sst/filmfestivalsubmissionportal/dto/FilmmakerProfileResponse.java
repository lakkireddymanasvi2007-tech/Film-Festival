package edu.sst.filmfestivalsubmissionportal.dto;

import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Set;

/**
 * Response DTO exposing filmmaker profile details without returning JPA entities or lazy proxies.
 */
public class FilmmakerProfileResponse {

    private final Long id;
    private final String name;
    private final String contactEmail;
    private final String bio;
    private final Set<String> genreTags;

    public FilmmakerProfileResponse(Long id, String name, String contactEmail, String bio, Set<String> genreTags) {
        this.id = id;
        this.name = name;
        this.contactEmail = contactEmail;
        this.bio = bio;
        this.genreTags = genreTags != null
                ? Collections.unmodifiableSet(new LinkedHashSet<>(genreTags))
                : Collections.emptySet();
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getContactEmail() {
        return contactEmail;
    }

    public String getBio() {
        return bio;
    }

    public Set<String> getGenreTags() {
        return genreTags;
    }
}
