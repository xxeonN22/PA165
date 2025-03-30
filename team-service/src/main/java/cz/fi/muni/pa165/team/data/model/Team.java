package cz.fi.muni.pa165.team.data.model;

import java.io.Serializable;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

public class Team implements Serializable {

    private UUID id;
    private String name;
    private Float budget;
    private Manager manager;
    private List<Player> players;
    private EuropeChampionsLeague league;

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Float getBudget() {
        return budget;
    }

    public void setBudget(Float budget) {
        this.budget = budget;
    }

    public Manager getManager() {
        return manager;
    }

    public void setManager(Manager manager) {
        this.manager = manager;
    }

    public List<Player> getPlayers() {
        return players;
    }

    public void setPlayers(List<Player> players) {
        this.players = players;
    }

    public EuropeChampionsLeague getLeague() {
        return league;
    }

    public void setLeague(EuropeChampionsLeague league) {
        this.league = league;
    }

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
