package cz.fi.muni.pa165.game.data.repository;

import cz.fi.muni.pa165.game.data.model.Game;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.*;

/**
 * Repository interface for accessing {@link Game} entities from the database.
 * Provides methods to query games by team, league, season, and date.
 */
@Repository
public interface GameRepository extends JpaRepository<Game, Long> {

    /**
     * Finds all games where the given team participated as either the first or second team.
     *
     * @param teamId the ID of the team
     * @return a list of games involving the specified team
     */
    @Query("SELECT g FROM Game g WHERE g.firstTeamId = :teamId OR g.secondTeamId = :teamId")
    List<Game> findByTeamId(@Param("teamId") Long teamId);

    /**
     * Finds all games in a given league for a specific season.
     *
     * @param leagueId   the ID of the league
     * @param seasonYear the year of the season
     * @return a list of games matching the criteria
     */
    List<Game> findByLeagueIdAndSeasonYear(Long leagueId, int seasonYear);

    /**
     * Finds all upcoming games (after today) for a given league and season.
     *
     * @param leagueId   the ID of the league
     * @param seasonYear the year of the season
     * @return a list of upcoming games in the league and season
     */
    @Query("SELECT g FROM Game g WHERE g.leagueId = :leagueId AND g.seasonYear = :seasonYear " +
            "AND g.date > CURRENT_DATE ")
    List<Game> findUpcomingByLeagueAndSeason(Long leagueId, int seasonYear);

    /**
     * Finds all upcoming games (after today) for a given league, season, and team.
     *
     * @param leagueId   the ID of the league
     * @param seasonYear the year of the season
     * @param teamId     the ID of the team
     * @return a list of upcoming games for the team in the specified league and season
     */
    @Query("SELECT g FROM Game g WHERE g.leagueId = :leagueId AND g.seasonYear = :seasonYear " +
            "AND g.date > CURRENT_DATE AND (g.firstTeamId = :teamId OR g.secondTeamId = :teamId)")
    List<Game> findUpcomingByLeagueSeasonAndTeam(Long leagueId, int seasonYear, Long teamId);

    /**
     * Checks if a game already exists between two specific teams at a given date and time.
     *
     * @param firstTeamId  the ID of the first team
     * @param secondTeamId the ID of the second team
     * @param date         the date and time of the game
     * @return {@code true} if such a game exists, {@code false} otherwise
     */
    boolean existsByFirstTeamIdAndSecondTeamIdAndDate(Long firstTeamId, Long secondTeamId, LocalDateTime date);

    /**
     * Default method alias for {@link #existsByFirstTeamIdAndSecondTeamIdAndDate(Long, Long, LocalDateTime)}.
     * Used for semantic clarity.
     *
     * @param firstTeamId  the ID of the first team
     * @param secondTeamId the ID of the second team
     * @param date         the date and time of the game
     * @return {@code true} if the match already exists, {@code false} otherwise
     */
    default boolean matchAlreadyExists(Long firstTeamId, Long secondTeamId, LocalDateTime date) {
        return existsByFirstTeamIdAndSecondTeamIdAndDate(firstTeamId, secondTeamId, date);
    }
}