package cz.fi.muni.pa165.player.data.model;

import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

@Setter
@Getter
public class Team implements Serializable {

    private UUID id;
    private String name;
    private Float budget;
    private Manager manager;
    private List<Player> players;
    private EuropeChampionsLeague league;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Team team)) return false;
        return Objects.equals(getName(), team.getName());
    }

    @Override
    public int hashCode() {
        return Objects.hash(getName());
    }

    @Override
    public String toString() {
        return "Team{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", budget=" + budget +
                ", manager=" + (manager != null ? manager.getEmail() : "null") +
                ", league=" + (league != null ? league.getName() : "null") +
                ", players=" + (players != null ? players.size() : 0) +
                '}';
    }
}