package cz.fi.muni.pa165.game.facade;

import cz.fi.muni.pa165.api.gameService.*;
import cz.fi.muni.pa165.game.mappers.MatchMapper;
import cz.fi.muni.pa165.game.service.MatchService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class MatchFacadeImpl implements MatchFacade {

    private final MatchMapper mapper;
    private final MatchService matchService;

    @Override
    public MatchDto scheduleMatch(ScheduleMatchRequestDto request) {
        return mapper.toMatchDto(matchService.createMatch(mapper.toMatch(request)));
    }

    @Override
    public MatchWithResultDto getMatchDetails(UUID matchId) {
        return mapper.toMatchWithResultDto(matchService.findMatch(matchId));
    }

    @Override
    public List<MatchWithResultDto> getMatchHistoryForTeam(UUID teamId) {
        return matchService.getMatchHistoryByTeam(teamId).stream().map(mapper::toMatchWithResultDto).toList();
    }

    @Override
    public List<MatchDto> getUpcomingMatchesForTeam(UUID teamId) {
        return matchService.getUpcomingMatchesByTeam(teamId).stream().map(mapper::toMatchDto).toList();
    }

    @Override
    public List<MatchDto> getMatchesForLeague(UUID leagueId) {
        return matchService.getMatchesByLeague(leagueId).stream().map(mapper::toMatchDto).toList();
    }

    @Override
    public List<MatchDto> generateMatchSchedule(GenerateMatchScheduleRequestDto request) {
        return matchService.generateMatchSchedule(request.getLeagueId(), request.getSeasonYear()).stream()
                .map(mapper::toMatchDto)
                .toList();
    }

    @Override
    public MatchResultDto simulateMatch(MatchSimulationRequestDto request) {
        return mapper.toMatchResultDto(matchService.simulateMatch(request.getTeamOneId(), request.getTeamTwoId()));
    }
}
