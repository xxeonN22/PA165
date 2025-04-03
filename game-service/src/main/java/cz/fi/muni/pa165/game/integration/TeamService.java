package cz.fi.muni.pa165.game.integration;

import cz.fi.muni.pa165.api.teamService.TeamPlayersStatsResponseDto;
import cz.fi.muni.pa165.api.teamService.TeamSimpleResponseDto;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.service.annotation.GetExchange;

import java.util.List;
import java.util.UUID;

public interface TeamService {

    @GetExchange("/teams/league/{leagueId}")
    List<TeamSimpleResponseDto> getTeamsByLeague(@PathVariable("leagueId") UUID leagueId);

    @GetExchange("/teams/{teamId}/players/stats")
    TeamPlayersStatsResponseDto getPlayersStatsByTeam(@PathVariable("teamId") UUID teamId);
}
