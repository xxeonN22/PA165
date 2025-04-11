package cz.fi.muni.pa165.game.data.model;

import jakarta.persistence.*;
import lombok.*;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.Objects;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder(toBuilder = true)
@ToString
@Entity
@Table(name = "games")
public class Game implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "league_id", nullable = false)
    private Long leagueId;

    @Column(name = "season_year", nullable = false)
    private int seasonYear;

    @Column(name = "first_team_id", nullable = false)
    private Long firstTeamId;

    @Column(name = "second_team_id", nullable = false)
    private Long secondTeamId;

    @Column(nullable = false)
    private LocalDateTime date;

    @Embedded
    private Result result;

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof Game game)) return false;
        return getSeasonYear() == game.getSeasonYear() &&
                Objects.equals(getLeagueId(), game.getLeagueId()) &&
                Objects.equals(getFirstTeamId(), game.getFirstTeamId()) &&
                Objects.equals(getSecondTeamId(), game.getSecondTeamId()) &&
                Objects.equals(getDate(), game.getDate());
    }

    @Override
    public int hashCode() {
        return Objects.hash(getLeagueId(), getSeasonYear(), getFirstTeamId(), getSecondTeamId(), getDate());
    }
}