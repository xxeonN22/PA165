package cz.fi.muni.pa165.game.utils.schedule;

import cz.fi.muni.pa165.game.data.model.Match;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

public class RoundRobinMatchStrategyTest {

    /**
     * Test to ensure that no match results in a team being scheduled
     * to play against itself.
     */
    @Test
    public void givenSchedule_noSelfMatches() {
        RoundRobinMatchStrategy strategy = new RoundRobinMatchStrategy();

        Set<UUID> teamIds = generateTeamIds(4); // Generate 4 team UUIDs
        int year = LocalDate.now().getYear();
        UUID leagueId = UUID.randomUUID();

        List<Match> matches = strategy.generateSchedule(teamIds, year, leagueId);

        for (Match match : matches) {
            assertNotEquals(match.getTeamOneId(), match.getTeamTwoId(),
                    "A team is playing against itself");
        }
    }

    /**
     * Test to ensure that there are no duplicate matches in the schedule
     * (e.g., no match like "team1 vs team2" and "team2 vs team1").
     */
    @Test
    public void givenSchedule_noDuplicateMatches() {
        RoundRobinMatchStrategy strategy = new RoundRobinMatchStrategy();

        Set<UUID> teamIds = generateTeamIds(4);
        int year = LocalDate.now().getYear();
        UUID leagueId = UUID.randomUUID();

        List<Match> matches = strategy.generateSchedule(teamIds, year, leagueId);

        Set<String> seenMatches = new HashSet<>();
        for (Match match : matches) {
            String matchKey = createMatchKey(match.getTeamOneId(), match.getTeamTwoId());
            assertFalse(seenMatches.contains(matchKey),
                    "Duplicate match found: " + match.getTeamOneId() + " vs " + match.getTeamTwoId());
            seenMatches.add(matchKey);
        }
    }

    /**
     * Test to ensure that the total number of match combinations
     * is as expected based on the number of teams.
     */
    @Test
    public void givenSchedule_correctMatchCountGenerated() {
        RoundRobinMatchStrategy strategy = new RoundRobinMatchStrategy();

        int numberOfTeams = 4;
        Set<UUID> teamIds = generateTeamIds(numberOfTeams);
        int year = LocalDate.now().getYear();
        UUID leagueId = UUID.randomUUID();

        List<Match> matches = strategy.generateSchedule(teamIds, year, leagueId);

        int expectedMatchCount = numberOfTeams * (numberOfTeams - 1) / 2;
        assertEquals(expectedMatchCount, matches.size(),
                "The number of generated matches is not as expected");
    }


    private String createMatchKey(UUID teamOneId, UUID teamTwoId) {
        return teamOneId.compareTo(teamTwoId) < 0
                ? teamOneId + "-" + teamTwoId
                : teamTwoId + "-" + teamOneId;
    }


    private Set<UUID> generateTeamIds(int count) {
        Set<UUID> teamIds = new HashSet<>();
        for (int i = 0; i < count; i++) {
            teamIds.add(UUID.randomUUID());
        }
        return teamIds;
    }
}
