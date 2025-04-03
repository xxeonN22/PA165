package cz.fi.muni.pa165.api.commonDto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

import java.time.OffsetDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(name = "ApiResponseDto", description = "Standard response wrapper")
public class ApiResponseDto<T> {

    @Schema(description = "Optional message (success or error explanation)")
    private String message;

    @Schema(description = "Payload data of the response")
    private T data;

    @Schema(description = "Timestamp of the response")
    private OffsetDateTime timestamp;
}