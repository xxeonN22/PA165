package cz.fi.muni.pa165.game.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString
@Schema(name = "RetrieveUpcomingMatchesRequestDto", description = "DTO to retrieve upcoming matches in a league, optionally filtered by team")
public class RetrieveUpcomingMatchesRequestDto {

    @NotNull(message = "League ID is required")
    @Schema(description = "UUID of the league", example = "d290f1ee-6c54-4b01-90e6-d701748f0851")
    private UUID leagueId;

    @Min(value = 1900, message = "Season year must be realistic")
    @Max(value = 2100, message = "Season year must be realistic")
    @Schema(description = "Year of the season", example = "2025")
    private int seasonYear;

    @Schema(description = "Optional team ID to filter upcoming matches", example = "d290f1ee-6c54-4b01-90e6-d701748f0851")
    private UUID teamId;
}