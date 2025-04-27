package cz.fi.muni.pa165.game.data.model;

import cz.fi.muni.pa165.data.model.BaseEntity;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.SQLRestriction;
import org.hibernate.annotations.Where;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.Objects;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder(toBuilder = true)
@ToString(callSuper = true)
@Entity
@Table(name = "games")
@SQLDelete(sql = "UPDATE games SET deleted_at = CURRENT_TIMESTAMP WHERE id = ?")
@SQLRestriction("deleted_at IS NULL")
public class Game extends BaseEntity implements Serializable {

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

    @OneToOne(
            cascade = CascadeType.ALL
    )
    @JoinColumn(name = "result_id", referencedColumnName = "id")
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