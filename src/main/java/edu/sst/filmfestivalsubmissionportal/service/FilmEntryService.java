package edu.sst.filmfestivalsubmissionportal.service;

import edu.sst.filmfestivalsubmissionportal.dto.FilmEntryCreateRequest;
import edu.sst.filmfestivalsubmissionportal.dto.FilmEntryPatchRequest;
import edu.sst.filmfestivalsubmissionportal.dto.FilmEntryReplaceRequest;
import edu.sst.filmfestivalsubmissionportal.dto.FilmEntryResponse;
import edu.sst.filmfestivalsubmissionportal.entity.FilmEntry;
import edu.sst.filmfestivalsubmissionportal.entity.FilmmakerProfile;
import edu.sst.filmfestivalsubmissionportal.repository.FilmEntryRepository;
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
 * Service layer containing business logic for managing {@link FilmEntry} records.
 */
@Service
public class FilmEntryService {

    private final FilmEntryRepository filmEntryRepository;
    private final FilmmakerProfileRepository filmmakerProfileRepository;

    public FilmEntryService(
            FilmEntryRepository filmEntryRepository,
            FilmmakerProfileRepository filmmakerProfileRepository
    ) {
        this.filmEntryRepository = filmEntryRepository;
        this.filmmakerProfileRepository = filmmakerProfileRepository;
    }

    @Transactional
    public FilmEntryResponse create(FilmEntryCreateRequest request) {
        if (request == null) {
            throw new IllegalArgumentException("Request body must not be null");
        }

        String title = requireNonBlank(request.getTitle(), "Film title");
        String synopsis = requireNonBlank(request.getSynopsis(), "Synopsis");
        FilmmakerProfile owner = getFilmmakerOrThrow(request.getFilmmakerId());
        Set<String> tags = normalizeTags(request.getTags());

        FilmEntry entry = new FilmEntry(title, synopsis, tags, owner);
        FilmEntry saved = filmEntryRepository.save(entry);
        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<FilmEntryResponse> findAll() {
        return filmEntryRepository.findAll().stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public FilmEntryResponse findById(Long id) {
        FilmEntry entry = getEntryOrThrow(id);
        return toResponse(entry);
    }

    @Transactional
    public FilmEntryResponse replace(Long id, FilmEntryReplaceRequest request) {
        if (request == null) {
            throw new IllegalArgumentException("Request body must not be null");
        }

        FilmEntry existing = getEntryOrThrow(id);
        String title = requireNonBlank(request.getTitle(), "Film title");
        String synopsis = requireNonBlank(request.getSynopsis(), "Synopsis");
        FilmmakerProfile owner = getFilmmakerOrThrow(request.getFilmmakerId());

        existing.setTitle(title);
        existing.setSynopsis(synopsis);
        existing.setTags(normalizeTags(request.getTags()));
        existing.setFilmmaker(owner);

        FilmEntry saved = filmEntryRepository.save(existing);
        return toResponse(saved);
    }

    @Transactional
    public FilmEntryResponse patch(Long id, FilmEntryPatchRequest request) {
        if (request == null) {
            throw new IllegalArgumentException("Request body must not be null");
        }

        FilmEntry existing = getEntryOrThrow(id);

        if (request.isTitleProvided()) {
            existing.setTitle(requireNonBlank(request.getTitle(), "Film title"));
        }

        if (request.isSynopsisProvided()) {
            existing.setSynopsis(requireNonBlank(request.getSynopsis(), "Synopsis"));
        }

        if (request.isTagsProvided()) {
            existing.setTags(normalizeTags(request.getTags()));
        }

        if (request.isFilmmakerIdProvided()) {
            existing.setFilmmaker(getFilmmakerOrThrow(request.getFilmmakerId()));
        }

        FilmEntry saved = filmEntryRepository.save(existing);
        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<FilmEntryResponse> searchByTag(String tag) {
        String normalizedTag = requireNonBlank(tag, "Search tag").toLowerCase(Locale.ROOT);
        return filmEntryRepository.findDistinctByTag(normalizedTag).stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<FilmEntryResponse> findByOwnerId(Long ownerId) {
        if (ownerId == null || ownerId <= 0) {
            throw new IllegalArgumentException("Owner ID must be positive");
        }

        filmmakerProfileRepository.findById(ownerId)
                .orElseThrow(() -> new NoSuchElementException(
                        "Filmmaker profile not found with id: " + ownerId
                ));

        return filmEntryRepository.findByOwner_Id(ownerId).stream()
                .map(this::toResponse)
                .toList();
    }

    private FilmEntry getEntryOrThrow(Long id) {
        if (id == null || id <= 0) {
            throw new IllegalArgumentException("Film entry ID must be positive");
        }
        return filmEntryRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Film entry not found with id: " + id));
    }

    private FilmmakerProfile getFilmmakerOrThrow(Long filmmakerId) {
        if (filmmakerId == null || filmmakerId <= 0) {
            throw new IllegalArgumentException("Filmmaker ID must be positive");
        }
        return filmmakerProfileRepository.findById(filmmakerId)
                .orElseThrow(() -> new NoSuchElementException("Filmmaker profile not found with id: " + filmmakerId));
    }

    private String requireNonBlank(String value, String fieldName) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(fieldName + " must not be null or blank");
        }
        return value.trim();
    }

    private Set<String> normalizeTags(Set<String> rawTags) {
        if (rawTags == null || rawTags.isEmpty()) {
            return Collections.emptySet();
        }
        Set<String> normalized = new LinkedHashSet<>();
        for (String tag : rawTags) {
            normalized.add(requireNonBlank(tag, "Tag").toLowerCase(Locale.ROOT));
        }
        return normalized;
    }

    private FilmEntryResponse toResponse(FilmEntry entry) {
        FilmmakerProfile owner = entry.getFilmmaker();
        return new FilmEntryResponse(
                entry.getId(),
                entry.getTitle(),
                entry.getSynopsis(),
                entry.getTags(),
                owner.getId(),
                owner.getName()
        );
    }
}
