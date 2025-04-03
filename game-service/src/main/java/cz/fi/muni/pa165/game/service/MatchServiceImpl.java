package cz.fi.muni.pa165.game.service;

import cz.fi.muni.pa165.api.playerService.PlayerWithStatsOnlyResponseDto;
import cz.fi.muni.pa165.api.teamService.TeamSimpleResponseDto;
import cz.fi.muni.pa165.game.data.model.Match;
import cz.fi.muni.pa165.game.data.model.GameMatchResult;
import cz.fi.muni.pa165.game.data.repository.MatchRepository;
import cz.fi.muni.pa165.game.integration.TeamService;
import cz.fi.muni.pa165.game.utils.prediction.MatchPredictionStrategy;
import cz.fi.muni.pa165.game.utils.schedule.ScheduleGenerationStrategy;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

import java.util.Set;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class MatchServiceImpl implements MatchService {

    private final MatchRepository matchRepository;
    private final TeamService teamService;


    @Override
    public Match createMatch(Match match) {
        Match scheduledMatch = matchRepository.save(match);
        log.info("Match scheduled: {}", scheduledMatch);
        return scheduledMatch;
    }

    @Override
    public Match findMatch(UUID id) {
        return matchRepository.findById(id);

    }

    @Override
    public List<Match> getMatchHistoryByTeam(UUID teamId) {
        return matchRepository.findPastMatchesByTeam(teamId);
    }

    @Override
    public List<Match> getUpcomingMatchesByTeam(UUID teamId) {
        return matchRepository.findPastMatchesByTeam(teamId);
    }

    @Override
    public List<Match> getMatchesByLeague(UUID leagueId) {
        return matchRepository.findAllByLeagueId(leagueId);
    }

    @Override
    public List<Match> generateMatchSchedule(ScheduleGenerationStrategy strategy, UUID leagueId, int year) {
        List<UUID> teamIds = teamService.getTeamsByLeague(leagueId).stream().map(TeamSimpleResponseDto::getId).toList();
        List<Match> matches = strategy.generateSchedule(Set.copyOf(teamIds), year, leagueId);
        return matchRepository.saveAll(matches);
    }

    @Override
    public GameMatchResult simulateMatch(MatchPredictionStrategy predictionStrategy, UUID teamOneId,
                                         UUID teamTwoId) {
        List<Integer> teamOneStats = teamService.getPlayersStatsByTeam(teamOneId).getPlayers().stream().map(
                PlayerWithStatsOnlyResponseDto::getStrength
        ).toList();
        List<Integer> teamTwoStats = teamService.getPlayersStatsByTeam(teamTwoId).getPlayers().stream().map(
                PlayerWithStatsOnlyResponseDto::getStrength
        ).toList();
        return predictionStrategy.predictMatch(teamOneStats, teamTwoStats);
    }
}
