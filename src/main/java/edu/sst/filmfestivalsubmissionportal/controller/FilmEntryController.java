package edu.sst.filmfestivalsubmissionportal.controller;

import edu.sst.filmfestivalsubmissionportal.dto.FilmEntryCreateRequest;
import edu.sst.filmfestivalsubmissionportal.dto.FilmEntryPageResponse;
import edu.sst.filmfestivalsubmissionportal.dto.FilmEntryPatchRequest;
import edu.sst.filmfestivalsubmissionportal.dto.FilmEntryReplaceRequest;
import edu.sst.filmfestivalsubmissionportal.dto.FilmEntryResponse;
import edu.sst.filmfestivalsubmissionportal.service.FilmEntryService;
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
 * REST controller exposing CRUD, paginated listing, tag-search, and owner-lookup endpoints for film entries.
 */
@RestController
@Validated
@RequestMapping("/api/listings")
public class FilmEntryController {

    private final FilmEntryService filmEntryService;

    public FilmEntryController(FilmEntryService filmEntryService) {
        this.filmEntryService = filmEntryService;
    }

    @PostMapping
    public ResponseEntity<FilmEntryResponse> create(@Valid @RequestBody FilmEntryCreateRequest request) {
        FilmEntryResponse created = filmEntryService.create(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(created.getId())
                .toUri();
        return ResponseEntity.created(location).body(created);
    }

    @GetMapping
    public ResponseEntity<FilmEntryPageResponse> findAll(
            @RequestParam(name = "page", defaultValue = "0")
            @Min(value = 0, message = "Page index must be 0 or greater")
            int page,
            @RequestParam(name = "size", defaultValue = "10")
            @Min(value = 1, message = "Page size must be at least 1")
            @Max(value = 100, message = "Page size must not exceed 100")
            int size
    ) {
        return ResponseEntity.ok(filmEntryService.findAll(page, size));
    }

    @GetMapping("/search")
    public ResponseEntity<FilmEntryPageResponse> searchByTag(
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
        return ResponseEntity.ok(filmEntryService.searchByTag(tag, page, size));
    }

    @GetMapping("/by-owner/{ownerId}")
    public ResponseEntity<FilmEntryPageResponse> findByOwnerId(
            @PathVariable
            @Positive(message = "Owner ID must be positive")
            Long ownerId,
            @RequestParam(name = "page", defaultValue = "0")
            @Min(value = 0, message = "Page index must be 0 or greater")
            int page,
            @RequestParam(name = "size", defaultValue = "10")
            @Min(value = 1, message = "Page size must be at least 1")
            @Max(value = 100, message = "Page size must not exceed 100")
            int size
    ) {
        return ResponseEntity.ok(filmEntryService.findByOwnerId(ownerId, page, size));
    }

    @GetMapping("/{id}")
    public ResponseEntity<FilmEntryResponse> findById(
            @PathVariable
            @Positive(message = "Film entry ID must be positive")
            Long id
    ) {
        return ResponseEntity.ok(filmEntryService.findById(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<FilmEntryResponse> replace(
            @PathVariable
            @Positive(message = "Film entry ID must be positive")
            Long id,
            @Valid @RequestBody FilmEntryReplaceRequest request
    ) {
        return ResponseEntity.ok(filmEntryService.replace(id, request));
    }

    @PatchMapping("/{id}")
    public ResponseEntity<FilmEntryResponse> patch(
            @PathVariable
            @Positive(message = "Film entry ID must be positive")
            Long id,
            @Valid @RequestBody FilmEntryPatchRequest request
    ) {
        return ResponseEntity.ok(filmEntryService.patch(id, request));
    }
}
