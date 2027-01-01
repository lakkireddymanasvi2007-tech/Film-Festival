package edu.sst.filmfestivalsubmissionportal.entity;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import org.hibernate.annotations.BatchSize;

import java.util.LinkedHashSet;
import java.util.Objects;
import java.util.Set;

/**
 * JPA entity representing a film entry owned by a filmmaker profile.
 */
@Entity
@Table(name = "film_entries")
public class FilmEntry {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "title", nullable = false, length = 200)
    private String title;

    @Column(name = "synopsis", nullable = false, length = 4000)
    private String synopsis;

    @ElementCollection
    @CollectionTable(
            name = "film_entry_tags",
            joinColumns = @JoinColumn(name = "film_entry_id", nullable = false),
            uniqueConstraints = @UniqueConstraint(
                    name = "uk_film_entry_tag",
                    columnNames = {"film_entry_id", "tag"}
            )
    )
    @Column(name = "tag", nullable = false, length = 60)
    @BatchSize(size = 50)
    private Set<String> tags = new LinkedHashSet<>();

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "filmmaker_profile_id", nullable = false)
    private FilmmakerProfile filmmaker;

    /**
     * Required by JPA/Hibernate to instantiate entity objects via reflection.
     */
    protected FilmEntry() {
    }

    /**
     * Creates a new FilmEntry owned by the given FilmmakerProfile.
     */
    public FilmEntry(String title, String synopsis, Set<String> tags, FilmmakerProfile filmmaker) {
        this.title = title;
        this.synopsis = synopsis;
        setTags(tags);
        this.filmmaker = filmmaker;
    }

    public Long getId() {
        return id;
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
        this.tags.clear();
        if (tags != null) {
            this.tags.addAll(tags);
        }
    }

    public FilmmakerProfile getFilmmaker() {
        return filmmaker;
    }

    public void setFilmmaker(FilmmakerProfile filmmaker) {
        this.filmmaker = filmmaker;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof FilmEntry other)) {
            return false;
        }
        return id != null && Objects.equals(id, other.id);
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }
}
