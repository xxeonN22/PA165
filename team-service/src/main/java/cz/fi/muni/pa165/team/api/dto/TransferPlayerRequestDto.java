package cz.fi.muni.pa165.team.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString
@Schema(name = "TransferPlayerRequestDto", description = "DTO for transferring player between teams")
public class TransferPlayerRequestDto {

    @NotNull
    @Schema(description = "Team from which the player is being transferred")
    private UUID fromTeamId;

    @NotNull
    @Schema(description = "Target team for the transfer")
    private UUID toTeamId;

    @NotNull
    @Schema(description = "ID of the player being transferred")
    private UUID playerId;
}