package cz.fi.muni.pa165.team.data.repository;

import cz.fi.muni.pa165.team.data.Team;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TeamRepository extends JpaRepository<Team, Long> {

    /**
     * Finds all teams that are not soft-deleted.
     *
     * @return list of active teams
     */
    @Query("SELECT team FROM Team team WHERE team.deletedAt IS NULL")
    List<Team> findAllActive();

    /**
     * Finds an active team by its ID.
     *
     * @param id the team ID
     * @return optional active team
     */
    @Query("SELECT team FROM Team team WHERE team.id = :id AND team.deletedAt IS NULL")
    Optional<Team> findActiveById(@Param("id") Long id);

    /**
     * Finds all teams that are not soft-deleted and do not have a manager assigned.
     *
     * @return list of available teams
     */
    @Query("SELECT team FROM Team team WHERE team.deletedAt IS NULL AND team.managerId IS NULL")
    List<Team> findAvailableTeams();

    /**
     * Finds all active teams (not soft deleted) assigned to a specific league.
     *
     * @param leagueId the ID of the league
     * @return list of teams belonging to the league
     */
    @Query("SELECT team FROM Team team WHERE team.deletedAt IS NULL AND team.league.id = :leagueId")
    List<Team> findByLeagueIdAndActive(@Param("leagueId") Long leagueId);

    /**
     * Checks if a team with the given name exists in the specified league and is not soft-deleted.
     *
     * @param name     the team name (case-insensitive)
     * @param leagueId the ID of the league
     * @return true if such a team exists, false otherwise
     */
    @Query("""
                SELECT CASE WHEN COUNT(team) > 0 THEN true ELSE false END
                FROM Team team
                WHERE LOWER(team.name) = LOWER(:name)
                  AND team.deletedAt IS NULL
                  AND team.league.id = :leagueId
            """)
    boolean existsByNameInLeagueAndActive(@Param("name") String name, @Param("leagueId") Long leagueId);

    /**
     * Checks if a team with the given name exists in the specified league, excluding a specific team (by ID),
     * and is not soft-deleted.
     *
     * @param name          the team name (case-insensitive)
     * @param leagueId      the ID of the league
     * @param excludeTeamId the ID of the team to exclude from the check
     * @return true if a conflicting team exists, false otherwise
     */
    @Query("""
                SELECT CASE WHEN COUNT(team) > 0 THEN true ELSE false END
                FROM Team team
                WHERE LOWER(team.name) = LOWER(:name)
                  AND team.deletedAt IS NULL
                  AND team.league.id = :leagueId
                  AND team.id <> :excludeTeamId
            """)
    boolean existsByNameInLeagueAndActiveExcludingTeam(@Param("name") String name,
                                                       @Param("leagueId") Long leagueId,
                                                       @Param("excludeTeamId") Long excludeTeamId);

    /**
     * Checks whether any active (not soft-deleted) team is already assigned to the given manager ID.
     *
     * @param managerId the manager ID
     * @return true if the manager is already assigned to a team, false otherwise
     */
    @Query("""
    SELECT CASE WHEN COUNT(team) > 0 THEN true ELSE false END
    FROM Team team
    WHERE team.deletedAt IS NULL AND team.managerId = :managerId
""")
    boolean existsByManagerIdAndActive(@Param("managerId") Long managerId);
}