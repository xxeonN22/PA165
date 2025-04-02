package cz.fi.muni.pa165.game.service;

import cz.fi.muni.pa165.game.data.model.Match;
import cz.fi.muni.pa165.game.data.model.MatchResult;

import java.util.List;
import java.util.UUID;

public interface MatchService {

    Match createMatch(Match match);

    Match findMatch(UUID id);

    List<Match> getMatchHistoryByTeam(UUID teamId);

    List<Match> getUpcomingMatchesByTeam(UUID teamId);

    List<Match> getMatchesByLeague(UUID leagueId);

    List<Match> generateMatchSchedule(UUID leagueId, int year);

    MatchResult simulateMatch(UUID teamOneId, UUID teamTwoId);
}
