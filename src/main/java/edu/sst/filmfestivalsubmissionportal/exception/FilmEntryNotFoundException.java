package edu.sst.filmfestivalsubmissionportal.exception;

/**
 * Thrown when a requested film entry ID does not exist.
 */
public class FilmEntryNotFoundException extends RuntimeException {

    public FilmEntryNotFoundException(String message) {
        super(message);
    }

    public FilmEntryNotFoundException(Long id) {
        super("Film entry not found with id: " + id);
    }
}
