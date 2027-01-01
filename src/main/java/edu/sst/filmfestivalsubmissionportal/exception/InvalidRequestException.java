package edu.sst.filmfestivalsubmissionportal.exception;

/**
 * Thrown when request data or parameters reaching the service layer are invalid.
 */
public class InvalidRequestException extends RuntimeException {

    public InvalidRequestException(String message) {
        super(message);
    }
}
