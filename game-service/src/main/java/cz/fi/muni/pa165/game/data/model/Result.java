package cz.fi.muni.pa165.game.data.model;

import cz.fi.muni.pa165.data.enums.GameResult;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString
@EqualsAndHashCode
public class Result {

    private int firstTeamScore;

    private int secondTeamScore;

    private GameResult result;
}