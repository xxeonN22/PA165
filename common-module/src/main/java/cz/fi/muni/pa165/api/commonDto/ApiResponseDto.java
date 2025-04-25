package cz.fi.muni.pa165.api.commonDto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

import java.time.Clock;
import java.time.Instant;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString
@Schema(name = "ApiResponseDto", description = "Standard response wrapper")
public class ApiResponseDto<T> {

    @Schema(description = "Optional message (success or error explanation)")
    private String message;

    @Schema(description = "HTTP status code of the response", example = "200")
    private int statusCode;

    @Schema(description = "Payload data of the response")
    private T data;

    @Schema(description = "Timestamp of the response")
    private Instant timestamp;

    public static <T> ApiResponseDto<T> ok(String message, T data) {
        return ApiResponseDto.<T>builder()
                .message(message)
                .statusCode(200)
                .data(data)
                .timestamp(Instant.now(Clock.systemUTC()))
                .build();
    }

    public static <T> ApiResponseDto<T> created(String message, T data) {
        return ApiResponseDto.<T>builder()
                .message(message)
                .statusCode(201)
                .data(data)
                .timestamp(Instant.now(Clock.systemUTC()))
                .build();
    }

    public static <T> ApiResponseDto<T> ok(String message) {
        return ApiResponseDto.<T>builder()
                .message(message)
                .statusCode(200)
                .timestamp(Instant.now(Clock.systemUTC()))
                .build();
    }

    public static <T> ApiResponseDto<T> fail(String message, int statusCode) {
        return ApiResponseDto.<T>builder()
                .statusCode(statusCode)
                .message(message)
                .data(null)
                .timestamp(Instant.now(Clock.systemUTC()))
                .build();
    }
}