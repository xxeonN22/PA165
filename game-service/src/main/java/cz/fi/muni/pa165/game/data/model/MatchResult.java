package cz.fi.muni.pa165.game.data.model;

import cz.fi.muni.pa165.data.enums.GameResult;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;


import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
public class MatchResult {

    private UUID id;
    private UUID teamOneId;
    private int teamOneScore;
    private int teamTwoScore;
    private GameResult gameResult;
    private UUID matchId;


}
