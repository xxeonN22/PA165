package cz.fi.muni.pa165.game.config;

import cz.fi.muni.pa165.data.enums.GameResult;
import cz.fi.muni.pa165.game.data.model.GameMatchResult;
import cz.fi.muni.pa165.game.data.model.Match;
import cz.fi.muni.pa165.game.data.repository.MatchRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.ApplicationListener;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class InsertInitialDataService implements ApplicationListener<ApplicationReadyEvent> {

    private static final String LEAGUE_ID = "123e4567-e89b-12d3-a456-426614174000";
    private static final String TEAM_ONE_ID = "123e4567-e89b-12d3-a456-426614174001";
    private static final String TEAM_TWO_ID = "123e4567-e89b-12d3-a456-426614174002";
    private static final String TEAM_THREE_ID = "123e4567-e89b-12d3-a456-426614174003";

    private final MatchRepository matchRepository;

    @Override
    public void onApplicationEvent(ApplicationReadyEvent event) {
        matchRepository.save(createMatch(TEAM_ONE_ID, TEAM_TWO_ID, LEAGUE_ID, true));
        matchRepository.save(createMatch(TEAM_TWO_ID, TEAM_THREE_ID, LEAGUE_ID, true));
        matchRepository.save(createMatch(TEAM_THREE_ID, TEAM_ONE_ID, LEAGUE_ID, false));
        matchRepository.save(createMatch(TEAM_ONE_ID, TEAM_THREE_ID, LEAGUE_ID, false));

        System.out.println(matchRepository.findAll());
    }

    private Match createMatch(String teamOneId, String teamTwoId, String leagueId, boolean isFinished) {
        Match match = new Match();
        match.setId(UUID.randomUUID());
        match.setTeamOneId(UUID.fromString(teamOneId));
        match.setTeamTwoId(UUID.fromString(teamTwoId));
        match.setLeagueId(UUID.fromString(leagueId));
        match.setStartTime(isFinished ? LocalDateTime.now().minusDays(1) : LocalDateTime.now().plusDays(1));
        if (isFinished) {
            int teamOneScore = (int) (Math.random() * 5);
            int teamTwoScore = (int) (Math.random() * 5);
            match.setGameMatchResult(createResult(
                    UUID.fromString(teamOneId),
                    UUID.fromString(teamTwoId),
                    teamOneScore,
                    teamTwoScore
            ));
        } else {
            match.setGameMatchResult(null);
        }
        return match;
    }

    private GameMatchResult createResult(UUID teamOneId, UUID teamTwoId, int teamOneScore, int teamTwoScore) {
        GameMatchResult result = new GameMatchResult();
        result.setId(UUID.randomUUID());
        result.setTeamOneScore(teamOneScore);
        result.setTeamTwoScore(teamTwoScore);
        result.setResult(
                teamOneScore > teamTwoScore ? GameResult.TEAM_ONE_WINS :
                        teamOneScore < teamTwoScore ? GameResult.TEAM_TWO_WINS : GameResult.DRAW
        );

        return result;
    }
}
