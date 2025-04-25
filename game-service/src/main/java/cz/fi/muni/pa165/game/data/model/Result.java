package cz.fi.muni.pa165.game.data.model;

import cz.fi.muni.pa165.data.enums.GameResult;
import cz.fi.muni.pa165.data.model.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

import java.io.Serializable;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString
@Entity
@Table(name = "results")
public class Result extends BaseEntity implements Serializable {

    @Column(name = "first_team_score", nullable = false)
    private int firstTeamScore;

    @Column(name = "second_team_score", nullable = false)
    private int secondTeamScore;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private GameResult result;
}