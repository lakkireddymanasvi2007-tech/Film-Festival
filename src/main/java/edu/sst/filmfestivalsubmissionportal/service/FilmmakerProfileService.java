package edu.sst.filmfestivalsubmissionportal.service;

import edu.sst.filmfestivalsubmissionportal.dto.FilmmakerProfileCreateRequest;
import edu.sst.filmfestivalsubmissionportal.dto.FilmmakerProfilePageResponse;
import edu.sst.filmfestivalsubmissionportal.dto.FilmmakerProfilePatchRequest;
import edu.sst.filmfestivalsubmissionportal.dto.FilmmakerProfileReplaceRequest;
import edu.sst.filmfestivalsubmissionportal.dto.FilmmakerProfileResponse;
import edu.sst.filmfestivalsubmissionportal.entity.FilmmakerProfile;
import edu.sst.filmfestivalsubmissionportal.exception.DuplicateFilmmakerProfileEmailException;
import edu.sst.filmfestivalsubmissionportal.exception.FilmmakerProfileNotFoundException;
import edu.sst.filmfestivalsubmissionportal.exception.InvalidRequestException;
import edu.sst.filmfestivalsubmissionportal.repository.FilmmakerProfileRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;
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
            throw new InvalidRequestException("Request body must not be null");
        }

        String name = ServiceValidationHelper.requireTrimmedText(request.getName(), "Filmmaker name", 2, 100);
        String email = normalizeEmail(request.getContactEmail());
        ensureUniqueEmail(email, null);
        String bio = ServiceValidationHelper.requireTrimmedText(request.getBio(), "Bio", 5, 1000);
        Set<String> tags = ServiceValidationHelper.normalizeTags(
                request.getGenreTags(), "Genre tags array", "Genre tag"
        );

        FilmmakerProfile profile = new FilmmakerProfile(name, email, bio, tags);
        FilmmakerProfile saved = saveProfileAndTranslateConflict(profile, email);
        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public FilmmakerProfilePageResponse findAll(int page, int size) {
        Pageable pageable = ServiceValidationHelper.buildPageable(page, size);
        Page<FilmmakerProfileResponse> mapped = filmmakerProfileRepository.findAll(pageable)
                .map(this::toResponse);
        return FilmmakerProfilePageResponse.from(mapped);
    }

    @Transactional(readOnly = true)
    public FilmmakerProfileResponse findById(Long id) {
        FilmmakerProfile profile = getProfileOrThrow(id);
        return toResponse(profile);
    }

    @Transactional
    public FilmmakerProfileResponse replace(Long id, FilmmakerProfileReplaceRequest request) {
        if (request == null) {
            throw new InvalidRequestException("Request body must not be null");
        }

        FilmmakerProfile existing = getProfileOrThrow(id);
        String name = ServiceValidationHelper.requireTrimmedText(request.getName(), "Filmmaker name", 2, 100);
        String email = normalizeEmail(request.getContactEmail());
        ensureUniqueEmail(email, existing.getId());
        String bio = ServiceValidationHelper.requireTrimmedText(request.getBio(), "Bio", 5, 1000);
        Set<String> tags = ServiceValidationHelper.normalizeTags(
                request.getGenreTags(), "Genre tags array", "Genre tag"
        );

        existing.setName(name);
        existing.setContactEmail(email);
        existing.setBio(bio);
        existing.setGenreTags(tags);

        FilmmakerProfile saved = saveProfileAndTranslateConflict(existing, email);
        return toResponse(saved);
    }

    @Transactional
    public FilmmakerProfileResponse patch(Long id, FilmmakerProfilePatchRequest request) {
        if (request == null) {
            throw new InvalidRequestException("Request body must not be null");
        }

        FilmmakerProfile existing = getProfileOrThrow(id);

        if (request.isNameProvided()) {
            existing.setName(ServiceValidationHelper.requireTrimmedText(request.getName(), "Filmmaker name", 2, 100));
        }

        String emailForConflictMessage = existing.getContactEmail();
        if (request.isContactEmailProvided()) {
            String email = normalizeEmail(request.getContactEmail());
            ensureUniqueEmail(email, existing.getId());
            existing.setContactEmail(email);
            emailForConflictMessage = email;
        }

        if (request.isBioProvided()) {
            existing.setBio(ServiceValidationHelper.requireTrimmedText(request.getBio(), "Bio", 5, 1000));
        }

        if (request.isGenreTagsProvided()) {
            existing.setGenreTags(ServiceValidationHelper.normalizeTags(
                    request.getGenreTags(), "Genre tags array", "Genre tag"
            ));
        }

        FilmmakerProfile saved = saveProfileAndTranslateConflict(existing, emailForConflictMessage);
        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public FilmmakerProfilePageResponse searchByTag(String tag, int page, int size) {
        String normalizedTag = ServiceValidationHelper.requireTrimmedText(tag, "Search tag", 1, 40)
                .toLowerCase(Locale.ROOT);
        Pageable pageable = ServiceValidationHelper.buildPageable(page, size);
        Page<FilmmakerProfileResponse> mapped = filmmakerProfileRepository.findDistinctByTag(normalizedTag, pageable)
                .map(this::toResponse);
        return FilmmakerProfilePageResponse.from(mapped);
    }

    private FilmmakerProfile saveProfileAndTranslateConflict(FilmmakerProfile profile, String email) {
        try {
            return filmmakerProfileRepository.saveAndFlush(profile);
        } catch (DataIntegrityViolationException ex) {
            throw new DuplicateFilmmakerProfileEmailException(email);
        }
    }

    private FilmmakerProfile getProfileOrThrow(Long id) {
        ServiceValidationHelper.requirePositiveId(id, "Filmmaker profile ID");
        return filmmakerProfileRepository.findById(id)
                .orElseThrow(() -> new FilmmakerProfileNotFoundException(id));
    }

    private void ensureUniqueEmail(String normalizedEmail, Long currentProfileId) {
        filmmakerProfileRepository.findByEmailIgnoreCase(normalizedEmail)
                .filter(existing -> currentProfileId == null || !existing.getId().equals(currentProfileId))
                .ifPresent(conflict -> {
                    throw new DuplicateFilmmakerProfileEmailException(normalizedEmail);
                });
    }

    private String normalizeEmail(String rawEmail) {
        return ServiceValidationHelper.requireTrimmedText(rawEmail, "Contact email", 1, 254)
                .toLowerCase(Locale.ROOT);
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
