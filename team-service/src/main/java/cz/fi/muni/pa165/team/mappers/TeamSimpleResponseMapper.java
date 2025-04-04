package cz.fi.muni.pa165.team.mappers;

import cz.fi.muni.pa165.api.teamService.TeamSimpleResponseDto;
import cz.fi.muni.pa165.data.model.Team;
import org.mapstruct.Mapper;

/**
 * MapStruct mapper for converting between {@link Team} entities and simplified team DTOs.
 * Intended for lightweight representations where only basic team data is needed.
 */
@Mapper(componentModel = "spring")
public interface TeamSimpleResponseMapper {

    /**
     * Converts a {@link Team} entity to a {@link TeamSimpleResponseDto}.
     * Typically used when only basic team details (e.g. ID, name) are required.
     *
     * @param team the team entity to convert
     * @return the simplified team DTO
     */
    TeamSimpleResponseDto toDto(Team team);

    /**
     * Converts a {@link TeamSimpleResponseDto} back to a {@link Team} entity.
     * Useful in cases where simplified data needs to be mapped into a full model.
     *
     * @param dto the simplified team DTO
     * @return the corresponding team entity
     */
    Team toEntity(TeamSimpleResponseDto dto);
}
