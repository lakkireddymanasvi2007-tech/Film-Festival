package edu.sst.filmfestivalsubmissionportal.repository;

import edu.sst.filmfestivalsubmissionportal.entity.FilmEntry;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

/**
 * Spring Data JPA repository for {@link FilmEntry} persistence and paginated owner/tag queries.
 */
public interface FilmEntryRepository extends JpaRepository<FilmEntry, Long> {

    @Override
    @EntityGraph(attributePaths = {"filmmaker"})
    Page<FilmEntry> findAll(Pageable pageable);

    @Override
    @EntityGraph(attributePaths = {"filmmaker", "tags"})
    Optional<FilmEntry> findById(Long id);

    @EntityGraph(attributePaths = {"filmmaker"})
    @Query(
            value = """
                    SELECT DISTINCT e
                    FROM FilmEntry e
                    JOIN e.tags t
                    WHERE LOWER(t) = LOWER(:tag)
                    """,
            countQuery = """
                    SELECT COUNT(DISTINCT e.id)
                    FROM FilmEntry e
                    JOIN e.tags t
                    WHERE LOWER(t) = LOWER(:tag)
                    """
    )
    Page<FilmEntry> findDistinctByTag(@Param("tag") String tag, Pageable pageable);

    @EntityGraph(attributePaths = {"filmmaker"})
    @Query(
            value = """
                    SELECT e
                    FROM FilmEntry e
                    WHERE e.filmmaker.id = :ownerId
                    """,
            countQuery = """
                    SELECT COUNT(e.id)
                    FROM FilmEntry e
                    WHERE e.filmmaker.id = :ownerId
                    """
    )
    Page<FilmEntry> findByOwner_Id(@Param("ownerId") Long ownerId, Pageable pageable);
}
