package edu.sst.filmfestivalsubmissionportal.exception;

import edu.sst.filmfestivalsubmissionportal.dto.ErrorResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.Path;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataAccessResourceFailureException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.QueryTimeoutException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.validation.ObjectError;
import org.springframework.validation.method.ParameterValidationResult;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingPathVariableException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Centralized REST exception handler translating domain, validation, and framework errors into {@link ErrorResponse}.
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(FilmmakerProfileNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleFilmmakerProfileNotFound(
            FilmmakerProfileNotFoundException ex,
            HttpServletRequest request
    ) {
        return buildError(HttpStatus.NOT_FOUND, ex.getMessage(), request, Collections.emptyMap());
    }

    @ExceptionHandler(FilmEntryNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleFilmEntryNotFound(
            FilmEntryNotFoundException ex,
            HttpServletRequest request
    ) {
        return buildError(HttpStatus.NOT_FOUND, ex.getMessage(), request, Collections.emptyMap());
    }

    @ExceptionHandler(DuplicateFilmmakerProfileEmailException.class)
    public ResponseEntity<ErrorResponse> handleDuplicateFilmmakerProfileEmail(
            DuplicateFilmmakerProfileEmailException ex,
            HttpServletRequest request
    ) {
        return buildError(HttpStatus.CONFLICT, ex.getMessage(), request, Collections.emptyMap());
    }

    @ExceptionHandler(InvalidRequestException.class)
    public ResponseEntity<ErrorResponse> handleInvalidRequest(
            InvalidRequestException ex,
            HttpServletRequest request
    ) {
        return buildError(HttpStatus.BAD_REQUEST, ex.getMessage(), request, Collections.emptyMap());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleBodyValidation(
            MethodArgumentNotValidException ex,
            HttpServletRequest request
    ) {
        Map<String, String> errors = new LinkedHashMap<>();
        for (FieldError fieldError : ex.getBindingResult().getFieldErrors()) {
            errors.putIfAbsent(fieldError.getField(), fieldError.getDefaultMessage());
        }
        if (errors.isEmpty()) {
            for (ObjectError globalError : ex.getBindingResult().getGlobalErrors()) {
                errors.putIfAbsent(globalError.getObjectName(), globalError.getDefaultMessage());
            }
        }
        return buildError(HttpStatus.BAD_REQUEST, "Request validation failed", request, errors);
    }

    @ExceptionHandler({ConstraintViolationException.class, HandlerMethodValidationException.class})
    public ResponseEntity<ErrorResponse> handleParameterValidation(
            Exception ex,
            HttpServletRequest request
    ) {
        Map<String, String> errors = new LinkedHashMap<>();
        if (ex instanceof ConstraintViolationException cve) {
            for (ConstraintViolation<?> violation : cve.getConstraintViolations()) {
                String paramName = extractLeafParameterName(violation.getPropertyPath());
                errors.putIfAbsent(paramName, violation.getMessage());
            }
        } else if (ex instanceof HandlerMethodValidationException hmve) {
            for (ParameterValidationResult result : hmve.getParameterValidationResults()) {
                String paramName = result.getMethodParameter().getParameterName();
                String key = paramName != null ? paramName : "parameter";
                result.getResolvableErrors().stream()
                        .findFirst()
                        .ifPresent(err -> errors.putIfAbsent(key, err.getDefaultMessage()));
            }
        }
        return buildError(HttpStatus.BAD_REQUEST, "Request parameter validation failed", request, errors);
    }

    @ExceptionHandler({
            HttpMessageNotReadableException.class,
            MethodArgumentTypeMismatchException.class,
            MissingServletRequestParameterException.class,
            MissingPathVariableException.class
    })
    public ResponseEntity<ErrorResponse> handleMalformedRequest(
            Exception ex,
            HttpServletRequest request
    ) {
        if (ex instanceof MethodArgumentTypeMismatchException mismatch) {
            String paramName = mismatch.getName();
            String msg = "Invalid value for parameter: " + paramName;
            return buildError(HttpStatus.BAD_REQUEST, msg, request, Map.of(paramName, msg));
        }
        if (ex instanceof MissingServletRequestParameterException missing) {
            String paramName = missing.getParameterName();
            String msg = "Missing required query parameter: " + paramName;
            return buildError(HttpStatus.BAD_REQUEST, msg, request, Map.of(paramName, "Required query parameter is missing"));
        }
        if (ex instanceof MissingPathVariableException missingVar) {
            String varName = missingVar.getVariableName();
            String msg = "Missing required path variable: " + varName;
            return buildError(HttpStatus.BAD_REQUEST, msg, request, Map.of(varName, "Required path variable is missing"));
        }
        return buildError(HttpStatus.BAD_REQUEST, "Malformed JSON request body", request, Collections.emptyMap());
    }

    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<ErrorResponse> handleNoResourceFound(
            NoResourceFoundException ex,
            HttpServletRequest request
    ) {
        return buildError(HttpStatus.NOT_FOUND, "Requested endpoint was not found", request, Collections.emptyMap());
    }

    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<ErrorResponse> handleMethodNotSupported(
            HttpRequestMethodNotSupportedException ex,
            HttpServletRequest request
    ) {
        return buildError(
                HttpStatus.METHOD_NOT_ALLOWED,
                "HTTP method " + ex.getMethod() + " is not supported for this endpoint",
                request,
                Collections.emptyMap()
        );
    }

    @ExceptionHandler(HttpMediaTypeNotSupportedException.class)
    public ResponseEntity<ErrorResponse> handleMediaTypeNotSupported(
            HttpMediaTypeNotSupportedException ex,
            HttpServletRequest request
    ) {
        return buildError(
                HttpStatus.UNSUPPORTED_MEDIA_TYPE,
                "Unsupported content type: " + ex.getContentType(),
                request,
                Collections.emptyMap()
        );
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ErrorResponse> handleDataIntegrityViolation(
            DataIntegrityViolationException ex,
            HttpServletRequest request
    ) {
        log.warn("Data integrity violation at {}: {}", request.getRequestURI(), ex.getMostSpecificCause().getMessage());
        return buildError(
                HttpStatus.CONFLICT,
                "Operation conflicts with existing data integrity rules",
                request,
                Collections.emptyMap()
        );
    }

    @ExceptionHandler({DataAccessResourceFailureException.class, QueryTimeoutException.class})
    public ResponseEntity<ErrorResponse> handleDatabaseUnavailable(
            Exception ex,
            HttpServletRequest request
    ) {
        log.error("Database connectivity or timeout error at {}", request.getRequestURI(), ex);
        return buildError(
                HttpStatus.SERVICE_UNAVAILABLE,
                "Database service is temporarily unavailable or timed out",
                request,
                Collections.emptyMap()
        );
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> catchAll(
            Exception ex,
            HttpServletRequest request
    ) {
        log.error("Unhandled exception at {}", request.getRequestURI(), ex);
        return buildError(
                HttpStatus.INTERNAL_SERVER_ERROR,
                "Internal server error",
                request,
                Collections.emptyMap()
        );
    }

    private String extractLeafParameterName(Path propertyPath) {
        String leaf = "parameter";
        for (Path.Node node : propertyPath) {
            if (node.getName() != null && !node.getName().isBlank()) {
                leaf = node.getName();
            }
        }
        return leaf;
    }

    private ResponseEntity<ErrorResponse> buildError(
            HttpStatus status,
            String message,
            HttpServletRequest request,
            Map<String, String> errors
    ) {
        ErrorResponse body = new ErrorResponse(
                status.value(),
                message,
                request.getRequestURI(),
                errors
        );
        return ResponseEntity.status(status).body(body);
    }
}
