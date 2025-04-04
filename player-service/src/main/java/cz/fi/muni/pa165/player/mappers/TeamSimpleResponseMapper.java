package cz.fi.muni.pa165.player.mappers;

import cz.fi.muni.pa165.api.teamService.TeamSimpleResponseDto;
import cz.fi.muni.pa165.data.model.Team;
import org.mapstruct.Mapper;

/**
 * MapStruct mapper for converting {@link Team} entities to simplified DTOs.
 * This is used when only basic team information (e.g., ID, name, budget) is needed.
 */
@Mapper(componentModel = "spring")
public interface TeamSimpleResponseMapper {

    /**
     * Converts a {@link Team} entity to a {@link TeamSimpleResponseDto}.
     *
     * @param team the team entity to convert
     * @return the simplified team DTO
     */
    TeamSimpleResponseDto toDto(Team team);
}