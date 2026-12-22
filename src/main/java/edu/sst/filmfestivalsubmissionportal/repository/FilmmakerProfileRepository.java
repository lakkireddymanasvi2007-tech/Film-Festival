package edu.sst.filmfestivalsubmissionportal.repository;

import edu.sst.filmfestivalsubmissionportal.entity.FilmmakerProfile;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

/**
 * Spring Data JPA repository for {@link FilmmakerProfile} persistence and tag/email queries.
 */
public interface FilmmakerProfileRepository extends JpaRepository<FilmmakerProfile, Long> {

    @Override
    @EntityGraph(attributePaths = {"genreTags"})
    List<FilmmakerProfile> findAll();

    @Override
    @EntityGraph(attributePaths = {"genreTags"})
    Optional<FilmmakerProfile> findById(Long id);

    @Query("""
            SELECT p
            FROM FilmmakerProfile p
            WHERE LOWER(p.contactEmail) = LOWER(:email)
            """)
    Optional<FilmmakerProfile> findByEmailIgnoreCase(@Param("email") String email);

    @EntityGraph(attributePaths = {"genreTags"})
    @Query("""
            SELECT DISTINCT p
            FROM FilmmakerProfile p
            JOIN p.genreTags t
            WHERE LOWER(t) = LOWER(:tag)
            """)
    List<FilmmakerProfile> findDistinctByTag(@Param("tag") String tag);
}
