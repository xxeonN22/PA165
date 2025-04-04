package cz.fi.muni.pa165.rest.exceptionhandling;

import cz.fi.muni.pa165.exceptions.*;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.HashMap;
import java.util.Map;

/**
 * Centralized mapper to convert custom exceptions into HTTP responses.
 */
public class ExceptionMapper {

    private static final Map<Class<? extends AbstractBusinessException>, HttpStatus> STATUS_MAP = new HashMap<>();

    static {
        STATUS_MAP.put(UnauthorizedException.class, HttpStatus.UNAUTHORIZED);
        STATUS_MAP.put(ForbiddenOperationException.class, HttpStatus.FORBIDDEN);
        STATUS_MAP.put(ResourceNotFoundException.class, HttpStatus.NOT_FOUND);
        STATUS_MAP.put(ConflictException.class, HttpStatus.CONFLICT);
        STATUS_MAP.put(InvalidRequestException.class, HttpStatus.BAD_REQUEST);
        STATUS_MAP.put(InvalidOperationException.class, HttpStatus.UNPROCESSABLE_ENTITY);
    }

    public static ResponseEntity<ApiError> toResponseEntity(AbstractBusinessException ex, String path) {
        HttpStatus status = STATUS_MAP.getOrDefault(ex.getClass(), HttpStatus.INTERNAL_SERVER_ERROR);
        ApiError apiError = new ApiError(status, ex.getMessage(), path, null);
        return new ResponseEntity<>(apiError, status);
    }
}