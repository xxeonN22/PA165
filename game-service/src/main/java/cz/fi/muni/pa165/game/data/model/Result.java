package cz.fi.muni.pa165.game.data.model;

import cz.fi.muni.pa165.data.enums.GameResult;
import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString
@Embeddable
public class Result {

    @Column(name = "first_team_score", nullable = false)
    private int firstTeamScore;

    @Column(name = "second_team_score", nullable = false)
    private int secondTeamScore;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private GameResult result;
}