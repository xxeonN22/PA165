package cz.fi.muni.pa165.team.data.repository;

import cz.fi.muni.pa165.data.model.EuropeChampionsLeague;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface EuropeChampionsLeagueRepository extends JpaRepository<EuropeChampionsLeague, Long> {
}