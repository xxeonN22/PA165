package cz.fi.muni.pa165.game.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString
@Schema(name = "UpdateResultRequestDto", description = "DTO to update result of a game")
public class UpdateResultRequestDto {

    @Valid
    @NotNull(message = "Result is required")
    @Schema(description = "Result of the match")
    private ResultDto result;
}