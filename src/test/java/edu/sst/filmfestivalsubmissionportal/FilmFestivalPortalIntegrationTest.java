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
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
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
    void profileCrudSearchAndLab02CompatibilityLifecycle() throws Exception {
        // Empty collection returns empty page with 200 OK
        mockMvc.perform(get("/api/profiles"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(0)))
                .andExpect(jsonPath("$.page", is(0)))
                .andExpect(jsonPath("$.size", is(10)))
                .andExpect(jsonPath("$.totalElements", is(0)))
                .andExpect(jsonPath("$.totalPages", is(0)))
                .andExpect(jsonPath("$.first", is(true)))
                .andExpect(jsonPath("$.last", is(true)));

        // Create filmmaker -> 201 Created
        MvcResult createResult = mockMvc.perform(post("/api/profiles")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "  Asha Rao  ",
                                  "contactEmail": "  Asha@Festival.org  ",
                                  "bio": "  Independent director focused on coastal cinema.  ",
                                  "genreTags": ["  Cartoon ", "Sci-Fi", "Documentary"]
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name", is("Asha Rao")))
                .andExpect(jsonPath("$.contactEmail", is("asha@festival.org")))
                .andExpect(jsonPath("$.bio", is("Independent director focused on coastal cinema.")))
                .andExpect(jsonPath("$.genreTags", containsInAnyOrder("cartoon", "sci-fi", "documentary")))
                .andReturn();

        Long profileId = readId(createResult);

        // Duplicate email (case-insensitive) -> 409 Conflict
        mockMvc.perform(post("/api/profiles")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Duplicate User",
                                  "contactEmail": "asha@festival.org",
                                  "bio": "Valid filmmaker biography here.",
                                  "genreTags": ["Drama"]
                                }
                                """))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status", is(409)))
                .andExpect(jsonPath("$.path", is("/api/profiles")))
                .andExpect(jsonPath("$.errors").isMap())
                .andExpect(jsonPath("$.errors").isEmpty());

        assertEquals(1, filmmakerProfileRepository.count());

        // Get by ID -> 200 OK
        mockMvc.perform(get("/api/profiles/{id}", profileId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id", is(profileId.intValue())))
                .andExpect(jsonPath("$.bio", is("Independent director focused on coastal cinema.")));

        // Missing profile -> 404 Not Found
        mockMvc.perform(get("/api/profiles/99999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status", is(404)))
                .andExpect(jsonPath("$.path", is("/api/profiles/99999")))
                .andExpect(jsonPath("$.errors").isEmpty());

        // Exact case-insensitive tag search -> matches "sci-fi" and "documentary", does NOT match "art" inside "cartoon"
        mockMvc.perform(get("/api/profiles/search").param("tag", "SCI-FI"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(1)))
                .andExpect(jsonPath("$.content[0].id", is(profileId.intValue())))
                .andExpect(jsonPath("$.totalElements", is(1)));

        mockMvc.perform(get("/api/profiles/search").param("tag", "documentary"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(1)))
                .andExpect(jsonPath("$.content[0].id", is(profileId.intValue())));

        mockMvc.perform(get("/api/profiles/search").param("tag", "art"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(0)))
                .andExpect(jsonPath("$.totalElements", is(0)))
                .andExpect(jsonPath("$.totalPages", is(0)))
                .andExpect(jsonPath("$.first", is(true)))
                .andExpect(jsonPath("$.last", is(true)));

        // PUT preserves ID and replaces full state
        mockMvc.perform(put("/api/profiles/{id}", profileId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Asha K. Rao",
                                  "contactEmail": "asha.k@festival.org",
                                  "bio": "Updated full profile biography.",
                                  "genreTags": ["Drama"]
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id", is(profileId.intValue())))
                .andExpect(jsonPath("$.name", is("Asha K. Rao")))
                .andExpect(jsonPath("$.genreTags", containsInAnyOrder("drama")));
    }

    @Test
    void filmEntryCrudOwnerLookupAndForeignKeyPersistence() throws Exception {
        // Empty listings returns empty page
        mockMvc.perform(get("/api/listings"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(0)))
                .andExpect(jsonPath("$.totalPages", is(0)))
                .andExpect(jsonPath("$.first", is(true)))
                .andExpect(jsonPath("$.last", is(true)));

        Long filmmaker1Id = createProfile("Vikram Sen", "vikram@cinema.org", "Independent filmmaker from Kochi.", "[\"Short\"]");
        Long filmmaker2Id = createProfile("Meera Nair", "meera@cinema.org", "Producer and visual storyteller.", "[]");

        // Existing filmmaker with zero films returns 200 OK with empty page
        mockMvc.perform(get("/api/listings/by-owner/{ownerId}", filmmaker2Id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(0)))
                .andExpect(jsonPath("$.totalElements", is(0)))
                .andExpect(jsonPath("$.totalPages", is(0)))
                .andExpect(jsonPath("$.first", is(true)))
                .andExpect(jsonPath("$.last", is(true)));

        // Non-existent owner returns 404 Not Found
        mockMvc.perform(get("/api/listings/by-owner/99999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status", is(404)));

        // Reject missing filmmaker when creating film entry -> 404 Not Found
        mockMvc.perform(post("/api/listings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "title": "Orphan Film",
                                  "synopsis": "Should fail because owner does not exist.",
                                  "tags": ["Drama"],
                                  "filmmakerId": 99999
                                }
                                """))
                .andExpect(status().isNotFound());

        Long film1Id = createFilm("Monsoon Echoes", "A short film set in Kerala.", "[\"Short\", \"Drama\"]", filmmaker1Id);
        Long film2Id = createFilm("Neon Harbour", "Midnight documentary in Mumbai.", "[\"Documentary\", \"Short\"]", filmmaker1Id);

        mockMvc.perform(get("/api/listings"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(2)))
                .andExpect(jsonPath("$.totalElements", is(2)));

        mockMvc.perform(get("/api/listings/{id}", film1Id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title", is("Monsoon Echoes")));

        mockMvc.perform(get("/api/listings/99999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status", is(404)));

        mockMvc.perform(get("/api/listings/by-owner/{ownerId}", filmmaker1Id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(2)))
                .andExpect(jsonPath("$.totalElements", is(2)));

        // Search by tag (case-insensitive, exact, distinct)
        mockMvc.perform(get("/api/listings/search").param("tag", "SHORT"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(2)))
                .andExpect(jsonPath("$.totalElements", is(2)));

        mockMvc.perform(get("/api/listings/search").param("tag", "documentary"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(1)))
                .andExpect(jsonPath("$.content[0].id", is(film2Id.intValue())));

        mockMvc.perform(get("/api/listings/search").param("tag", "nonexistent"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(0)))
                .andExpect(jsonPath("$.totalPages", is(0)));

        // PUT preserves ID and transfers owner
        mockMvc.perform(put("/api/listings/{id}", film1Id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "title": "Monsoon Echoes (Director Cut)",
                                  "synopsis": "Expanded edition with restored audio.",
                                  "tags": ["Feature"],
                                  "filmmakerId": %d
                                }
                                """.formatted(filmmaker2Id)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id", is(film1Id.intValue())))
                .andExpect(jsonPath("$.filmmakerId", is(filmmaker2Id.intValue())))
                .andExpect(jsonPath("$.filmmakerName", is("Meera Nair")));

        // Verify persisted FK relationship and integrity constraint
        List<FilmEntry> filmmaker2Entries = filmEntryRepository
                .findByOwner_Id(filmmaker2Id, PageRequest.of(0, 10, Sort.by("id").ascending()))
                .getContent();
        assertEquals(1, filmmaker2Entries.size());
        assertEquals(filmmaker2Id, filmmaker2Entries.get(0).getFilmmaker().getId());

        FilmmakerProfile ownerWithFilms = filmmakerProfileRepository.findById(filmmaker2Id).orElseThrow();
        assertThrows(DataIntegrityViolationException.class, () -> {
            filmmakerProfileRepository.delete(ownerWithFilms);
            filmmakerProfileRepository.flush();
        });
    }

    @Test
    void profileValidationRulesRejectInvalidBodiesAndPreserveDbState() throws Exception {
        Long existingId = createProfile("Valid Name", "valid@cinema.org", "Valid biography text.", "[\"Drama\"]");

        // Blank name, invalid email, blank bio, null genreTags
        mockMvc.perform(post("/api/profiles")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "   ",
                                  "contactEmail": "not-an-email",
                                  "bio": "   "
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status", is(400)))
                .andExpect(jsonPath("$.errors.name").exists())
                .andExpect(jsonPath("$.errors.contactEmail").exists())
                .andExpect(jsonPath("$.errors.bio").exists())
                .andExpect(jsonPath("$.errors.genreTags").exists());

        // Name shorter than 2 after trimming ("  A  "), bio shorter than 5 after trimming ("  abcd  "), email > 254 chars
        String longEmail = "a".repeat(245) + "@cinema.org"; // 256 chars
        mockMvc.perform(post("/api/profiles")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "  A  ",
                                  "contactEmail": "%s",
                                  "bio": "  abcd  ",
                                  "genreTags": ["   "]
                                }
                                """.formatted(longEmail)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.name").exists())
                .andExpect(jsonPath("$.errors.contactEmail").exists())
                .andExpect(jsonPath("$.errors.bio").exists());

        // Name longer than 100 chars, bio longer than 1000 chars, > 10 tags, tag > 40 chars
        String over100Name = "N".repeat(101);
        String over1000Bio = "B".repeat(1001);
        mockMvc.perform(post("/api/profiles")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "%s",
                                  "contactEmail": "ok@cinema.org",
                                  "bio": "%s",
                                  "genreTags": ["t1","t2","t3","t4","t5","t6","t7","t8","t9","t10","t11"]
                                }
                                """.formatted(over100Name, over1000Bio)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.name").exists())
                .andExpect(jsonPath("$.errors.bio").exists())
                .andExpect(jsonPath("$.errors.genreTags").exists());

        // Tag longer than 40 chars after trimming
        String over40Tag = "X".repeat(41);
        mockMvc.perform(post("/api/profiles")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Valid Filmmaker",
                                  "contactEmail": "ok2@cinema.org",
                                  "bio": "Valid bio over five chars.",
                                  "genreTags": ["%s"]
                                }
                                """.formatted(over40Tag)))
                .andExpect(status().isBadRequest());

        // Boundary success: padded 100-char name, 1000-char bio, 10 tags of 40 chars
        String exact100Name = "  " + "N".repeat(100) + "  ";
        String exact1000Bio = "  " + "B".repeat(1000) + "  ";
        String exact40Tag = "  " + "t".repeat(40) + "  ";
        mockMvc.perform(post("/api/profiles")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "%s",
                                  "contactEmail": "boundary@cinema.org",
                                  "bio": "%s",
                                  "genreTags": ["%s","t2","t3","t4","t5","t6","t7","t8","t9","t10"]
                                }
                                """.formatted(exact100Name, exact1000Bio, exact40Tag)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name", is("N".repeat(100))));

        // Invalid PUT does not modify existing record
        mockMvc.perform(put("/api/profiles/{id}", existingId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "X",
                                  "contactEmail": "bad",
                                  "bio": "123",
                                  "genreTags": []
                                }
                                """))
                .andExpect(status().isBadRequest());

        FilmmakerProfile unchanged = filmmakerProfileRepository.findById(existingId).orElseThrow();
        assertEquals("Valid Name", unchanged.getName());
        assertEquals("valid@cinema.org", unchanged.getContactEmail());
        assertEquals("Valid biography text.", unchanged.getBio());
        assertEquals(Set.of("drama"), unchanged.getGenreTags());
    }

    @Test
    void filmEntryValidationRulesRejectInvalidBodiesAndPreserveDbState() throws Exception {
        Long ownerId = createProfile("Owner One", "owner1@cinema.org", "Owner biography text.", "[\"Drama\"]");
        Long filmId = createFilm("Original Title", "Original film synopsis.", "[\"Short\"]", ownerId);

        // Missing owner ID, blank title, short synopsis, >10 tags
        mockMvc.perform(post("/api/listings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "title": "  ",
                                  "synopsis": "Hey",
                                  "tags": ["t1","t2","t3","t4","t5","t6","t7","t8","t9","t10","t11"]
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.title").exists())
                .andExpect(jsonPath("$.errors.synopsis").exists())
                .andExpect(jsonPath("$.errors.tags").exists())
                .andExpect(jsonPath("$.errors.filmmakerId").exists());

        // Zero and negative filmmakerId, blank tag, long tag, long title
        mockMvc.perform(post("/api/listings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "title": "%s",
                                  "synopsis": "%s",
                                  "tags": ["   "],
                                  "filmmakerId": 0
                                }
                                """.formatted("T".repeat(101), "S".repeat(1001))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.title").exists())
                .andExpect(jsonPath("$.errors.synopsis").exists())
                .andExpect(jsonPath("$.errors.filmmakerId").exists());

        mockMvc.perform(post("/api/listings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "title": "Valid Title",
                                  "synopsis": "Valid synopsis text.",
                                  "tags": ["%s"],
                                  "filmmakerId": -4
                                }
                                """.formatted("Z".repeat(41))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.filmmakerId").exists());

        // Failed PUT leaves DB unchanged
        mockMvc.perform(put("/api/listings/{id}", filmId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "title": "A",
                                  "synopsis": "No",
                                  "tags": [],
                                  "filmmakerId": %d
                                }
                                """.formatted(ownerId)))
                .andExpect(status().isBadRequest());

        FilmEntry unchanged = filmEntryRepository.findById(filmId).orElseThrow();
        assertEquals("Original Title", unchanged.getTitle());
        assertEquals("Original film synopsis.", unchanged.getSynopsis());
        assertEquals(Set.of("short"), unchanged.getTags());
    }

    @Test
    void patchSupportsPartialNoOpTagClearingAndRejectsExplicitNullWithoutModifyingDb() throws Exception {
        Long ownerId = createProfile("Patch Owner", "patch.owner@cinema.org", "Original owner bio.", "[\"Drama\", \"Short\"]");
        Long filmId = createFilm("Patch Film", "Original film synopsis.", "[\"Documentary\", \"Indie\"]", ownerId);

        // Empty JSON object {} is a valid no-op on both resources
        mockMvc.perform(patch("/api/profiles/{id}", ownerId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name", is("Patch Owner")))
                .andExpect(jsonPath("$.bio", is("Original owner bio.")))
                .andExpect(jsonPath("$.genreTags", containsInAnyOrder("drama", "short")));

        mockMvc.perform(patch("/api/listings/{id}", filmId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title", is("Patch Film")))
                .andExpect(jsonPath("$.synopsis", is("Original film synopsis.")))
                .andExpect(jsonPath("$.tags", containsInAnyOrder("documentary", "indie")));

        // Partial update preserves omitted fields
        mockMvc.perform(patch("/api/profiles/{id}", ownerId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "  Patch Owner Updated  "
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name", is("Patch Owner Updated")))
                .andExpect(jsonPath("$.contactEmail", is("patch.owner@cinema.org")))
                .andExpect(jsonPath("$.bio", is("Original owner bio.")))
                .andExpect(jsonPath("$.genreTags", containsInAnyOrder("drama", "short")));

        // Explicit [] clears tags
        mockMvc.perform(patch("/api/profiles/{id}", ownerId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "genreTags": []
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.genreTags", hasSize(0)));

        mockMvc.perform(patch("/api/listings/{id}", filmId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "tags": []
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.tags", hasSize(0)));

        // Explicit nulls rejected on all required fields for profile PATCH
        for (String payload : List.of(
                "{\"name\": null}",
                "{\"contactEmail\": null}",
                "{\"bio\": null}",
                "{\"genreTags\": null}",
                "{\"bio\": \"abc\"}",
                "{\"contactEmail\": \"   \"}"
        )) {
            mockMvc.perform(patch("/api/profiles/{id}", ownerId)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(payload))
                    .andExpect(status().isBadRequest());
        }

        // Explicit nulls rejected on all required fields for film PATCH
        for (String payload : List.of(
                "{\"title\": null}",
                "{\"synopsis\": null}",
                "{\"tags\": null}",
                "{\"filmmakerId\": null}",
                "{\"filmmakerId\": -1}"
        )) {
            mockMvc.perform(patch("/api/listings/{id}", filmId)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(payload))
                    .andExpect(status().isBadRequest());
        }

        // Verify DB still has exact state from before invalid PATCH requests
        FilmmakerProfile dbProfile = filmmakerProfileRepository.findById(ownerId).orElseThrow();
        assertEquals("Patch Owner Updated", dbProfile.getName());
        assertEquals("Original owner bio.", dbProfile.getBio());
        assertTrue(dbProfile.getGenreTags().isEmpty());

        FilmEntry dbFilm = filmEntryRepository.findById(filmId).orElseThrow();
        assertEquals("Patch Film", dbFilm.getTitle());
        assertEquals("Original film synopsis.", dbFilm.getSynopsis());
        assertTrue(dbFilm.getTags().isEmpty());
    }

    @Test
    void paginationWorksAcrossAllFiveRoutesWithOrderingAndEdgeCases() throws Exception {
        // Out-of-range page on empty database -> 200 with totalPages=0, first=true, last=true
        mockMvc.perform(get("/api/profiles").param("page", "2").param("size", "5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(0)))
                .andExpect(jsonPath("$.page", is(2)))
                .andExpect(jsonPath("$.size", is(5)))
                .andExpect(jsonPath("$.totalElements", is(0)))
                .andExpect(jsonPath("$.totalPages", is(0)))
                .andExpect(jsonPath("$.first", is(true)))
                .andExpect(jsonPath("$.last", is(true)));

        // Create 12 profiles (6 tagged "documentary" and "indie" to test distinctness + pagination)
        List<Long> profileIds = new ArrayList<>();
        for (int i = 1; i <= 12; i++) {
            String tagsJson = i <= 6 ? "[\"Documentary\", \"Indie\"]" : "[\"Animation\"]";
            profileIds.add(createProfile(
                    "Filmmaker " + i,
                    "filmmaker" + i + "@cinema.org",
                    "Biography for filmmaker number " + i,
                    tagsJson
            ));
        }

        // Default page=0, size=10 -> 10 items, totalElements=12, totalPages=2, first=true, last=false
        mockMvc.perform(get("/api/profiles"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(10)))
                .andExpect(jsonPath("$.page", is(0)))
                .andExpect(jsonPath("$.size", is(10)))
                .andExpect(jsonPath("$.totalElements", is(12)))
                .andExpect(jsonPath("$.totalPages", is(2)))
                .andExpect(jsonPath("$.first", is(true)))
                .andExpect(jsonPath("$.last", is(false)))
                .andExpect(jsonPath("$.content[0].id", is(profileIds.get(0).intValue())))
                .andExpect(jsonPath("$.content[9].id", is(profileIds.get(9).intValue())));

        // Middle & last pages with custom size=5
        mockMvc.perform(get("/api/profiles").param("page", "1").param("size", "5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(5)))
                .andExpect(jsonPath("$.first", is(false)))
                .andExpect(jsonPath("$.last", is(false)))
                .andExpect(jsonPath("$.content[0].id", is(profileIds.get(5).intValue())));

        mockMvc.perform(get("/api/profiles").param("page", "2").param("size", "5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(2)))
                .andExpect(jsonPath("$.totalPages", is(3)))
                .andExpect(jsonPath("$.first", is(false)))
                .andExpect(jsonPath("$.last", is(true)));

        // Out-of-range page when data exists
        mockMvc.perform(get("/api/profiles").param("page", "9").param("size", "5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(0)))
                .andExpect(jsonPath("$.totalElements", is(12)))
                .andExpect(jsonPath("$.totalPages", is(3)))
                .andExpect(jsonPath("$.first", is(false)))
                .andExpect(jsonPath("$.last", is(true)));

        // Paginated profile tag search (documentary -> 6 profiles, page=1 size=4 -> 2 items)
        mockMvc.perform(get("/api/profiles/search").param("tag", "documentary").param("page", "1").param("size", "4"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(2)))
                .andExpect(jsonPath("$.totalElements", is(6)))
                .andExpect(jsonPath("$.totalPages", is(2)))
                .andExpect(jsonPath("$.first", is(false)))
                .andExpect(jsonPath("$.last", is(true)));

        // Create 12 film entries: 7 for owner 0, 5 for owner 1
        Long ownerA = profileIds.get(0);
        Long ownerB = profileIds.get(1);
        List<Long> filmIds = new ArrayList<>();
        for (int i = 1; i <= 12; i++) {
            Long owner = i <= 7 ? ownerA : ownerB;
            String tagsJson = i % 2 == 0 ? "[\"Documentary\", \"Short\"]" : "[\"Drama\"]";
            filmIds.add(createFilm(
                    "Film Title " + i,
                    "Detailed synopsis for film entry " + i,
                    tagsJson,
                    owner
            ));
        }

        // GET /api/listings (size=100 max boundary allowed)
        mockMvc.perform(get("/api/listings").param("page", "0").param("size", "100"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(12)))
                .andExpect(jsonPath("$.totalElements", is(12)))
                .andExpect(jsonPath("$.totalPages", is(1)))
                .andExpect(jsonPath("$.first", is(true)))
                .andExpect(jsonPath("$.last", is(true)))
                .andExpect(jsonPath("$.content[0].id", is(filmIds.get(0).intValue())))
                .andExpect(jsonPath("$.content[11].id", is(filmIds.get(11).intValue())));

        // GET /api/listings/search?tag=documentary (6 matches)
        mockMvc.perform(get("/api/listings/search").param("tag", "documentary").param("page", "0").param("size", "4"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(4)))
                .andExpect(jsonPath("$.totalElements", is(6)))
                .andExpect(jsonPath("$.totalPages", is(2)))
                .andExpect(jsonPath("$.first", is(true)))
                .andExpect(jsonPath("$.last", is(false)));

        // GET /api/listings/by-owner/{ownerId} (7 matches for ownerA)
        mockMvc.perform(get("/api/listings/by-owner/{ownerId}", ownerA).param("page", "1").param("size", "4"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(3)))
                .andExpect(jsonPath("$.totalElements", is(7)))
                .andExpect(jsonPath("$.totalPages", is(2)))
                .andExpect(jsonPath("$.first", is(false)))
                .andExpect(jsonPath("$.last", is(true)));

        // Invalid page and size values on all 5 collection routes -> 400
        for (String route : List.of(
                "/api/profiles",
                "/api/profiles/search?tag=documentary",
                "/api/listings",
                "/api/listings/search?tag=documentary",
                "/api/listings/by-owner/" + ownerA
        )) {
            String separator = route.contains("?") ? "&" : "?";
            mockMvc.perform(get(route + separator + "page=-1"))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.status", is(400)));
            mockMvc.perform(get(route + separator + "size=0"))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.status", is(400)));
            mockMvc.perform(get(route + separator + "size=101"))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.status", is(400)));
        }
    }

    @Test
    void parameterValidationMalformedRequestsAndFrameworkStatuses() throws Exception {
        // Zero / negative path IDs -> 400
        mockMvc.perform(get("/api/profiles/0")).andExpect(status().isBadRequest());
        mockMvc.perform(get("/api/profiles/-2")).andExpect(status().isBadRequest());
        mockMvc.perform(get("/api/listings/0")).andExpect(status().isBadRequest());
        mockMvc.perform(get("/api/listings/-5")).andExpect(status().isBadRequest());
        mockMvc.perform(get("/api/listings/by-owner/0")).andExpect(status().isBadRequest());
        mockMvc.perform(get("/api/listings/by-owner/-3")).andExpect(status().isBadRequest());

        // Wrong parameter types -> 400
        mockMvc.perform(get("/api/profiles/not-a-number")).andExpect(status().isBadRequest());
        mockMvc.perform(get("/api/profiles").param("page", "abc")).andExpect(status().isBadRequest());
        mockMvc.perform(get("/api/listings/by-owner/abc")).andExpect(status().isBadRequest());

        // Missing or invalid required search tag -> 400
        mockMvc.perform(get("/api/profiles/search")).andExpect(status().isBadRequest());
        mockMvc.perform(get("/api/listings/search")).andExpect(status().isBadRequest());
        mockMvc.perform(get("/api/profiles/search").param("tag", "   ")).andExpect(status().isBadRequest());
        mockMvc.perform(get("/api/listings/search").param("tag", "T".repeat(41))).andExpect(status().isBadRequest());

        // Malformed JSON -> 400
        mockMvc.perform(post("/api/profiles")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{ malformed json"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status", is(400)))
                .andExpect(jsonPath("$.errors").isEmpty());

        // Preserve framework HTTP statuses (405, 415, 404 unknown route)
        mockMvc.perform(delete("/api/profiles/1"))
                .andExpect(status().isMethodNotAllowed())
                .andExpect(jsonPath("$.status", is(405)));

        mockMvc.perform(post("/api/profiles")
                        .contentType(MediaType.TEXT_PLAIN)
                        .content("plain text"))
                .andExpect(status().isUnsupportedMediaType())
                .andExpect(jsonPath("$.status", is(415)));

        mockMvc.perform(get("/api/unknown-endpoint"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status", is(404)));
    }

    private Long createProfile(String name, String email, String bio, String genreTagsJson) throws Exception {
        MvcResult result = mockMvc.perform(post("/api/profiles")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "%s",
                                  "contactEmail": "%s",
                                  "bio": "%s",
                                  "genreTags": %s
                                }
                                """.formatted(name, email, bio, genreTagsJson)))
                .andExpect(status().isCreated())
                .andReturn();
        return readId(result);
    }

    private Long createFilm(String title, String synopsis, String tagsJson, Long filmmakerId) throws Exception {
        MvcResult result = mockMvc.perform(post("/api/listings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "title": "%s",
                                  "synopsis": "%s",
                                  "tags": %s,
                                  "filmmakerId": %d
                                }
                                """.formatted(title, synopsis, tagsJson, filmmakerId)))
                .andExpect(status().isCreated())
                .andReturn();
        return readId(result);
    }

    private Long readId(MvcResult result) throws Exception {
        JsonNode node = objectMapper.readTree(result.getResponse().getContentAsString());
        return node.get("id").asLong();
    }
}
