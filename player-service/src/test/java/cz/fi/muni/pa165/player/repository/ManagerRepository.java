package cz.fi.muni.pa165.player.repository;

import cz.fi.muni.pa165.data.model.Manager;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ManagerRepository extends JpaRepository<Manager, Long> {
}