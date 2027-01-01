package edu.sst.filmfestivalsubmissionportal.validation;

import edu.sst.filmfestivalsubmissionportal.dto.FilmEntryPatchRequest;
import edu.sst.filmfestivalsubmissionportal.dto.FilmmakerProfilePatchRequest;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

/**
 * Rejects explicit {@code null} values in PATCH DTOs while allowing omitted properties.
 */
public class PatchNonNullFieldsValidator implements ConstraintValidator<ValidPatchNonNullFields, Object> {

    @Override
    public boolean isValid(Object value, ConstraintValidatorContext context) {
        if (value == null) {
            return true;
        }

        boolean valid = true;
        context.disableDefaultConstraintViolation();

        if (value instanceof FilmmakerProfilePatchRequest dto) {
            valid &= checkNonNull(dto.isNameProvided(), dto.getName(), "name", "Filmmaker name must not be null", context);
            valid &= checkNonNull(dto.isContactEmailProvided(), dto.getContactEmail(), "contactEmail", "Contact email must not be null", context);
            valid &= checkNonNull(dto.isBioProvided(), dto.getBio(), "bio", "Bio must not be null", context);
            valid &= checkNonNull(dto.isGenreTagsProvided(), dto.getGenreTags(), "genreTags", "Genre tags array must not be null", context);
        } else if (value instanceof FilmEntryPatchRequest dto) {
            valid &= checkNonNull(dto.isTitleProvided(), dto.getTitle(), "title", "Film title must not be null", context);
            valid &= checkNonNull(dto.isSynopsisProvided(), dto.getSynopsis(), "synopsis", "Synopsis must not be null", context);
            valid &= checkNonNull(dto.isTagsProvided(), dto.getTags(), "tags", "Tags array must not be null", context);
            valid &= checkNonNull(dto.isFilmmakerIdProvided(), dto.getFilmmakerId(), "filmmakerId", "Filmmaker ID must not be null", context);
        }

        return valid;
    }

    private boolean checkNonNull(
            boolean provided,
            Object fieldValue,
            String fieldName,
            String message,
            ConstraintValidatorContext context
    ) {
        if (provided && fieldValue == null) {
            context.buildConstraintViolationWithTemplate(message)
                    .addPropertyNode(fieldName)
                    .addConstraintViolation();
            return false;
        }
        return true;
    }
}
