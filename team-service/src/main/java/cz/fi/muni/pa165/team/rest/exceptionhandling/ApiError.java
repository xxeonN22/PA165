package cz.fi.muni.pa165.team.rest.exceptionhandling;

import org.springframework.http.HttpStatus;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;

public class ApiError {

    private final LocalDateTime timestamp;
    private final int statusCode;
    private final String error;
    private final String message;
    private final String path;
    private final List<String> errors;

    public ApiError(HttpStatus status, String message, String path) {
        this(status, message, path, null);
    }

    public ApiError(HttpStatus status, String message, String path, List<String> errors) {
        this.timestamp = LocalDateTime.now(Clock.systemUTC());
        this.statusCode = status.value();
        this.error = status.name();
        this.message = message;
        this.path = path;
        this.errors = errors;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public int getStatusCode() {
        return statusCode;
    }

    public String getError() {
        return error;
    }

    public String getMessage() {
        return message;
    }

    public String getPath() {
        return path;
    }

    public List<String> getErrors() {
        return errors;
    }

    @Override
    public String toString() {
        return "ApiError{" +
                "timestamp=" + timestamp +
                ", statusCode=" + statusCode +
                ", error='" + error + '\'' +
                ", message='" + message + '\'' +
                ", path='" + path + '\'' +
                ", errors=" + errors +
                '}';
    }
}
