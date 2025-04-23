package cz.fi.muni.pa165.player.repository;

import cz.fi.muni.pa165.team.data.Team;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TeamRepository extends JpaRepository<Team, Long> {
}