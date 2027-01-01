package edu.sst.filmfestivalsubmissionportal.service;

import edu.sst.filmfestivalsubmissionportal.dto.FilmEntryCreateRequest;
import edu.sst.filmfestivalsubmissionportal.dto.FilmEntryPageResponse;
import edu.sst.filmfestivalsubmissionportal.dto.FilmEntryPatchRequest;
import edu.sst.filmfestivalsubmissionportal.dto.FilmEntryReplaceRequest;
import edu.sst.filmfestivalsubmissionportal.dto.FilmEntryResponse;
import edu.sst.filmfestivalsubmissionportal.entity.FilmEntry;
import edu.sst.filmfestivalsubmissionportal.entity.FilmmakerProfile;
import edu.sst.filmfestivalsubmissionportal.exception.FilmEntryNotFoundException;
import edu.sst.filmfestivalsubmissionportal.exception.FilmmakerProfileNotFoundException;
import edu.sst.filmfestivalsubmissionportal.exception.InvalidRequestException;
import edu.sst.filmfestivalsubmissionportal.repository.FilmEntryRepository;
import edu.sst.filmfestivalsubmissionportal.repository.FilmmakerProfileRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;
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
            throw new InvalidRequestException("Request body must not be null");
        }

        String title = ServiceValidationHelper.requireTrimmedText(request.getTitle(), "Film title", 2, 100);
        String synopsis = ServiceValidationHelper.requireTrimmedText(request.getSynopsis(), "Synopsis", 5, 1000);
        Set<String> tags = ServiceValidationHelper.normalizeTags(request.getTags(), "Tags array", "Tag");
        FilmmakerProfile owner = getFilmmakerOrThrow(request.getFilmmakerId());

        FilmEntry entry = new FilmEntry(title, synopsis, tags, owner);
        FilmEntry saved = filmEntryRepository.saveAndFlush(entry);
        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public FilmEntryPageResponse findAll(int page, int size) {
        Pageable pageable = ServiceValidationHelper.buildPageable(page, size);
        Page<FilmEntryResponse> mapped = filmEntryRepository.findAll(pageable)
                .map(this::toResponse);
        return FilmEntryPageResponse.from(mapped);
    }

    @Transactional(readOnly = true)
    public FilmEntryResponse findById(Long id) {
        FilmEntry entry = getEntryOrThrow(id);
        return toResponse(entry);
    }

    @Transactional
    public FilmEntryResponse replace(Long id, FilmEntryReplaceRequest request) {
        if (request == null) {
            throw new InvalidRequestException("Request body must not be null");
        }

        FilmEntry existing = getEntryOrThrow(id);
        String title = ServiceValidationHelper.requireTrimmedText(request.getTitle(), "Film title", 2, 100);
        String synopsis = ServiceValidationHelper.requireTrimmedText(request.getSynopsis(), "Synopsis", 5, 1000);
        Set<String> tags = ServiceValidationHelper.normalizeTags(request.getTags(), "Tags array", "Tag");
        FilmmakerProfile owner = getFilmmakerOrThrow(request.getFilmmakerId());

        existing.setTitle(title);
        existing.setSynopsis(synopsis);
        existing.setTags(tags);
        existing.setFilmmaker(owner);

        FilmEntry saved = filmEntryRepository.saveAndFlush(existing);
        return toResponse(saved);
    }

    @Transactional
    public FilmEntryResponse patch(Long id, FilmEntryPatchRequest request) {
        if (request == null) {
            throw new InvalidRequestException("Request body must not be null");
        }

        FilmEntry existing = getEntryOrThrow(id);

        if (request.isTitleProvided()) {
            existing.setTitle(ServiceValidationHelper.requireTrimmedText(request.getTitle(), "Film title", 2, 100));
        }

        if (request.isSynopsisProvided()) {
            existing.setSynopsis(ServiceValidationHelper.requireTrimmedText(request.getSynopsis(), "Synopsis", 5, 1000));
        }

        if (request.isTagsProvided()) {
            existing.setTags(ServiceValidationHelper.normalizeTags(request.getTags(), "Tags array", "Tag"));
        }

        if (request.isFilmmakerIdProvided()) {
            existing.setFilmmaker(getFilmmakerOrThrow(request.getFilmmakerId()));
        }

        FilmEntry saved = filmEntryRepository.saveAndFlush(existing);
        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public FilmEntryPageResponse searchByTag(String tag, int page, int size) {
        String normalizedTag = ServiceValidationHelper.requireTrimmedText(tag, "Search tag", 1, 40)
                .toLowerCase(Locale.ROOT);
        Pageable pageable = ServiceValidationHelper.buildPageable(page, size);
        Page<FilmEntryResponse> mapped = filmEntryRepository.findDistinctByTag(normalizedTag, pageable)
                .map(this::toResponse);
        return FilmEntryPageResponse.from(mapped);
    }

    @Transactional(readOnly = true)
    public FilmEntryPageResponse findByOwnerId(Long ownerId, int page, int size) {
        ServiceValidationHelper.requirePositiveId(ownerId, "Owner ID");
        Pageable pageable = ServiceValidationHelper.buildPageable(page, size);

        filmmakerProfileRepository.findById(ownerId)
                .orElseThrow(() -> new FilmmakerProfileNotFoundException(ownerId));

        Page<FilmEntryResponse> mapped = filmEntryRepository.findByOwner_Id(ownerId, pageable)
                .map(this::toResponse);
        return FilmEntryPageResponse.from(mapped);
    }

    private FilmEntry getEntryOrThrow(Long id) {
        ServiceValidationHelper.requirePositiveId(id, "Film entry ID");
        return filmEntryRepository.findById(id)
                .orElseThrow(() -> new FilmEntryNotFoundException(id));
    }

    private FilmmakerProfile getFilmmakerOrThrow(Long filmmakerId) {
        ServiceValidationHelper.requirePositiveId(filmmakerId, "Filmmaker ID");
        return filmmakerProfileRepository.findById(filmmakerId)
                .orElseThrow(() -> new FilmmakerProfileNotFoundException(filmmakerId));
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
