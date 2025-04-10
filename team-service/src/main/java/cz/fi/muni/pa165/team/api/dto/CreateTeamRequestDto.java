package cz.fi.muni.pa165.team.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString
@Schema(name = "CreateTeamRequestDto", description = "DTO used for creating a new team")
public class CreateTeamRequestDto {

    @Valid
    @NotNull(message = "Team details are required")
    @Schema(description = "Basic team details (name, budget) – ID will be generated")
    private TeamWithoutIdDto team;

    @NotNull(message = "League ID is required")
    @Schema(description = "ID of the league the team belongs to", example = "1")
    private Long leagueId;

    @Schema(description = "ID of the manager assigned to the team (nullable)", example = "1")
    private Long managerId;

    @NotNull(message = "List of player IDs must be provided")
    @Schema(description = "List of player IDs to be assigned to the team", example = "[\"1\"]")
    private List<@NotNull(message = "Player ID cannot be null") Long> playerIds;
}