package cz.fi.muni.pa165.game.util;

import cz.fi.muni.pa165.data.enums.GameResult;
import cz.fi.muni.pa165.game.data.model.Game;
import cz.fi.muni.pa165.game.data.model.Result;

import java.time.LocalDateTime;

public class GameDataFactory {

    public static Result createResult(int firstScore, int secondScore) {
        GameResult resultEnum = firstScore > secondScore
                ? GameResult.TEAM_ONE_WINS
                : (firstScore < secondScore ? GameResult.TEAM_TWO_WINS : GameResult.DRAW);

        return Result.builder()
                .firstTeamScore(firstScore)
                .secondTeamScore(secondScore)
                .result(resultEnum)
                .build();
    }

    public static Game createGame(Long leagueId, int seasonYear, Long team1Id, Long team2Id, LocalDateTime date, Result result) {
        return Game.builder()
                .leagueId(leagueId)
                .seasonYear(seasonYear)
                .firstTeamId(team1Id)
                .secondTeamId(team2Id)
                .date(date)
                .result(result)
                .build();
    }
}