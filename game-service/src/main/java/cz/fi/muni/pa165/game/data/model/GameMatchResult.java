package cz.fi.muni.pa165.game.data.model;

import cz.fi.muni.pa165.data.enums.GameResult;
import lombok.Data;
import lombok.NoArgsConstructor;



import java.util.UUID;

@Data
@NoArgsConstructor
public class GameMatchResult {

    private UUID id;
    private int teamOneScore;
    private int teamTwoScore;
    private GameResult result;
    private UUID matchId;


}
