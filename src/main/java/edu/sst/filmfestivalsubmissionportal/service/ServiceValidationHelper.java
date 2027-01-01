package edu.sst.filmfestivalsubmissionportal.service;

import edu.sst.filmfestivalsubmissionportal.exception.InvalidRequestException;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import java.util.LinkedHashSet;
import java.util.Locale;
import java.util.Set;

/**
 * Shared validation and pagination helper methods for portal service classes.
 */
final class ServiceValidationHelper {

    private static final int MIN_PAGE_SIZE = 1;
    private static final int MAX_PAGE_SIZE = 100;
    private static final int MAX_TAGS = 10;
    private static final int MIN_TAG_LENGTH = 1;
    private static final int MAX_TAG_LENGTH = 40;

    private ServiceValidationHelper() {
    }

    static Pageable buildPageable(int page, int size) {
        if (page < 0) {
            throw new InvalidRequestException("Page index must be 0 or greater");
        }
        if (size < MIN_PAGE_SIZE || size > MAX_PAGE_SIZE) {
            throw new InvalidRequestException("Page size must be between 1 and 100");
        }
        return PageRequest.of(page, size, Sort.by(Sort.Direction.ASC, "id"));
    }

    static String requireTrimmedText(String value, String fieldName, int minLen, int maxLen) {
        if (value == null || value.trim().isEmpty()) {
            throw new InvalidRequestException(fieldName + " must not be null or blank");
        }
        String trimmed = value.trim();
        if (trimmed.length() < minLen || trimmed.length() > maxLen) {
            throw new InvalidRequestException(
                    fieldName + " must be between " + minLen + " and " + maxLen + " characters after trimming"
            );
        }
        return trimmed;
    }

    static Set<String> normalizeTags(Set<String> rawTags, String arrayLabel, String itemLabel) {
        if (rawTags == null) {
            throw new InvalidRequestException(arrayLabel + " must not be null");
        }
        if (rawTags.size() > MAX_TAGS) {
            throw new InvalidRequestException(arrayLabel + " must contain at most " + MAX_TAGS + " elements");
        }
        Set<String> normalized = new LinkedHashSet<>();
        for (String tag : rawTags) {
            normalized.add(requireTrimmedText(tag, itemLabel, MIN_TAG_LENGTH, MAX_TAG_LENGTH).toLowerCase(Locale.ROOT));
        }
        return normalized;
    }

    static void requirePositiveId(Long id, String label) {
        if (id == null || id <= 0) {
            throw new InvalidRequestException(label + " must be positive");
        }
    }
}
