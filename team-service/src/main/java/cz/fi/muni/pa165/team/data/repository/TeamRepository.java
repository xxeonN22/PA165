package cz.fi.muni.pa165.team.data.repository;

import cz.fi.muni.pa165.team.data.model.Team;
import org.springframework.stereotype.Repository;

import java.util.*;

@Repository
public class TeamRepository {

    private final Map<UUID, Team> teams = new HashMap<>();

    public Optional<Team> findById(UUID id) {
        return Optional.ofNullable(teams.get(id));
    }

    public Optional<Team> findByName(String name) {
        return teams.values().stream()
                .filter(t -> t.getName().equalsIgnoreCase(name))
                .findFirst();
    }

    public List<Team> findAll() {
        return new ArrayList<>(teams.values());
    }

    public void save(Team team) {
        teams.put(team.getId(), team);
    }

    public void delete(UUID id) {
        teams.remove(id);
    }

    public void saveAll(List<Team> teamList) {
        for (Team team : teamList) {
            teams.put(team.getId(), team);
        }
    }
}
