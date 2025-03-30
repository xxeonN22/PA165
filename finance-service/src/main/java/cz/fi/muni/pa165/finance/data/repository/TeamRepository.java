package cz.fi.muni.pa165.finance.data.repository;

import cz.fi.muni.pa165.finance.data.model.Team;
import org.springframework.stereotype.Repository;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

@Repository
public class TeamRepository {

    private final Map<UUID, Team> teams = new HashMap<>();

    public Optional<Team> findById(UUID id) {
        return Optional.ofNullable(teams.get(id));
    }

    public void updateBudget(UUID id, Float newBudget) {
        Team team = teams.get(id);
        if (team != null) {
            team.setBudget(newBudget);
        }
    }
}
