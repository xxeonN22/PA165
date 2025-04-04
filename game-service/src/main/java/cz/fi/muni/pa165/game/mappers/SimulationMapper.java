package cz.fi.muni.pa165.game.mappers;

import cz.fi.muni.pa165.api.playerService.PlayerWithStatsOnlyResponseDto;
import cz.fi.muni.pa165.api.teamService.TeamPlayersStatsResponseDto;
import cz.fi.muni.pa165.game.data.model.PlayerStats;
import cz.fi.muni.pa165.game.data.model.TeamStats;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

/**
 * MapStruct mapper for converting simulation-related DTOs to internal stats models.
 * Used during game simulations to prepare player and team statistics.
 */
@Mapper(componentModel = "spring")
public interface SimulationMapper {

    /**
     * Converts a {@link TeamPlayersStatsResponseDto} to a {@link TeamStats} entity.
     *
     * @param dto the DTO containing team-level simulation statistics
     * @return the corresponding TeamStats entity
     */
    TeamStats toTeamStats(TeamPlayersStatsResponseDto dto);

    /**
     * Converts a {@link PlayerWithStatsOnlyResponseDto} to a {@link PlayerStats} entity.
     * Maps the field {@code id} from the DTO to {@code playerId} in the target.
     *
     * @param dto the DTO containing player-level simulation statistics
     * @return the corresponding PlayerStats entity
     */
    @Mapping(source = "id", target = "playerId")
    PlayerStats toPlayerStats(PlayerWithStatsOnlyResponseDto dto);
}