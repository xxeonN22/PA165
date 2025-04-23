package cz.fi.muni.pa165.game.data.repository;

import cz.fi.muni.pa165.game.data.model.Game;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.*;

@Repository
public interface GameRepository extends JpaRepository<Game, Long> {

    @Modifying
    @Query("UPDATE Game g SET g.deletedAt = INSTANT WHERE g.id = :id")
    boolean delete(Long id);

    @Query("SELECT g FROM Game g WHERE g.deletedAt IS NULL AND (g.firstTeamId = :teamId OR g.secondTeamId = :teamId)")
    List<Game> findByTeamId(@Param("teamId") Long teamId);

    List<Game> findByLeagueIdAndSeasonYear(Long leagueId, int seasonYear);

    @Query("SELECT g FROM Game g WHERE g.deletedAt IS NULL AND g.leagueId = :leagueId AND g.seasonYear = :seasonYear " +
            "AND g.date > :currentDate")
    List<Game> findUpcomingByLeagueAndSeason(Long leagueId, int seasonYear);

    @Query("SELECT g FROM Game g WHERE g.deletedAt IS NULL AND g.leagueId = :leagueId AND g.seasonYear = :seasonYear " +
            "AND g.date > :currentDate AND (g.firstTeamId = :teamId OR g.secondTeamId = :teamId)")
    List<Game> findUpcomingByLeagueSeasonAndTeam(Long leagueId, int seasonYear, Long teamId);
}