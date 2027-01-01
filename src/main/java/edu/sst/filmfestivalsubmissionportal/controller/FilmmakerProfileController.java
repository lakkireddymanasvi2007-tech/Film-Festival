package edu.sst.filmfestivalsubmissionportal.controller;

import edu.sst.filmfestivalsubmissionportal.dto.FilmmakerProfileCreateRequest;
import edu.sst.filmfestivalsubmissionportal.dto.FilmmakerProfilePageResponse;
import edu.sst.filmfestivalsubmissionportal.dto.FilmmakerProfilePatchRequest;
import edu.sst.filmfestivalsubmissionportal.dto.FilmmakerProfileReplaceRequest;
import edu.sst.filmfestivalsubmissionportal.dto.FilmmakerProfileResponse;
import edu.sst.filmfestivalsubmissionportal.service.FilmmakerProfileService;
import edu.sst.filmfestivalsubmissionportal.validation.TrimmedSize;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;

/**
 * REST controller exposing CRUD, paginated listing, and tag-search endpoints for filmmaker profiles.
 */
@RestController
@Validated
@RequestMapping("/api/profiles")
public class FilmmakerProfileController {

    private final FilmmakerProfileService filmmakerProfileService;

    public FilmmakerProfileController(FilmmakerProfileService filmmakerProfileService) {
        this.filmmakerProfileService = filmmakerProfileService;
    }

    @PostMapping
    public ResponseEntity<FilmmakerProfileResponse> create(
            @Valid @RequestBody FilmmakerProfileCreateRequest request
    ) {
        FilmmakerProfileResponse created = filmmakerProfileService.create(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(created.getId())
                .toUri();
        return ResponseEntity.created(location).body(created);
    }

    @GetMapping
    public ResponseEntity<FilmmakerProfilePageResponse> findAll(
            @RequestParam(name = "page", defaultValue = "0")
            @Min(value = 0, message = "Page index must be 0 or greater")
            int page,
            @RequestParam(name = "size", defaultValue = "10")
            @Min(value = 1, message = "Page size must be at least 1")
            @Max(value = 100, message = "Page size must not exceed 100")
            int size
    ) {
        return ResponseEntity.ok(filmmakerProfileService.findAll(page, size));
    }

    @GetMapping("/search")
    public ResponseEntity<FilmmakerProfilePageResponse> searchByTag(
            @RequestParam("tag")
            @NotBlank(message = "Search tag must not be blank")
            @TrimmedSize(min = 1, max = 40, message = "Search tag must be between 1 and 40 characters after trimming")
            String tag,
            @RequestParam(name = "page", defaultValue = "0")
            @Min(value = 0, message = "Page index must be 0 or greater")
            int page,
            @RequestParam(name = "size", defaultValue = "10")
            @Min(value = 1, message = "Page size must be at least 1")
            @Max(value = 100, message = "Page size must not exceed 100")
            int size
    ) {
        return ResponseEntity.ok(filmmakerProfileService.searchByTag(tag, page, size));
    }

    @GetMapping("/{id}")
    public ResponseEntity<FilmmakerProfileResponse> findById(
            @PathVariable
            @Positive(message = "Filmmaker profile ID must be positive")
            Long id
    ) {
        return ResponseEntity.ok(filmmakerProfileService.findById(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<FilmmakerProfileResponse> replace(
            @PathVariable
            @Positive(message = "Filmmaker profile ID must be positive")
            Long id,
            @Valid @RequestBody FilmmakerProfileReplaceRequest request
    ) {
        return ResponseEntity.ok(filmmakerProfileService.replace(id, request));
    }

    @PatchMapping("/{id}")
    public ResponseEntity<FilmmakerProfileResponse> patch(
            @PathVariable
            @Positive(message = "Filmmaker profile ID must be positive")
            Long id,
            @Valid @RequestBody FilmmakerProfilePatchRequest request
    ) {
        return ResponseEntity.ok(filmmakerProfileService.patch(id, request));
    }
}
