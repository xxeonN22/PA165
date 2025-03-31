package cz.fi.muni.pa165.team.mappers;

import cz.fi.muni.pa165.api.teamService.TeamDto;
import cz.fi.muni.pa165.api.teamService.TeamPlayersStatsResponseDto;
import cz.fi.muni.pa165.api.teamService.TeamSimpleResponseDto;
import cz.fi.muni.pa165.data.model.Team;
import cz.fi.muni.pa165.team.api.dto.AssignManagerTeamResponseDto;
import cz.fi.muni.pa165.team.api.dto.AssignTeamToLeagueResponseDto;
import cz.fi.muni.pa165.team.api.dto.TeamPlayersResponseDto;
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
