package cz.fi.muni.pa165.team.data.repository;

import cz.fi.muni.pa165.team.data.model.Manager;
import org.springframework.stereotype.Repository;

import java.util.*;

@Repository
public class ManagerRepository {

    private final Map<UUID, Manager> managers = new HashMap<>();

    public Optional<Manager> findById(UUID id) {
        return Optional.ofNullable(managers.get(id));
    }

    public List<Manager> findAll() {
        return new ArrayList<>(managers.values());
    }

    public void save(Manager manager) {
        managers.put(manager.getId(), manager);
    }

    public void delete(UUID id) {
        managers.remove(id);
    }

    public Optional<Manager> findByTeamId(UUID teamId) {
        return managers.values().stream()
                .filter(manager -> manager.getTeam() != null && manager.getTeam().getId().equals(teamId))
                .findFirst();
    }

    public boolean existsById(UUID id) {
        return managers.containsKey(id);
    }
}