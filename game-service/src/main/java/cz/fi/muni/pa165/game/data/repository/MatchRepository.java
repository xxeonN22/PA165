package cz.fi.muni.pa165.game.data.repository;

import cz.fi.muni.pa165.game.data.model.Match;
import org.springframework.stereotype.Repository;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Repository
public class MatchRepository  {

    private final Map<UUID, Match> matchStore = new HashMap<>();

    /**
     * Finds all past matches played by a team.
     *
     * @param teamId the ID of the team
     * @return a list of matches played by the team
     */
//    @Query("SELECT m FROM Match m WHERE m.teamOne.id = ?1 OR m.teamTwo.id = ?1 AND m.startTime <= CURRENT_TIMESTAMP ORDER BY m.startTime DESC")
    public List<Match> findPastMatchesByTeam(
            UUID teamId) {
        return List.of(new Match());
    }

    /**
     * Finds all matches played by a team in the future.
     * @param teamId
     * @return a list of matches played by the team
     */
//    @Query("SELECT m FROM Match m WHERE m.teamOne.id = ?1 OR m.teamTwo.id = ?1 AND m.startTime > CURRENT_TIMESTAMP ORDER BY m.startTime ASC")
    public List<Match> findFutureMatchesByTeam(
            UUID teamId) {
        return List.of(new Match());
    }

    /**
     * Finds all matches played in a league.
     * @param leagueId
     * @return a list of matches played in the league
     */
    public List<Match> findAllByLeagueId(UUID leagueId) {
        return List.of(new Match());
    }

    /**
     * Finds a match by its ID.
     *
     * @param id the ID of the match
     * @return the match with the given ID
     */
    public Match findById(UUID id) {
        return matchStore.get(id);
    }

    /**
     * Saves a match to the repository.
     *
     * @param match the match to save
     * @return the saved match
     */

    public Match save(Match match) {
        matchStore.put(match.getId(), match);
        return match;
    }
}
