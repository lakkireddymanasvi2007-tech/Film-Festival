package edu.sst.filmfestivalsubmissionportal;

import edu.sst.filmfestivalsubmissionportal.entity.FilmEntry;
import edu.sst.filmfestivalsubmissionportal.entity.FilmmakerProfile;
import edu.sst.filmfestivalsubmissionportal.repository.FilmEntryRepository;
import edu.sst.filmfestivalsubmissionportal.repository.FilmmakerProfileRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.util.List;

import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.nullValue;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class FilmFestivalPortalIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private FilmEntryRepository filmEntryRepository;

    @Autowired
    private FilmmakerProfileRepository filmmakerProfileRepository;

    @BeforeEach
    void cleanDatabase() {
        filmEntryRepository.deleteAll();
        filmmakerProfileRepository.deleteAll();
    }

    @Test
    void profileCrudSearchAndValidationLifecycle() throws Exception {
        // Empty list returns []
        mockMvc.perform(get("/api/profiles"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));

        // Create filmmaker -> 201 Created
        MvcResult createResult = mockMvc.perform(post("/api/profiles")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Asha Rao",
                                  "contactEmail": "Asha@Festival.org",
                                  "bio": "Independent director",
                                  "genreTags": ["Cartoon", "Sci-Fi"]
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name", is("Asha Rao")))
                .andExpect(jsonPath("$.contactEmail", is("asha@festival.org")))
                .andExpect(jsonPath("$.genreTags", containsInAnyOrder("cartoon", "sci-fi")))
                .andReturn();

        Long profileId = readId(createResult);

        // Duplicate email (case-insensitive) -> 409 Conflict
        mockMvc.perform(post("/api/profiles")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Duplicate User",
                                  "contactEmail": "asha@festival.org"
                                }
                                """))
                .andExpect(status().isConflict());

        // Invalid input -> 400 Bad Request
        mockMvc.perform(post("/api/profiles")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": " ",
                                  "contactEmail": "not-an-email"
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.name").exists())
                .andExpect(jsonPath("$.fieldErrors.contactEmail").exists());

        // Get by ID -> 200 OK
        mockMvc.perform(get("/api/profiles/{id}", profileId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id", is(profileId.intValue())))
                .andExpect(jsonPath("$.bio", is("Independent director")));

        // Missing profile -> 404 Not Found
        mockMvc.perform(get("/api/profiles/99999"))
                .andExpect(status().isNotFound());

        // Exact case-insensitive tag search -> matches "sci-fi", does NOT match "art" inside "cartoon"
        mockMvc.perform(get("/api/profiles/search").param("tag", "SCI-FI"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].id", is(profileId.intValue())));

        mockMvc.perform(get("/api/profiles/search").param("tag", "art"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));

        // PUT preserves ID and replaces full state
        mockMvc.perform(put("/api/profiles/{id}", profileId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Asha K. Rao",
                                  "contactEmail": "asha.k@festival.org",
                                  "bio": "Updated bio",
                                  "genreTags": ["Drama"]
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id", is(profileId.intValue())))
                .andExpect(jsonPath("$.name", is("Asha K. Rao")))
                .andExpect(jsonPath("$.genreTags", containsInAnyOrder("drama")));

        // PATCH with bio omitted preserves bio, then PATCH with explicit bio:null clears bio
        mockMvc.perform(patch("/api/profiles/{id}", profileId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Asha Patched"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name", is("Asha Patched")))
                .andExpect(jsonPath("$.bio", is("Updated bio")));

        mockMvc.perform(patch("/api/profiles/{id}", profileId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "bio": null
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name", is("Asha Patched")))
                .andExpect(jsonPath("$.bio", is(nullValue())));

        // PATCH with explicit null required field -> 400 Bad Request
        mockMvc.perform(patch("/api/profiles/{id}", profileId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": null
                                }
                                """))
                .andExpect(status().isBadRequest());
    }

    @Test
    void filmEntryCrudOwnerLookupAndForeignKeyPersistence() throws Exception {
        // Empty listings returns []
        mockMvc.perform(get("/api/listings"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));

        // Create two filmmakers
        Long filmmaker1Id = readId(mockMvc.perform(post("/api/profiles")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Vikram Sen",
                                  "contactEmail": "vikram@cinema.org",
                                  "genreTags": ["Short"]
                                }
                                """))
                .andExpect(status().isCreated())
                .andReturn());

        Long filmmaker2Id = readId(mockMvc.perform(post("/api/profiles")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Meera Nair",
                                  "contactEmail": "meera@cinema.org"
                                }
                                """))
                .andExpect(status().isCreated())
                .andReturn());

        // Existing filmmaker with zero films returns 200 OK with []
        mockMvc.perform(get("/api/listings/by-owner/{ownerId}", filmmaker2Id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));

        // Non-existent owner returns 404 Not Found
        mockMvc.perform(get("/api/listings/by-owner/99999"))
                .andExpect(status().isNotFound());

        // Reject missing filmmaker when creating film entry -> 404 Not Found
        mockMvc.perform(post("/api/listings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "title": "Orphan Film",
                                  "synopsis": "Should fail because owner does not exist",
                                  "tags": ["Drama"],
                                  "filmmakerId": 99999
                                }
                                """))
                .andExpect(status().isNotFound());

        // Create multiple films for filmmaker 1
        Long film1Id = readId(mockMvc.perform(post("/api/listings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "title": "Monsoon Echoes",
                                  "synopsis": "A short film in Kerala.",
                                  "tags": ["Short", "Drama"],
                                  "filmmakerId": %d
                                }
                                """.formatted(filmmaker1Id)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.filmmakerId", is(filmmaker1Id.intValue())))
                .andExpect(jsonPath("$.filmmakerName", is("Vikram Sen")))
                .andReturn());

        Long film2Id = readId(mockMvc.perform(post("/api/listings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "title": "Neon Harbour",
                                  "synopsis": "Midnight documentary in Mumbai.",
                                  "tags": ["Documentary", "Short"],
                                  "filmmakerId": %d
                                }
                                """.formatted(filmmaker1Id)))
                .andExpect(status().isCreated())
                .andReturn());

        // Get all listings
        mockMvc.perform(get("/api/listings"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)));

        // Get by ID
        mockMvc.perform(get("/api/listings/{id}", film1Id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title", is("Monsoon Echoes")));

        // Missing film entry -> 404 Not Found
        mockMvc.perform(get("/api/listings/99999"))
                .andExpect(status().isNotFound());

        // Find entries by owner
        mockMvc.perform(get("/api/listings/by-owner/{ownerId}", filmmaker1Id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)));

        // Search by tag (case-insensitive, exact, no duplicates)
        mockMvc.perform(get("/api/listings/search").param("tag", "SHORT"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)));

        mockMvc.perform(get("/api/listings/search").param("tag", "documentary"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].id", is(film2Id.intValue())));

        // Search non-matching tag returns []
        mockMvc.perform(get("/api/listings/search").param("tag", "nonexistent"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));

        // PUT preserves ID and transfers owner
        mockMvc.perform(put("/api/listings/{id}", film1Id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "title": "Monsoon Echoes (Director Cut)",
                                  "synopsis": "Expanded edition.",
                                  "tags": ["Feature"],
                                  "filmmakerId": %d
                                }
                                """.formatted(filmmaker2Id)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id", is(film1Id.intValue())))
                .andExpect(jsonPath("$.filmmakerId", is(filmmaker2Id.intValue())))
                .andExpect(jsonPath("$.filmmakerName", is("Meera Nair")));

        // PATCH updates only title and preserves synopsis, tags, and owner
        mockMvc.perform(patch("/api/listings/{id}", film1Id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "title": "Monsoon Final"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title", is("Monsoon Final")))
                .andExpect(jsonPath("$.synopsis", is("Expanded edition.")))
                .andExpect(jsonPath("$.tags", containsInAnyOrder("feature")))
                .andExpect(jsonPath("$.filmmakerId", is(filmmaker2Id.intValue())));

        // PATCH with explicit null required field -> 400 Bad Request
        mockMvc.perform(patch("/api/listings/{id}", film1Id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "title": null
                                }
                                """))
                .andExpect(status().isBadRequest());

        // Verify persisted foreign key relationship and FK integrity constraint
        List<FilmEntry> filmmaker2Entries = filmEntryRepository.findByOwner_Id(filmmaker2Id);
        assertEquals(1, filmmaker2Entries.size());
        assertEquals(filmmaker2Id, filmmaker2Entries.get(0).getFilmmaker().getId());

        // Attempting to delete a filmmaker who still owns a film entry violates the FK constraint
        FilmmakerProfile ownerWithFilms = filmmakerProfileRepository.findById(filmmaker2Id).orElseThrow();
        assertThrows(DataIntegrityViolationException.class, () -> {
            filmmakerProfileRepository.delete(ownerWithFilms);
            filmmakerProfileRepository.flush();
        });
    }

    @Test
    void invalidPathIdsReturnBadRequest() throws Exception {
        mockMvc.perform(get("/api/profiles/0"))
                .andExpect(status().isBadRequest());

        mockMvc.perform(get("/api/listings/-5"))
                .andExpect(status().isBadRequest());

        mockMvc.perform(get("/api/profiles/not-a-number"))
                .andExpect(status().isBadRequest());
    }

    private Long readId(MvcResult result) throws Exception {
        JsonNode node = objectMapper.readTree(result.getResponse().getContentAsString());
        return node.get("id").asLong();
    }
}
