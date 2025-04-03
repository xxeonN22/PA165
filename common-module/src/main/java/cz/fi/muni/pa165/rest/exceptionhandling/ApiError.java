package cz.fi.muni.pa165.rest.exceptionhandling;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import org.springframework.http.HttpStatus;

import java.time.Clock;
import java.time.OffsetDateTime;
import java.util.List;

@Getter
@ToString
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Schema(description = "Standard error structure for API responses")
public class ApiError {

    @Schema(description = "Timestamp when the error occurred", example = "2025-03-31T12:34:56Z")
    private OffsetDateTime timestamp;

    @Schema(description = "HTTP status code", example = "400")
    private int statusCode;

    @Schema(description = "HTTP status description", example = "BAD_REQUEST")
    private String error;

    @Schema(description = "Main error message", example = "Validation failed")
    private String message;

    @Schema(description = "Path of the failed request", example = "/api/teams/123")
    private String path;

    @Schema(description = "Detailed error messages (e.g. for validation)", example = "[\"name must not be blank\"]")
    private List<String> errors;

    public ApiError(HttpStatus status, String message, String path, List<String> errors) {
        this.timestamp = OffsetDateTime.now(Clock.systemUTC());
        this.statusCode = status.value();
        this.error = status.name();
        this.message = message;
        this.path = path;
        this.errors = errors;
    }

    public ApiError(HttpStatus status, String message, String path) {
        this(status, message, path, null);
    }
}