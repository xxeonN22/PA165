package cz.fi.muni.pa165.game.data.model;

import lombok.*;

import java.time.LocalDateTime;
import java.util.Objects;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder(toBuilder = true)
@ToString
public class Game {

    private Long id;

    private Long leagueId;

    private int seasonYear;

    private Long firstTeamId;

    private Long secondTeamId;

    private LocalDateTime date;

    private Result result;

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof Game game)) return false;
        return getSeasonYear() == game.getSeasonYear() && Objects.equals(getLeagueId(), game.getLeagueId()) && Objects.equals(getFirstTeamId(), game.getFirstTeamId()) && Objects.equals(getSecondTeamId(), game.getSecondTeamId()) && Objects.equals(getDate(), game.getDate());
    }

    @Override
    public int hashCode() {
        return Objects.hash(getLeagueId(), getSeasonYear(), getFirstTeamId(), getSecondTeamId(), getDate());
    }
}