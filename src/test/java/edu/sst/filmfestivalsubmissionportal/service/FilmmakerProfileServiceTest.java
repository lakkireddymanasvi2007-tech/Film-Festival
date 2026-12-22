package edu.sst.filmfestivalsubmissionportal.service;

import edu.sst.filmfestivalsubmissionportal.dto.FilmmakerProfileCreateRequest;
import edu.sst.filmfestivalsubmissionportal.dto.FilmmakerProfilePatchRequest;
import edu.sst.filmfestivalsubmissionportal.dto.FilmmakerProfileReplaceRequest;
import edu.sst.filmfestivalsubmissionportal.dto.FilmmakerProfileResponse;
import edu.sst.filmfestivalsubmissionportal.entity.FilmmakerProfile;
import edu.sst.filmfestivalsubmissionportal.repository.FilmmakerProfileRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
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
        when(filmmakerProfileRepository.save(any(FilmmakerProfile.class))).thenAnswer(invocation -> {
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

        FilmmakerProfile existing = new FilmmakerProfile("Existing", "asha@example.com", null, Set.of());
        ReflectionTestUtils.setField(existing, "id", 1L);
        when(filmmakerProfileRepository.findByEmailIgnoreCase("asha@example.com")).thenReturn(Optional.of(existing));

        assertThrows(IllegalStateException.class, () -> filmmakerProfileService.create(request));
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
        when(filmmakerProfileRepository.save(existing)).thenReturn(existing);

        FilmmakerProfileResponse response = filmmakerProfileService.replace(5L, request);

        assertEquals(5L, response.getId());
        assertEquals("New Name", response.getName());
        assertEquals("Updated Bio", response.getBio());
        assertEquals(Set.of("animation"), response.getGenreTags());
    }

    @Test
    void patchPreservesOmittedFieldsAndClearsExplicitNullBio() {
        FilmmakerProfile existing = new FilmmakerProfile("Asha Rao", "asha@example.com", "Original Bio", Set.of("drama"));
        ReflectionTestUtils.setField(existing, "id", 3L);

        FilmmakerProfilePatchRequest request = new FilmmakerProfilePatchRequest();
        request.setBio(null); // explicitly supplied null; name/email/genreTags omitted

        when(filmmakerProfileRepository.findById(3L)).thenReturn(Optional.of(existing));
        when(filmmakerProfileRepository.save(existing)).thenReturn(existing);

        FilmmakerProfileResponse response = filmmakerProfileService.patch(3L, request);

        assertEquals("Asha Rao", response.getName());
        assertEquals("asha@example.com", response.getContactEmail());
        assertNull(response.getBio());
        assertEquals(Set.of("drama"), response.getGenreTags());
    }

    @Test
    void patchRejectsExplicitNullName() {
        FilmmakerProfile existing = new FilmmakerProfile("Asha Rao", "asha@example.com", "Bio", Set.of("drama"));
        ReflectionTestUtils.setField(existing, "id", 3L);

        FilmmakerProfilePatchRequest request = new FilmmakerProfilePatchRequest();
        request.setName(null);

        when(filmmakerProfileRepository.findById(3L)).thenReturn(Optional.of(existing));

        assertThrows(IllegalArgumentException.class, () -> filmmakerProfileService.patch(3L, request));
    }

    @Test
    void findByIdThrowsNotFoundForMissingProfile() {
        when(filmmakerProfileRepository.findById(99L)).thenReturn(Optional.empty());
        assertThrows(NoSuchElementException.class, () -> filmmakerProfileService.findById(99L));
    }

    @Test
    void searchByTagNormalizesQueryAndCallsRepository() {
        when(filmmakerProfileRepository.findDistinctByTag("sci-fi")).thenReturn(List.of());

        List<FilmmakerProfileResponse> results = filmmakerProfileService.searchByTag("  Sci-Fi ");

        assertTrue(results.isEmpty());
        ArgumentCaptor<String> captor = ArgumentCaptor.forClass(String.class);
        verify(filmmakerProfileRepository).findDistinctByTag(captor.capture());
        assertEquals("sci-fi", captor.getValue());
    }
}
