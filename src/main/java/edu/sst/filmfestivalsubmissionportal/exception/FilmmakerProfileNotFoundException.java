package edu.sst.filmfestivalsubmissionportal.exception;

/**
 * Thrown when a requested filmmaker profile or film entry owner ID does not exist.
 */
public class FilmmakerProfileNotFoundException extends RuntimeException {

    public FilmmakerProfileNotFoundException(String message) {
        super(message);
    }

    public FilmmakerProfileNotFoundException(Long id) {
        super("Filmmaker profile not found with id: " + id);
    }
}
