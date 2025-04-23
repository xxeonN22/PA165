package cz.fi.muni.pa165.team.data.repository;

import cz.fi.muni.pa165.data.model.EuropeChampionsLeague;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface EuropeChampionsLeagueRepository extends JpaRepository<EuropeChampionsLeague, Long> {
    /**
     * Finds all leagues that are not soft-deleted.
     *
     * @return list of active leagues
     */
    @Query("SELECT league FROM EuropeChampionsLeague league WHERE league.deletedAt IS NULL")
    List<EuropeChampionsLeague> findAllActive();

    /**
     * Finds an active league by its ID.
     *
     * @param id the league ID
     * @return optional active league
     */
    @Query("SELECT league FROM EuropeChampionsLeague league WHERE league.id = :id AND league.deletedAt IS NULL")
    Optional<EuropeChampionsLeague> findActiveById(@Param("id") Long id);

    /**
     * Checks if a league with the given name exists and is not soft-deleted.
     *
     * @param name the name of the league
     * @return true if a non-deleted league with the same name exists, false otherwise
     */
    @Query("""
                SELECT CASE WHEN COUNT(league) > 0 THEN true ELSE false END
                FROM EuropeChampionsLeague league
                WHERE LOWER(league.name) = LOWER(:name)
                  AND league.deletedAt IS NULL
            """)
    boolean existsByNameAndActive(@Param("name") String name);

    /**
     * Checks if a league with the given name exists (excluding a specific league ID), and is not soft-deleted.
     *
     * @param name the name of the league
     * @param excludeId the ID of the league to exclude
     * @return true if a conflicting league exists, false otherwise
     */
    @Query("""
                SELECT CASE WHEN COUNT(league) > 0 THEN true ELSE false END
                FROM EuropeChampionsLeague league
                WHERE LOWER(league.name) = LOWER(:name)
                  AND league.deletedAt IS NULL
                  AND league.id <> :excludeId
            """)
    boolean existsByNameAndActiveExcludingId(@Param("name") String name,
                                             @Param("excludeId") Long excludeId);
}