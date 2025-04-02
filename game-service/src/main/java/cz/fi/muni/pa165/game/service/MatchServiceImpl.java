package cz.fi.muni.pa165.game.service;

import cz.fi.muni.pa165.data.enums.GameResult;
import cz.fi.muni.pa165.exceptions.ResourceNotFoundException;
import cz.fi.muni.pa165.game.data.model.Match;
import cz.fi.muni.pa165.game.data.model.MatchResult;
import cz.fi.muni.pa165.game.data.repository.MatchRepository;
import cz.fi.muni.pa165.game.integration.TeamService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.Random;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class MatchServiceImpl implements MatchService {

    private final MatchRepository matchRepository;
    private final TeamService teamService;

    @Override
    public Match createMatch(Match match) {
        return matchRepository.save(match);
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
    public List<Match> generateMatchSchedule(UUID leagueId, int year) {
//        List<UUID> teamIds = matchRepository.findTeamIdsByLeagueId(leagueId);
//
//        if (teamIds.size() < 2) {
//            throw new IllegalArgumentException("A league must have at least two teams to generate a match schedule.");
//        }
//
//        // Initialize a list to store generated matches
//        List<Match> schedule = new ArrayList<>();
//
//        // Generate round-robin schedule for the year
//        for (int round = 0; round < teamIds.size() - 1; round++) {
//            for (int i = 0; i < teamIds.size() / 2; i++) {
//                UUID teamOne = teamIds.get(i);
//                UUID teamTwo = teamIds.get(teamIds.size() - 1 - i);
//
//                Match match = new Match();
//                match.setLeagueId(leagueId);
//                match.setYear(year);
//                match.setTeamOneId(teamOne);
//                match.setTeamTwoId(teamTwo);
//                match.setDate(generateRandomMatchDate(year, round + 1)); // Random date in the year for round
//
//                schedule.add(match);
//            }
//
//            // Rotate teams for the next round (fix one team, rotate the rest)
//            rotateTeams(teamIds);
//        }
//
//        // Save generated schedule to the database
//        schedule = matchRepository.saveAll(schedule);
//
//        return schedule;
        return null;
    }

    // Helper method to generate random match dates
    private LocalDate generateRandomMatchDate(int year, int round) {
        Random random = new Random();
        int month = random.nextInt(12) + 1; // Random month between 1 and 12
        int dayOfMonth = random.nextInt(28) + 1; // Random day to avoid invalid dates
        return LocalDate.of(year, month, dayOfMonth).plusWeeks(round); // Offset by round
    }

    // Helper method to rotate teams for round-robin scheduling
    private void rotateTeams(List<UUID> teamIds) {
        if (teamIds.size() <= 2) {
            return; // No rotation needed for 2 teams
        }
        UUID last = teamIds.remove(teamIds.size() - 1);
        teamIds.add(1, last); // Insert the last team after the first team
    }


    @Override
    public MatchResult simulateMatch(UUID teamOneId, UUID teamTwoId) {
        return delphiOracleMatchSimulation(teamOneId, teamTwoId);
    }

    private MatchResult delphiOracleMatchSimulation(UUID teamOneId, UUID teamTwoId) {
        long seed = teamOneId.hashCode() ^ teamTwoId.hashCode();

        Random random = new Random(seed);

        int teamOneScore = random.nextInt(5);
        int teamTwoScore = random.nextInt(5);
        GameResult gameResult = GameResult.values()[random.nextInt(GameResult.values().length)];

        MatchResult result = new MatchResult();
        result.setTeamOneScore(teamOneScore);
        result.setTeamTwoScore(teamTwoScore);
        result.setGameResult(gameResult);
        return result;

    }
}
