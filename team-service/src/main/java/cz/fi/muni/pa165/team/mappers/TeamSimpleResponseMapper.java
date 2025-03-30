package cz.fi.muni.pa165.team.mappers;

import cz.fi.muni.pa165.team.api.dto.TeamSimpleResponseDto;
import cz.fi.muni.pa165.team.data.model.Team;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface TeamSimpleResponseMapper {
    TeamSimpleResponseDto toDto(Team team);

    Team toEntity(TeamSimpleResponseDto dto);
}
