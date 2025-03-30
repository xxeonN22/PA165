package cz.fi.muni.pa165.team.mappers;

import cz.fi.muni.pa165.team.api.dto.*;
import cz.fi.muni.pa165.team.data.model.Team;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(componentModel = "spring", uses = {
        PlayerMapper.class,
        ManagerMapper.class,
        EuropeChampionsLeagueMapper.class
})
public interface TeamMapper {

    TeamDto toDto(Team team);

    Team toEntity(TeamDto dto);

    List<TeamDto> toDtoList(List<Team> teams);

    TeamPlayersResponseDto toTeamPlayersResponseDto(Team team);

    TeamPlayersStatsResponseDto toTeamPlayersStatsResponseDto(Team team);

    AssignManagerTeamResponseDto toAssignManagerResponseDto(Team team);

    AssignTeamToLeagueResponseDto toAssignTeamToLeagueResponseDto(Team team);

    TeamSimpleResponseDto toSimpleDto(Team team);

    List<TeamSimpleResponseDto> toSimpleDtoList(List<Team> teams);
}
