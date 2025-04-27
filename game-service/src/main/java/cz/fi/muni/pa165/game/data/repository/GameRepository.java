package cz.fi.muni.pa165.game.data.repository;

import cz.fi.muni.pa165.game.data.model.Game;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.*;

@Repository
public interface GameRepository extends JpaRepository<Game, Long> {

    @Query("SELECT g FROM Game g WHERE g.firstTeamId = :teamId OR g.secondTeamId = :teamId")
    List<Game> findByTeamId(@Param("teamId") Long teamId);

    List<Game> findByLeagueIdAndSeasonYear(Long leagueId, int seasonYear);

    @Query("SELECT g FROM Game g WHERE g.leagueId = :leagueId AND g.seasonYear = :seasonYear " +
            "AND g.date > CURRENT_DATE ")
    List<Game> findUpcomingByLeagueAndSeason(Long leagueId, int seasonYear);

    @Query("SELECT g FROM Game g WHERE g.leagueId = :leagueId AND g.seasonYear = :seasonYear " +
            "AND g.date > CURRENT_DATE AND (g.firstTeamId = :teamId OR g.secondTeamId = :teamId)")
    List<Game> findUpcomingByLeagueSeasonAndTeam(Long leagueId, int seasonYear, Long teamId);

    boolean existsByFirstTeamIdAndSecondTeamIdAndDate(Long firstTeamId, Long secondTeamId, LocalDateTime date);

    default boolean matchAlreadyExists(Long firstTeamId, Long secondTeamId, LocalDateTime date) {
        return existsByFirstTeamIdAndSecondTeamIdAndDate(firstTeamId, secondTeamId, date);
    }
}