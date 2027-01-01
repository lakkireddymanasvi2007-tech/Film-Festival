package edu.sst.filmfestivalsubmissionportal.exception;

/**
 * Thrown when creating or updating a filmmaker profile conflicts with an existing contact email.
 */
public class DuplicateFilmmakerProfileEmailException extends RuntimeException {

    public DuplicateFilmmakerProfileEmailException(String email) {
        super("A filmmaker profile already exists with contact email: " + email);
    }
}
