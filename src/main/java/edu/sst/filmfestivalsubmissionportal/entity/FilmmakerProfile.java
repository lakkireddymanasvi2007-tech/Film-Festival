package edu.sst.filmfestivalsubmissionportal.entity;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import org.hibernate.annotations.BatchSize;

import java.util.LinkedHashSet;
import java.util.Objects;
import java.util.Set;

/**
 * JPA entity representing a filmmaker's profile in the Film Festival Submission Portal.
 */
@Entity
@Table(name = "filmmaker_profiles")
public class FilmmakerProfile {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "name", nullable = false, length = 120)
    private String name;

    @Column(name = "contact_email", nullable = false, unique = true, length = 255)
    private String contactEmail;

    @Column(name = "bio", length = 2000)
    private String bio;

    @ElementCollection
    @CollectionTable(
            name = "filmmaker_profile_genre_tags",
            joinColumns = @JoinColumn(name = "filmmaker_profile_id", nullable = false),
            uniqueConstraints = @UniqueConstraint(
                    name = "uk_filmmaker_profile_genre_tag",
                    columnNames = {"filmmaker_profile_id", "genre_tag"}
            )
    )
    @Column(name = "genre_tag", nullable = false, length = 60)
    @BatchSize(size = 50)
    private Set<String> genreTags = new LinkedHashSet<>();

    /**
     * Required by JPA/Hibernate to instantiate entity objects via reflection.
     */
    protected FilmmakerProfile() {
    }

    /**
     * Creates a new FilmmakerProfile with its core attributes.
     */
    public FilmmakerProfile(String name, String contactEmail, String bio, Set<String> genreTags) {
        this.name = name;
        this.contactEmail = contactEmail;
        this.bio = bio;
        setGenreTags(genreTags);
    }

    public Long getId() {
        return id;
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
        this.genreTags.clear();
        if (genreTags != null) {
            this.genreTags.addAll(genreTags);
        }
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof FilmmakerProfile other)) {
            return false;
        }
        return id != null && Objects.equals(id, other.id);
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }
}
