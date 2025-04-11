package cz.fi.muni.pa165.data.model;

import lombok.*;

import java.io.Serializable;
import java.util.List;
import java.util.Objects;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder(toBuilder = true)
@ToString
public class Team implements Serializable {

    private Long id;

    private String name;

    private Float budget;

    private Manager manager;

    private List<Player> players;

    private EuropeChampionsLeague league;

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof Team team)) return false;
        return Objects.equals(getName(), team.getName()) &&
                Objects.equals(getManager(), team.getManager()) &&
                Objects.equals(getLeague(), team.getLeague());
    }

    @Override
    public int hashCode() {
        return Objects.hash(getName(), getManager(), getLeague());
    }
}