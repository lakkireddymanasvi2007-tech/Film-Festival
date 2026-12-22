package edu.sst.filmfestivalsubmissionportal.repository;

import edu.sst.filmfestivalsubmissionportal.entity.FilmEntry;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

/**
 * Spring Data JPA repository for {@link FilmEntry} persistence and owner/tag queries.
 */
public interface FilmEntryRepository extends JpaRepository<FilmEntry, Long> {

    @Override
    @EntityGraph(attributePaths = {"filmmaker", "tags"})
    List<FilmEntry> findAll();

    @Override
    @EntityGraph(attributePaths = {"filmmaker", "tags"})
    Optional<FilmEntry> findById(Long id);

    @EntityGraph(attributePaths = {"filmmaker", "tags"})
    @Query("""
            SELECT DISTINCT e
            FROM FilmEntry e
            JOIN e.tags t
            WHERE LOWER(t) = LOWER(:tag)
            """)
    List<FilmEntry> findDistinctByTag(@Param("tag") String tag);

    @EntityGraph(attributePaths = {"filmmaker", "tags"})
    @Query("""
            SELECT e
            FROM FilmEntry e
            WHERE e.filmmaker.id = :ownerId
            """)
    List<FilmEntry> findByOwner_Id(@Param("ownerId") Long ownerId);
}
