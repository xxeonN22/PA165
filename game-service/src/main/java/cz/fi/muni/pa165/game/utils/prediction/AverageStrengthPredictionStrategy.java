package cz.fi.muni.pa165.game.utils.prediction;

import cz.fi.muni.pa165.data.enums.GameResult;
import cz.fi.muni.pa165.game.data.model.GameMatchResult;

import java.util.List;

public class AverageStrengthPredictionStrategy implements MatchPredictionStrategy {

    @Override
    public GameMatchResult predictMatch(List<Integer> teamOneStats, List<Integer> teamTwoStats) {
        GameMatchResult result = new GameMatchResult();
        double teamOneStrength = teamOneStats.stream().mapToInt(Integer::intValue).average().orElse(0);
        double teamTwoStrength = teamTwoStats.stream().mapToInt(Integer::intValue).average().orElse(0);

        if (teamOneStrength > teamTwoStrength) {
            result.setResult(GameResult.TEAM_ONE_WINS);
        } else if (teamOneStrength < teamTwoStrength) {
            result.setResult(GameResult.TEAM_TWO_WINS);
        } else {
            result.setResult(GameResult.DRAW);
        }
        result.setTeamOneScore((int) Math.round(teamOneStrength));
        result.setTeamTwoScore((int) Math.round(teamTwoStrength));
        return result;
    }
}
