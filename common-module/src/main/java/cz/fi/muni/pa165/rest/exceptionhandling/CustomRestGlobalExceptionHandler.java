package cz.fi.muni.pa165.rest.exceptionhandling;

import cz.fi.muni.pa165.exceptions.AbstractBusinessException;
import feign.FeignException;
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
public class CustomRestGlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(CustomRestGlobalExceptionHandler.class);
    private static final UrlPathHelper URL_PATH_HELPER = new UrlPathHelper();

    @ExceptionHandler(AbstractBusinessException.class)
    public ResponseEntity<ApiError> handleBusinessException(AbstractBusinessException ex, HttpServletRequest request) {
        String path = URL_PATH_HELPER.getRequestUri(request);
        return ExceptionMapper.toResponseEntity(ex, path);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiError> handleValidationException(MethodArgumentNotValidException ex, HttpServletRequest request) {
        String path = URL_PATH_HELPER.getRequestUri(request);
        List<String> fieldErrors = ex.getBindingResult()
                .getFieldErrors()
                .stream()
                .map(err -> err.getField() + ": " + err.getDefaultMessage())
                .toList();

        log.warn("[GlobalExceptionHandler] Validation failed at {}: {}", path, fieldErrors);
        return buildError(HttpStatus.BAD_REQUEST, "Validation failed", path, fieldErrors);
    }

    @ExceptionHandler(FeignException.class)
    public ResponseEntity<ApiError> handleFeignException(FeignException ex, HttpServletRequest request) {
        String path = URL_PATH_HELPER.getRequestUri(request);
        HttpStatus status = HttpStatus.resolve(ex.status());
        if (status == null) status = HttpStatus.INTERNAL_SERVER_ERROR;

        log.warn("[Feign] {} from downstream service at {}: {}", status, path, ex.getMessage());

        return buildError(status, extractMessage(ex), path, null);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiError> handleUnhandledExceptions(Exception ex, HttpServletRequest request) {
        String path = URL_PATH_HELPER.getRequestUri(request);
        Throwable root = getRootCause(ex);
        log.error("[GlobalExceptionHandler] Unhandled exception at {}: {}", path, root.getMessage(), root);
        return buildError(HttpStatus.INTERNAL_SERVER_ERROR, root.getMessage(), path, null);
    }

    protected ResponseEntity<ApiError> buildError(HttpStatus status, String message, String path, List<String> fieldErrors) {
        ApiError apiError = new ApiError(status, message, path, fieldErrors);
        return new ResponseEntity<>(apiError, new HttpHeaders(), apiError.getStatusCode());
    }

    protected Throwable getRootCause(Throwable ex) {
        while (ex.getCause() != null) {
            ex = ex.getCause();
        }
        return ex;
    }

    private String extractMessage(FeignException ex) {
        try {
            String body = ex.contentUTF8();
            return body != null && !body.isBlank() ? body : ex.getMessage();
        } catch (Exception ignored) {
            return ex.getMessage();
        }
    }
}
