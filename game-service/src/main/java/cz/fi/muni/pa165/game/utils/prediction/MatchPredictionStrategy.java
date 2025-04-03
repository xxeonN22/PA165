package cz.fi.muni.pa165.game.utils.prediction;



import cz.fi.muni.pa165.game.data.model.GameMatchResult;

import java.util.List;

public interface MatchPredictionStrategy {

    GameMatchResult predictMatch(List<Integer> teamOneStats, List<Integer> teamTwoStats);
}
