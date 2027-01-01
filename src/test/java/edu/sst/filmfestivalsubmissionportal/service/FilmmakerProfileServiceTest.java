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
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;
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
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class FilmmakerProfileServiceTest {

    @Mock
    private FilmmakerProfileRepository filmmakerProfileRepository;

    @InjectMocks
    private FilmmakerProfileService filmmakerProfileService;

    @Test
    void createNormalizesEmailAndTags() {
        FilmmakerProfileCreateRequest request = new FilmmakerProfileCreateRequest();
        request.setName("  Asha Rao  ");
        request.setContactEmail("  ASHA@Example.com ");
        request.setBio("  Documentary director ");
        request.setGenreTags(Set.of("  Documentary ", "Sci-Fi"));

        when(filmmakerProfileRepository.findByEmailIgnoreCase("asha@example.com")).thenReturn(Optional.empty());
        when(filmmakerProfileRepository.saveAndFlush(any(FilmmakerProfile.class))).thenAnswer(invocation -> {
            FilmmakerProfile saved = invocation.getArgument(0);
            ReflectionTestUtils.setField(saved, "id", 10L);
            return saved;
        });

        FilmmakerProfileResponse response = filmmakerProfileService.create(request);

        assertEquals(10L, response.getId());
        assertEquals("Asha Rao", response.getName());
        assertEquals("asha@example.com", response.getContactEmail());
        assertEquals("Documentary director", response.getBio());
        assertTrue(response.getGenreTags().containsAll(Set.of("documentary", "sci-fi")));
    }

    @Test
    void createRejectsDuplicateEmail() {
        FilmmakerProfileCreateRequest request = new FilmmakerProfileCreateRequest();
        request.setName("Asha Rao");
        request.setContactEmail("asha@example.com");
        request.setBio("Independent filmmaker");
        request.setGenreTags(Set.of("drama"));

        FilmmakerProfile existing = new FilmmakerProfile("Existing", "asha@example.com", "Existing bio", Set.of());
        ReflectionTestUtils.setField(existing, "id", 1L);
        when(filmmakerProfileRepository.findByEmailIgnoreCase("asha@example.com")).thenReturn(Optional.of(existing));

        assertThrows(DuplicateFilmmakerProfileEmailException.class, () -> filmmakerProfileService.create(request));
    }

    @Test
    void createTranslatesDatabaseUniqueConstraintViolationToCustomException() {
        FilmmakerProfileCreateRequest request = new FilmmakerProfileCreateRequest();
        request.setName("Asha Rao");
        request.setContactEmail("asha@example.com");
        request.setBio("Independent filmmaker");
        request.setGenreTags(Set.of());

        when(filmmakerProfileRepository.findByEmailIgnoreCase("asha@example.com")).thenReturn(Optional.empty());
        when(filmmakerProfileRepository.saveAndFlush(any(FilmmakerProfile.class)))
                .thenThrow(new DataIntegrityViolationException("duplicate key"));

        assertThrows(DuplicateFilmmakerProfileEmailException.class, () -> filmmakerProfileService.create(request));
    }

    @Test
    void replacePreservesIdAndAllowsSameEmail() {
        FilmmakerProfile existing = new FilmmakerProfile("Old Name", "asha@example.com", "Old Bio", Set.of("drama"));
        ReflectionTestUtils.setField(existing, "id", 5L);

        FilmmakerProfileReplaceRequest request = new FilmmakerProfileReplaceRequest();
        request.setName("New Name");
        request.setContactEmail("asha@example.com");
        request.setBio("Updated Bio");
        request.setGenreTags(Set.of("Animation"));

        when(filmmakerProfileRepository.findById(5L)).thenReturn(Optional.of(existing));
        when(filmmakerProfileRepository.findByEmailIgnoreCase("asha@example.com")).thenReturn(Optional.of(existing));
        when(filmmakerProfileRepository.saveAndFlush(existing)).thenReturn(existing);

        FilmmakerProfileResponse response = filmmakerProfileService.replace(5L, request);

        assertEquals(5L, response.getId());
        assertEquals("New Name", response.getName());
        assertEquals("Updated Bio", response.getBio());
        assertEquals(Set.of("animation"), response.getGenreTags());
    }

    @Test
    void patchPreservesOmittedFieldsAndClearsTagsWithEmptySet() {
        FilmmakerProfile existing = new FilmmakerProfile("Asha Rao", "asha@example.com", "Original Bio", Set.of("drama"));
        ReflectionTestUtils.setField(existing, "id", 3L);

        FilmmakerProfilePatchRequest request = new FilmmakerProfilePatchRequest();
        request.setGenreTags(Set.of());

        when(filmmakerProfileRepository.findById(3L)).thenReturn(Optional.of(existing));
        when(filmmakerProfileRepository.saveAndFlush(existing)).thenReturn(existing);

        FilmmakerProfileResponse response = filmmakerProfileService.patch(3L, request);

        assertEquals("Asha Rao", response.getName());
        assertEquals("asha@example.com", response.getContactEmail());
        assertEquals("Original Bio", response.getBio());
        assertTrue(response.getGenreTags().isEmpty());
    }

    @Test
    void patchRejectsExplicitNullNameAndBio() {
        FilmmakerProfile existing = new FilmmakerProfile("Asha Rao", "asha@example.com", "Original Bio", Set.of("drama"));
        ReflectionTestUtils.setField(existing, "id", 3L);
        when(filmmakerProfileRepository.findById(3L)).thenReturn(Optional.of(existing));

        FilmmakerProfilePatchRequest nullName = new FilmmakerProfilePatchRequest();
        nullName.setName(null);
        assertThrows(InvalidRequestException.class, () -> filmmakerProfileService.patch(3L, nullName));

        FilmmakerProfilePatchRequest nullBio = new FilmmakerProfilePatchRequest();
        nullBio.setBio(null);
        assertThrows(InvalidRequestException.class, () -> filmmakerProfileService.patch(3L, nullBio));
    }

    @Test
    void findByIdThrowsNotFoundForMissingProfile() {
        when(filmmakerProfileRepository.findById(99L)).thenReturn(Optional.empty());
        assertThrows(FilmmakerProfileNotFoundException.class, () -> filmmakerProfileService.findById(99L));
    }

    @Test
    void findAllMapsPageWithIdAscendingSortAndEmptyPageFlags() {
        Pageable expectedPageable = PageRequest.of(0, 10, Sort.by(Sort.Direction.ASC, "id"));
        when(filmmakerProfileRepository.findAll(expectedPageable))
                .thenReturn(new PageImpl<>(List.of(), PageRequest.of(2, 10), 0));

        FilmmakerProfilePageResponse page = filmmakerProfileService.findAll(0, 10);

        assertTrue(page.getContent().isEmpty());
        assertEquals(0L, page.getTotalElements());
        assertEquals(0, page.getTotalPages());
        assertTrue(page.isFirst());
        assertTrue(page.isLast());
    }

    @Test
    void searchByTagNormalizesQueryAndPassesPageable() {
        FilmmakerProfile profile = new FilmmakerProfile("Asha Rao", "asha@example.com", "Bio text", Set.of("sci-fi"));
        ReflectionTestUtils.setField(profile, "id", 4L);
        Page<FilmmakerProfile> repoPage = new PageImpl<>(
                List.of(profile),
                PageRequest.of(0, 5, Sort.by(Sort.Direction.ASC, "id")),
                7
        );
        when(filmmakerProfileRepository.findDistinctByTag(eq("sci-fi"), any(Pageable.class))).thenReturn(repoPage);

        FilmmakerProfilePageResponse results = filmmakerProfileService.searchByTag("  Sci-Fi ", 0, 5);

        assertEquals(1, results.getContent().size());
        assertEquals(7L, results.getTotalElements());
        assertEquals(2, results.getTotalPages());
        assertTrue(results.isFirst());
        assertFalse(results.isLast());

        ArgumentCaptor<String> tagCaptor = ArgumentCaptor.forClass(String.class);
        ArgumentCaptor<Pageable> pageableCaptor = ArgumentCaptor.forClass(Pageable.class);
        verify(filmmakerProfileRepository).findDistinctByTag(tagCaptor.capture(), pageableCaptor.capture());
        assertEquals("sci-fi", tagCaptor.getValue());
        assertEquals(Sort.by(Sort.Direction.ASC, "id"), pageableCaptor.getValue().getSort());
    }

    @Test
    void rejectsInvalidPagingParametersInService() {
        assertThrows(InvalidRequestException.class, () -> filmmakerProfileService.findAll(-1, 10));
        assertThrows(InvalidRequestException.class, () -> filmmakerProfileService.findAll(0, 0));
        assertThrows(InvalidRequestException.class, () -> filmmakerProfileService.findAll(0, 101));
    }
}
