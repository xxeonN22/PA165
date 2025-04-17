package cz.fi.muni.pa165.player.repository;

import cz.fi.muni.pa165.data.model.EuropeChampionsLeague;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LeagueRepository extends JpaRepository<EuropeChampionsLeague, Long> {
}