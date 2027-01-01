package edu.sst.filmfestivalsubmissionportal.dto;

import org.springframework.data.domain.Page;

import java.util.Collections;
import java.util.List;

/**
 * Paginated response DTO wrapping {@link FilmmakerProfileResponse} items.
 */
public class FilmmakerProfilePageResponse {

    private final List<FilmmakerProfileResponse> content;
    private final int page;
    private final int size;
    private final long totalElements;
    private final int totalPages;
    private final boolean first;
    private final boolean last;

    public FilmmakerProfilePageResponse(
            List<FilmmakerProfileResponse> content,
            int page,
            int size,
            long totalElements,
            int totalPages,
            boolean first,
            boolean last
    ) {
        this.content = content != null ? List.copyOf(content) : Collections.emptyList();
        this.page = page;
        this.size = size;
        this.totalElements = totalElements;
        this.totalPages = totalPages;
        this.first = first;
        this.last = last;
    }

    public static FilmmakerProfilePageResponse from(Page<FilmmakerProfileResponse> pageResult) {
        long totalElements = pageResult.getTotalElements();
        boolean noMatches = totalElements == 0;
        return new FilmmakerProfilePageResponse(
                pageResult.getContent(),
                pageResult.getNumber(),
                pageResult.getSize(),
                totalElements,
                noMatches ? 0 : pageResult.getTotalPages(),
                noMatches || pageResult.isFirst(),
                noMatches || pageResult.isLast()
        );
    }

    public List<FilmmakerProfileResponse> getContent() {
        return content;
    }

    public int getPage() {
        return page;
    }

    public int getSize() {
        return size;
    }

    public long getTotalElements() {
        return totalElements;
    }

    public int getTotalPages() {
        return totalPages;
    }

    public boolean isFirst() {
        return first;
    }

    public boolean isLast() {
        return last;
    }
}
