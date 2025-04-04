package cz.fi.muni.pa165.game.data.repository;

import cz.fi.muni.pa165.game.data.model.Game;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.*;

@Repository
public class GameRepository {

    private final Map<UUID, Game> games = new HashMap<>();

    public Optional<Game> findById(UUID id) {
        return Optional.ofNullable(games.get(id));
    }

    public List<Game> findAll() {
        return new ArrayList<>(games.values());
    }

    public void save(Game game) {
        games.put(game.getId(), game);
    }

    public void delete(UUID id) {
        games.remove(id);
    }

    public boolean existsById(UUID id) {
        return games.containsKey(id);
    }

    public List<Game> findByTeamId(UUID teamId) {
        return games.values().stream()
                .filter(game ->
                        game.getFirstTeamId().equals(teamId) ||
                                game.getSecondTeamId().equals(teamId))
                .toList();
    }

    public List<Game> findByLeagueIdAndSeasonYear(UUID leagueId, int seasonYear) {
        return games.values().stream()
                .filter(game -> leagueId.equals(game.getLeagueId()) && game.getSeasonYear() == seasonYear)
                .toList();
    }

    public List<Game> findUpcomingByLeagueAndSeason(UUID leagueId, int seasonYear) {
        return games.values().stream()
                .filter(game ->
                        leagueId.equals(game.getLeagueId()) &&
                                game.getSeasonYear() == seasonYear &&
                                game.getDate().isAfter(LocalDateTime.now()))
                .toList();
    }

    public List<Game> findUpcomingByLeagueSeasonAndTeam(UUID leagueId, int seasonYear, UUID teamId) {
        return games.values().stream()
                .filter(game ->
                        leagueId.equals(game.getLeagueId()) &&
                                game.getSeasonYear() == seasonYear &&
                                game.getDate().isAfter(LocalDateTime.now()) &&
                                (game.getFirstTeamId().equals(teamId) || game.getSecondTeamId().equals(teamId)))
                .toList();
    }
}