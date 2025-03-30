package cz.fi.muni.pa165.team.data.repository;

import cz.fi.muni.pa165.team.data.model.EuropeChampionsLeague;
import org.springframework.stereotype.Repository;

import java.util.*;

@Repository
public class EuropeChampionsLeagueRepository {

    private final Map<UUID, EuropeChampionsLeague> leagues = new HashMap<>();

    public Optional<EuropeChampionsLeague> findById(UUID id) {
        return Optional.ofNullable(leagues.get(id));
    }

    public Optional<EuropeChampionsLeague> findByName(String name) {
        return leagues.values().stream()
                .filter(l -> l.getName().equalsIgnoreCase(name))
                .findFirst();
    }

    public List<EuropeChampionsLeague> findAll() {
        return new ArrayList<>(leagues.values());
    }

    public void save(EuropeChampionsLeague league) {
        leagues.put(league.getId(), league);
    }

    public void delete(UUID id) {
        leagues.remove(id);
    }
}
