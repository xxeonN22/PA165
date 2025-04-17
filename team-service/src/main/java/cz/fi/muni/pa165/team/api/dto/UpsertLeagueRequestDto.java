package cz.fi.muni.pa165.team.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString
@Schema(name = "UpsertLeagueRequestDto", description = "DTO used for creating and updating a league's basic info")
public class UpsertLeagueRequestDto {

    @NotBlank(message = "League name is required")
    @Schema(description = "Name of the league", example = "Tipsport Extraliga")
    private String name;

    @NotBlank(message = "Country is required")
    @Schema(description = "Country where the league is based", example = "Slovensko")
    private String country;
}