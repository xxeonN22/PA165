package cz.fi.muni.pa165.player.data.repository;

import cz.fi.muni.pa165.player.data.Player;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repository interface for managing {@link Player} entities.
 * Provides methods for common database operations.
 */
@Repository
public interface PlayerRepository extends JpaRepository<Player, Long> {

    /**
     * Retrieves all players assigned to a specific team.
     *
     * @param teamId the ID of the team
     * @return a list of players belonging to the specified team
     */
    List<Player> findByTeamId(@NonNull Long teamId);

    /**
     * Checks whether a player with the given ID exists.
     *
     * @param id the ID of the player
     * @return {@code true} if a player with the specified ID exists, {@code false} otherwise
     */
    boolean existsById(@NonNull Long id);

    /**
     * Retrieves all players who are not assigned to any team (free agents).
     *
     * @return a list of free agent players (players without a team)
     */
    List<Player> findByTeamIdIsNull();
}