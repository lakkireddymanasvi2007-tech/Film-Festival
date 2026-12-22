package edu.sst.filmfestivalsubmissionportal.controller;

import edu.sst.filmfestivalsubmissionportal.dto.FilmmakerProfileCreateRequest;
import edu.sst.filmfestivalsubmissionportal.dto.FilmmakerProfilePatchRequest;
import edu.sst.filmfestivalsubmissionportal.dto.FilmmakerProfileReplaceRequest;
import edu.sst.filmfestivalsubmissionportal.dto.FilmmakerProfileResponse;
import edu.sst.filmfestivalsubmissionportal.service.FilmmakerProfileService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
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
import java.util.List;

/**
 * REST controller exposing CRUD and tag-search endpoints for filmmaker profiles.
 */
@RestController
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
    public ResponseEntity<List<FilmmakerProfileResponse>> findAll() {
        return ResponseEntity.ok(filmmakerProfileService.findAll());
    }

    @GetMapping("/search")
    public ResponseEntity<List<FilmmakerProfileResponse>> searchByTag(@RequestParam("tag") String tag) {
        return ResponseEntity.ok(filmmakerProfileService.searchByTag(tag));
    }

    @GetMapping("/{id}")
    public ResponseEntity<FilmmakerProfileResponse> findById(@PathVariable Long id) {
        return ResponseEntity.ok(filmmakerProfileService.findById(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<FilmmakerProfileResponse> replace(
            @PathVariable Long id,
            @Valid @RequestBody FilmmakerProfileReplaceRequest request
    ) {
        return ResponseEntity.ok(filmmakerProfileService.replace(id, request));
    }

    @PatchMapping("/{id}")
    public ResponseEntity<FilmmakerProfileResponse> patch(
            @PathVariable Long id,
            @Valid @RequestBody FilmmakerProfilePatchRequest request
    ) {
        return ResponseEntity.ok(filmmakerProfileService.patch(id, request));
    }
}
