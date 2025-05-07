package cz.fi.muni.pa165.team.mappers;

import cz.fi.muni.pa165.api.teamService.*;
import cz.fi.muni.pa165.team.data.Team;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

/**
 * MapStruct mapper for converting between {@link Team} entities and various DTOs.
 * Supports nested mappings for manager, players, and league using other mappers.
 */
@Mapper(componentModel = "spring", uses = {
        PlayerMapper.class,
        ManagerMapper.class,
        EuropeChampionsLeagueMapper.class
})
public interface TeamMapper {

    /**
     * Converts a {@link Team} entity to a {@link TeamDto}, extracting basic team properties.
     *
     * @param team the team entity
     * @return the corresponding TeamDto containing basic team info
     */
    TeamDto toDto(Team team);

    /**
     * Converts a {@link Team} entity to a detailed DTO {@link TeamDetailResponseDto},
     * including nested manager, league, and players information.
     *
     * @param team the team entity
     * @return the detailed team DTO
     */
    TeamDetailResponseDto toTeamDetailDto(Team team);

    /**
     * Converts a {@link Team} entity to a {@link TeamWithLeagueAndManagerDto},
     * containing information about the team, its league, and its manager.
     *
     * @param team the team entity
     * @return the team DTO with league and manager data
     */
    @Mapping(target = "team", expression = "java(toBaseTeamDto(team))")
    TeamWithLeagueAndManagerDto toTeamWithLeagueAndManagerDto(Team team);

    /**
     * Converts a {@link Team} entity to a {@link BaseTeamDto} DTO.
     *
     * @param team the team entity
     * @return the corresponding BaseTeamDto
     */
    BaseTeamDto toBaseTeamDto(Team team);

    /**
     * Converts a {@link Team} entity to a {@link TeamSimpleResponseDto},
     * containing only basic lightweight team information (id, name, budget).
     *
     * @param team the team entity
     * @return the corresponding TeamSimpleResponseDto
     */
    TeamSimpleResponseDto toSimpleDto(Team team);
}