package cz.fi.muni.pa165.user.rest.exceptionhandling;

import cz.fi.muni.pa165.user.exceptions.ConflictException;
import cz.fi.muni.pa165.user.exceptions.ResourceNotFoundException;
import cz.fi.muni.pa165.user.exceptions.UnauthorizedException;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.util.UrlPathHelper;

import java.util.List;

@RestControllerAdvice
public class UserExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(UserExceptionHandler.class);
    private static final UrlPathHelper URL_PATH_HELPER = new UrlPathHelper();

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ApiError> handleResourceNotFound(ResourceNotFoundException ex, HttpServletRequest request) {
        String path = URL_PATH_HELPER.getRequestUri(request);
        log.warn("[UserExceptionHandler] ResourceNotFoundException at {}: {}", path, ex.getMessage());
        return buildError(HttpStatus.NOT_FOUND, ex.getMessage(), path, null);
    }

    @ExceptionHandler(UnauthorizedException.class)
    public ResponseEntity<ApiError> handleUnauthorized(UnauthorizedException ex, HttpServletRequest request) {
        String path = URL_PATH_HELPER.getRequestUri(request);
        log.warn("[UserExceptionHandler] UnauthorizedException at {}: {}", path, ex.getMessage());
        return buildError(HttpStatus.UNAUTHORIZED, ex.getMessage(), path, null);
    }

    @ExceptionHandler(ConflictException.class)
    public ResponseEntity<ApiError> handleConflict(ConflictException ex, HttpServletRequest request) {
        String path = URL_PATH_HELPER.getRequestUri(request);
        log.warn("[UserExceptionHandler] ConflictException at {}: {}", path, ex.getMessage());
        return buildError(HttpStatus.CONFLICT, ex.getMessage(), path, null);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiError> handleValidationException(MethodArgumentNotValidException ex, HttpServletRequest request) {
        String path = URL_PATH_HELPER.getRequestUri(request);
        List<String> fieldErrors = ex.getBindingResult()
                .getFieldErrors()
                .stream()
                .map(err -> err.getField() + ": " + err.getDefaultMessage())
                .toList();

        log.warn("[UserExceptionHandler] Validation failed at {}: {}", path, fieldErrors);
        ApiError apiError = new ApiError(
                HttpStatus.BAD_REQUEST,
                "Validation failed",
                path,
                fieldErrors
        );

        return new ResponseEntity<>(apiError, new HttpHeaders(), apiError.getStatusCode());
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiError> handleAll(Exception ex, HttpServletRequest request) {
        String path = URL_PATH_HELPER.getRequestUri(request);
        Throwable root = getRootCause(ex);
        log.error("[UserExceptionHandler] Unhandled exception at {}: {}", path, root.getMessage(), root);
        return buildError(HttpStatus.INTERNAL_SERVER_ERROR, root.getMessage(), path, null);
    }

    private ResponseEntity<ApiError> buildError(HttpStatus status, String message, String path, List<String> fieldErrors) {
        ApiError apiError = new ApiError(
                status,
                message,
                path,
                fieldErrors
        );
        return new ResponseEntity<>(apiError, new HttpHeaders(), apiError.getStatusCode());
    }

    private Throwable getRootCause(Throwable ex) {
        while (ex.getCause() != null) {
            ex = ex.getCause();
        }
        return ex;
    }
}