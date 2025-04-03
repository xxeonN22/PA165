package cz.fi.muni.pa165.game.facade;

import cz.fi.muni.pa165.api.gameService.*;
import cz.fi.muni.pa165.game.mappers.GameMatchMapper;
import cz.fi.muni.pa165.game.mappers.GameMatchResultMapper;
import cz.fi.muni.pa165.game.service.MatchService;
import cz.fi.muni.pa165.game.utils.prediction.AverageStrengthPredictionStrategy;
import cz.fi.muni.pa165.game.utils.schedule.RoundRobinMatchStrategy;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class MatchFacadeImpl implements MatchFacade {

    private final GameMatchMapper matchMapper;
    private final GameMatchResultMapper matchResultMapper;
    private final MatchService matchService;

    @Override
    public MatchDto scheduleMatch(ScheduleMatchRequestDto request) {
        return matchMapper.toMatchDto(matchService.createMatch(matchMapper.toMatch(request)));
    }

    @Override
    public MatchWithResultDto getMatchDetails(UUID matchId) {
        return matchMapper.toMatchWithResultDto(matchService.findMatch(matchId));
    }

    @Override
    public List<MatchWithResultDto> getMatchHistoryForTeam(UUID teamId) {
        return matchService.getMatchHistoryByTeam(teamId).stream().map(matchMapper::toMatchWithResultDto).toList();
    }

    @Override
    public List<MatchDto> getUpcomingMatchesForTeam(UUID teamId) {
        return matchService.getUpcomingMatchesByTeam(teamId).stream().map(matchMapper::toMatchDto).toList();
    }

    @Override
    public List<MatchDto> getMatchesForLeague(UUID leagueId) {
        return matchService.getMatchesByLeague(leagueId).stream().map(matchMapper::toMatchDto).toList();
    }

    @Override
    public List<MatchDto> generateMatchSchedule(GenerateMatchScheduleRequestDto request) {
        return matchService.generateMatchSchedule(new RoundRobinMatchStrategy(),
                        request.getLeagueId(), request.getSeasonYear()).stream()
                .map(matchMapper::toMatchDto)
                .toList();
    }

    @Override
    public MatchResultDto simulateMatch(MatchSimulationRequestDto request) {
        return matchResultMapper.toMatchResultDto(matchService.simulateMatch(new AverageStrengthPredictionStrategy(), request.getTeamOneId(), request.getTeamTwoId()));
    }
}
