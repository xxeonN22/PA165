package cz.fi.muni.pa165.team.mappers;

import cz.fi.muni.pa165.api.teamService.BaseTeamDto;
import cz.fi.muni.pa165.api.teamService.TeamDetailResponseDto;
import cz.fi.muni.pa165.api.teamService.TeamDto;
import cz.fi.muni.pa165.api.teamService.TeamWithLeagueAndManagerDto;
import cz.fi.muni.pa165.data.model.Team;
import cz.fi.muni.pa165.team.api.dto.CreateTeamRequestDto;
import cz.fi.muni.pa165.team.api.dto.TeamWithoutIdDto;
import cz.fi.muni.pa165.team.api.dto.UpdateTeamRequestDto;
import org.mapstruct.InheritInverseConfiguration;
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
    @Mapping(target = "team.id", source = "id")
    @Mapping(target = "team.name", source = "name")
    TeamDto toDto(Team team);

    /**
     * Inverse conversion of {@link #toDto(Team)}.
     * Converts a {@link TeamDto} back to a {@link Team} entity.
     *
     * @param dto the team DTO
     * @return the corresponding team entity
     */
    @InheritInverseConfiguration
    Team toEntity(TeamDto dto);

    /**
     * Converts an {@link UpdateTeamRequestDto} to a {@link Team} entity.
     * Typically used to apply updates to an existing team.
     *
     * @param dto the update request DTO
     * @return the corresponding team entity with updated fields
     */
    Team toEntity(UpdateTeamRequestDto dto);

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
    @Mapping(target = "team.id", source = "id")
    @Mapping(target = "team.name", source = "name")
    TeamWithLeagueAndManagerDto toTeamWithLeagueAndManagerDto(Team team);

    /**
     * Converts a {@link CreateTeamRequestDto} to a {@link Team} entity.
     * The ID field is ignored and typically generated during persistence.
     *
     * @param dto the create team request DTO
     * @return the corresponding team entity
     */
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "league", ignore = true)
    @Mapping(target = "managerId", ignore = true)
    Team toEntity(CreateTeamRequestDto dto);

    /**
     * Converts a {@link TeamWithoutIdDto} to a {@link Team} entity,
     *
     * @param dto the team without id DTO
     * @return the corresponding team entity
     */
    Team toEntity(TeamWithoutIdDto dto);

    /**
     * Converts a {@link Team} entity to a {@link BaseTeamDto} dto,
     *
     * @param team the team entity
     * @return the corresponding BaseTeamDto
     */
    BaseTeamDto toBaseTeamDto(Team team);
}