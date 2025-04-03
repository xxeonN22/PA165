package cz.fi.muni.pa165.game.utils.schedule;

import cz.fi.muni.pa165.game.data.model.Match;

import java.time.LocalDateTime;
import java.util.*;


public class RoundRobinMatchStrategy implements ScheduleGenerationStrategy {

    @Override
    public List<Match> generateSchedule(Set<UUID> teamIds, int year, UUID leagueId) {
        List<UUID> teamsList = new ArrayList<>(teamIds);
        List<Match> matches = new ArrayList<>();

        for (int i = 0; i < teamsList.size(); i++) {
            for (int j = i + 1; j < teamsList.size(); j++) {
                UUID teamOneId = teamsList.get(i);
                UUID teamTwoId = teamsList.get(j);

                matches.add(createMatch(teamOneId, teamTwoId, leagueId));
            }
        }

        Collections.shuffle(matches);

        assignStartTimes(matches, year);

        return matches;
    }

    private Match createMatch(UUID teamOneId, UUID teamTwoId, UUID leagueId) {
        Match match = new Match();
        match.setId(UUID.randomUUID());
        match.setTeamOneId(teamOneId);
        match.setTeamTwoId(teamTwoId);
        match.setLeagueId(leagueId);

        return match;
    }

    private void assignStartTimes(List<Match> matches, int year) {
        LocalDateTime startDate = LocalDateTime.of(year, 10, 1, 18, 0); // Starting date for the season
        for (Match match : matches) {
            match.setStartTime(startDate);
            startDate = startDate.plusDays(2);
        }
    }
}
