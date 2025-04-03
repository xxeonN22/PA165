package cz.fi.muni.pa165.game.service;

import cz.fi.muni.pa165.game.data.model.Match;

import cz.fi.muni.pa165.game.data.model.GameMatchResult;
import cz.fi.muni.pa165.game.utils.prediction.MatchPredictionStrategy;
import cz.fi.muni.pa165.game.utils.schedule.ScheduleGenerationStrategy;

import java.util.List;
import java.util.UUID;

public interface MatchService {

    Match createMatch(Match match);

    Match findMatch(UUID id);

    List<Match> getMatchHistoryByTeam(UUID teamId);

    List<Match> getUpcomingMatchesByTeam(UUID teamId);

    List<Match> getMatchesByLeague(UUID leagueId);

    List<Match> generateMatchSchedule(ScheduleGenerationStrategy strategy, UUID leagueId, int year);

    GameMatchResult simulateMatch(MatchPredictionStrategy predictionStrategy, UUID teamOneId, UUID teamTwoId);
}
