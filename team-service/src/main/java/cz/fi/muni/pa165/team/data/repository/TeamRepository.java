package cz.fi.muni.pa165.team.data.repository;

import cz.fi.muni.pa165.data.model.Team;
import org.springframework.stereotype.Repository;

import java.util.*;

@Repository
public class TeamRepository {

    private final Map<UUID, Team> teams = new HashMap<>();

    public Optional<Team> findById(UUID id) {
        return Optional.ofNullable(teams.get(id));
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
}