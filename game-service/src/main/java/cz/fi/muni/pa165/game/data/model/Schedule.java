package cz.fi.muni.pa165.game.data.model;

import lombok.*;

import java.util.List;
import java.util.Objects;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString
public class Schedule {

    private Long id;

    private Long leagueId;

    private int seasonYear;

    private List<Game> games;

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof Schedule schedule)) return false;
        return getSeasonYear() == schedule.getSeasonYear() && Objects.equals(getLeagueId(), schedule.getLeagueId());
    }

    @Override
    public int hashCode() {
        return Objects.hash(getLeagueId(), getSeasonYear());
    }
}