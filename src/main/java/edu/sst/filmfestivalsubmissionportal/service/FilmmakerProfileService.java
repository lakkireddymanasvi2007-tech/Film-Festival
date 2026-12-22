package edu.sst.filmfestivalsubmissionportal.service;

import edu.sst.filmfestivalsubmissionportal.dto.FilmmakerProfileCreateRequest;
import edu.sst.filmfestivalsubmissionportal.dto.FilmmakerProfilePatchRequest;
import edu.sst.filmfestivalsubmissionportal.dto.FilmmakerProfileReplaceRequest;
import edu.sst.filmfestivalsubmissionportal.dto.FilmmakerProfileResponse;
import edu.sst.filmfestivalsubmissionportal.entity.FilmmakerProfile;
import edu.sst.filmfestivalsubmissionportal.repository.FilmmakerProfileRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.NoSuchElementException;
import java.util.Set;

/**
 * Service layer containing business logic for managing {@link FilmmakerProfile} records.
 */
@Service
public class FilmmakerProfileService {

    private final FilmmakerProfileRepository filmmakerProfileRepository;

    public FilmmakerProfileService(FilmmakerProfileRepository filmmakerProfileRepository) {
        this.filmmakerProfileRepository = filmmakerProfileRepository;
    }

    @Transactional
    public FilmmakerProfileResponse create(FilmmakerProfileCreateRequest request) {
        if (request == null) {
            throw new IllegalArgumentException("Request body must not be null");
        }

        String name = requireNonBlank(request.getName(), "Filmmaker name");
        String email = normalizeEmail(request.getContactEmail());
        ensureUniqueEmail(email, null);

        String bio = normalizeOptionalText(request.getBio());
        Set<String> tags = normalizeTags(request.getGenreTags());

        FilmmakerProfile profile = new FilmmakerProfile(name, email, bio, tags);
        FilmmakerProfile saved = filmmakerProfileRepository.save(profile);
        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<FilmmakerProfileResponse> findAll() {
        return filmmakerProfileRepository.findAll().stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public FilmmakerProfileResponse findById(Long id) {
        FilmmakerProfile profile = getProfileOrThrow(id);
        return toResponse(profile);
    }

    @Transactional
    public FilmmakerProfileResponse replace(Long id, FilmmakerProfileReplaceRequest request) {
        if (request == null) {
            throw new IllegalArgumentException("Request body must not be null");
        }

        FilmmakerProfile existing = getProfileOrThrow(id);
        String name = requireNonBlank(request.getName(), "Filmmaker name");
        String email = normalizeEmail(request.getContactEmail());
        ensureUniqueEmail(email, existing.getId());

        existing.setName(name);
        existing.setContactEmail(email);
        existing.setBio(normalizeOptionalText(request.getBio()));
        existing.setGenreTags(normalizeTags(request.getGenreTags()));

        FilmmakerProfile saved = filmmakerProfileRepository.save(existing);
        return toResponse(saved);
    }

    @Transactional
    public FilmmakerProfileResponse patch(Long id, FilmmakerProfilePatchRequest request) {
        if (request == null) {
            throw new IllegalArgumentException("Request body must not be null");
        }

        FilmmakerProfile existing = getProfileOrThrow(id);

        if (request.isNameProvided()) {
            existing.setName(requireNonBlank(request.getName(), "Filmmaker name"));
        }

        if (request.isContactEmailProvided()) {
            String email = normalizeEmail(request.getContactEmail());
            ensureUniqueEmail(email, existing.getId());
            existing.setContactEmail(email);
        }

        if (request.isBioProvided()) {
            existing.setBio(normalizeOptionalText(request.getBio()));
        }

        if (request.isGenreTagsProvided()) {
            existing.setGenreTags(normalizeTags(request.getGenreTags()));
        }

        FilmmakerProfile saved = filmmakerProfileRepository.save(existing);
        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<FilmmakerProfileResponse> searchByTag(String tag) {
        String normalizedTag = requireNonBlank(tag, "Search tag").toLowerCase(Locale.ROOT);
        return filmmakerProfileRepository.findDistinctByTag(normalizedTag).stream()
                .map(this::toResponse)
                .toList();
    }

    private FilmmakerProfile getProfileOrThrow(Long id) {
        if (id == null || id <= 0) {
            throw new IllegalArgumentException("Filmmaker profile ID must be positive");
        }
        return filmmakerProfileRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Filmmaker profile not found with id: " + id));
    }

    private void ensureUniqueEmail(String normalizedEmail, Long currentProfileId) {
        filmmakerProfileRepository.findByEmailIgnoreCase(normalizedEmail)
                .filter(existing -> currentProfileId == null || !existing.getId().equals(currentProfileId))
                .ifPresent(conflict -> {
                    throw new IllegalStateException(
                            "A filmmaker profile already exists with contact email: " + normalizedEmail
                    );
                });
    }

    private String normalizeEmail(String rawEmail) {
        return requireNonBlank(rawEmail, "Contact email").toLowerCase(Locale.ROOT);
    }

    private String requireNonBlank(String value, String fieldName) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(fieldName + " must not be null or blank");
        }
        return value.trim();
    }

    private String normalizeOptionalText(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }

    private Set<String> normalizeTags(Set<String> rawTags) {
        if (rawTags == null || rawTags.isEmpty()) {
            return Collections.emptySet();
        }
        Set<String> normalized = new LinkedHashSet<>();
        for (String tag : rawTags) {
            normalized.add(requireNonBlank(tag, "Genre tag").toLowerCase(Locale.ROOT));
        }
        return normalized;
    }

    private FilmmakerProfileResponse toResponse(FilmmakerProfile profile) {
        return new FilmmakerProfileResponse(
                profile.getId(),
                profile.getName(),
                profile.getContactEmail(),
                profile.getBio(),
                profile.getGenreTags()
        );
    }
}
