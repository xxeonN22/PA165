package cz.fi.muni.pa165.player.mappers;

import cz.fi.muni.pa165.api.teamService.TeamSimpleResponseDto;
import cz.fi.muni.pa165.player.data.model.Team;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface TeamSimpleResponseMapper {
    TeamSimpleResponseDto toDto(Team team);

    Team toEntity(TeamSimpleResponseDto dto);
}