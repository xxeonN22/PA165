package cz.fi.muni.pa165.player.data.repository;

import cz.fi.muni.pa165.data.model.Player;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Repository;

import java.util.*;

@Repository
public interface PlayerRepository extends JpaRepository<Player, Long> {

    List<Player> findByTeamId(@NonNull Long teamId);

    boolean existsById(@NonNull Long id);
}