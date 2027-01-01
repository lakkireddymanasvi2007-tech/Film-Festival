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
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class FilmEntryServiceTest {

    @Mock
    private FilmEntryRepository filmEntryRepository;

    @Mock
    private FilmmakerProfileRepository filmmakerProfileRepository;

    @InjectMocks
    private FilmEntryService filmEntryService;

    @Test
    void createWithExistingFilmmakerSucceeds() {
        FilmmakerProfile owner = new FilmmakerProfile("Asha Rao", "asha@example.com", "Director bio", Set.of());
        ReflectionTestUtils.setField(owner, "id", 1L);

        FilmEntryCreateRequest request = new FilmEntryCreateRequest();
        request.setTitle("  Monsoon Echoes ");
        request.setSynopsis("  A quiet journey through the Western Ghats. ");
        request.setTags(Set.of(" Short ", "Drama"));
        request.setFilmmakerId(1L);

        when(filmmakerProfileRepository.findById(1L)).thenReturn(Optional.of(owner));
        when(filmEntryRepository.saveAndFlush(any(FilmEntry.class))).thenAnswer(invocation -> {
            FilmEntry entry = invocation.getArgument(0);
            ReflectionTestUtils.setField(entry, "id", 100L);
            return entry;
        });

        FilmEntryResponse response = filmEntryService.create(request);

        assertEquals(100L, response.getId());
        assertEquals("Monsoon Echoes", response.getTitle());
        assertEquals(1L, response.getFilmmakerId());
        assertEquals("Asha Rao", response.getFilmmakerName());
        assertEquals(Set.of("short", "drama"), response.getTags());
    }

    @Test
    void createRejectsMissingFilmmaker() {
        FilmEntryCreateRequest request = new FilmEntryCreateRequest();
        request.setTitle("Monsoon Echoes");
        request.setSynopsis("A compelling documentary synopsis");
        request.setTags(Set.of("documentary"));
        request.setFilmmakerId(404L);

        when(filmmakerProfileRepository.findById(404L)).thenReturn(Optional.empty());

        assertThrows(FilmmakerProfileNotFoundException.class, () -> filmEntryService.create(request));
    }

    @Test
    void findByIdThrowsFilmEntryNotFoundWhenMissing() {
        when(filmEntryRepository.findById(999L)).thenReturn(Optional.empty());
        assertThrows(FilmEntryNotFoundException.class, () -> filmEntryService.findById(999L));
    }

    @Test
    void findByOwnerIdReturnsEmptyPageWhenOwnerExistsWithZeroFilms() {
        FilmmakerProfile owner = new FilmmakerProfile("Asha Rao", "asha@example.com", "Director bio", Set.of());
        ReflectionTestUtils.setField(owner, "id", 2L);

        when(filmmakerProfileRepository.findById(2L)).thenReturn(Optional.of(owner));
        when(filmEntryRepository.findByOwner_Id(eq(2L), any(Pageable.class)))
                .thenReturn(Page.empty(PageRequest.of(0, 10)));

        FilmEntryPageResponse entries = filmEntryService.findByOwnerId(2L, 0, 10);

        assertTrue(entries.getContent().isEmpty());
        assertEquals(0L, entries.getTotalElements());
        assertEquals(0, entries.getTotalPages());
        assertTrue(entries.isFirst());
        assertTrue(entries.isLast());
    }

    @Test
    void findByOwnerIdThrowsNotFoundWhenOwnerMissing() {
        when(filmmakerProfileRepository.findById(777L)).thenReturn(Optional.empty());
        assertThrows(FilmmakerProfileNotFoundException.class, () -> filmEntryService.findByOwnerId(777L, 0, 10));
    }

    @Test
    void replacePreservesEntryIdAndUpdatesOwner() {
        FilmmakerProfile oldOwner = new FilmmakerProfile("Asha", "asha@example.com", "Director bio", Set.of());
        ReflectionTestUtils.setField(oldOwner, "id", 1L);
        FilmmakerProfile newOwner = new FilmmakerProfile("Vikram", "vikram@example.com", "Producer bio", Set.of());
        ReflectionTestUtils.setField(newOwner, "id", 2L);

        FilmEntry existing = new FilmEntry("Old Title", "Old Synopsis", Set.of("drama"), oldOwner);
        ReflectionTestUtils.setField(existing, "id", 50L);

        FilmEntryReplaceRequest request = new FilmEntryReplaceRequest();
        request.setTitle("New Title");
        request.setSynopsis("New Synopsis");
        request.setTags(Set.of("Feature"));
        request.setFilmmakerId(2L);

        when(filmEntryRepository.findById(50L)).thenReturn(Optional.of(existing));
        when(filmmakerProfileRepository.findById(2L)).thenReturn(Optional.of(newOwner));
        when(filmEntryRepository.saveAndFlush(existing)).thenReturn(existing);

        FilmEntryResponse response = filmEntryService.replace(50L, request);

        assertEquals(50L, response.getId());
        assertEquals("New Title", response.getTitle());
        assertEquals(2L, response.getFilmmakerId());
        assertEquals("Vikram", response.getFilmmakerName());
    }

    @Test
    void patchUpdatesOnlySuppliedFieldsAndRejectsExplicitNullTitle() {
        FilmmakerProfile owner = new FilmmakerProfile("Asha", "asha@example.com", "Director bio", Set.of());
        ReflectionTestUtils.setField(owner, "id", 1L);
        FilmEntry existing = new FilmEntry("Original", "Original Synopsis", Set.of("short"), owner);
        ReflectionTestUtils.setField(existing, "id", 12L);

        FilmEntryPatchRequest validPatch = new FilmEntryPatchRequest();
        validPatch.setTitle("Updated Title");

        when(filmEntryRepository.findById(12L)).thenReturn(Optional.of(existing));
        when(filmEntryRepository.saveAndFlush(existing)).thenReturn(existing);

        FilmEntryResponse patched = filmEntryService.patch(12L, validPatch);
        assertEquals("Updated Title", patched.getTitle());
        assertEquals("Original Synopsis", patched.getSynopsis());
        assertEquals(Set.of("short"), patched.getTags());

        FilmEntryPatchRequest invalidPatch = new FilmEntryPatchRequest();
        invalidPatch.setTitle(null);
        assertThrows(InvalidRequestException.class, () -> filmEntryService.patch(12L, invalidPatch));
    }

    @Test
    void searchByTagPassesNormalizedTagAndAscendingIdSort() {
        when(filmEntryRepository.findDistinctByTag(eq("documentary"), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(), PageRequest.of(0, 10), 0));

        FilmEntryPageResponse response = filmEntryService.searchByTag("  Documentary ", 0, 10);

        assertTrue(response.getContent().isEmpty());
        ArgumentCaptor<String> tagCaptor = ArgumentCaptor.forClass(String.class);
        ArgumentCaptor<Pageable> pageableCaptor = ArgumentCaptor.forClass(Pageable.class);
        verify(filmEntryRepository).findDistinctByTag(tagCaptor.capture(), pageableCaptor.capture());
        assertEquals("documentary", tagCaptor.getValue());
        assertEquals(Sort.by(Sort.Direction.ASC, "id"), pageableCaptor.getValue().getSort());
    }
}
