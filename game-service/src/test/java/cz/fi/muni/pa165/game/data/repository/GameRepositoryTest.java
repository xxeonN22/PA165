package cz.fi.muni.pa165.game.data.repository;

import cz.fi.muni.pa165.game.data.model.Game;
import cz.fi.muni.pa165.game.util.TestDataFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class GameRepositoryTest {

    private GameRepository gameRepository;

    @BeforeEach
    void setUp() {
        gameRepository = new GameRepository();
    }

    @Test
    void saveAndFindById_shouldReturnGame() {
        Game game = TestDataFactory.createGame();
        gameRepository.save(game);

        Optional<Game> found = gameRepository.findById(game.getId());
        assertThat(found).isPresent().contains(game);
    }

    @Test
    void findAll_shouldReturnAllGames() {
        Game game1 = TestDataFactory.createGame();
        Game game2 = TestDataFactory.createGame().toBuilder()
                .id(UUID.randomUUID())
                .build();

        gameRepository.save(game1);
        gameRepository.save(game2);

        List<Game> allGames = gameRepository.findAll();
        assertThat(allGames).containsExactlyInAnyOrder(game1, game2);
    }

    @Test
    void delete_shouldRemoveGame() {
        Game game = TestDataFactory.createGame();
        gameRepository.save(game);

        gameRepository.delete(game.getId());

        assertThat(gameRepository.findById(game.getId())).isNotPresent();
    }

    @Test
    void existsById_shouldReturnCorrectValue() {
        Game game = TestDataFactory.createGame();
        gameRepository.save(game);

        assertThat(gameRepository.existsById(game.getId())).isTrue();
        assertThat(gameRepository.existsById(UUID.randomUUID())).isFalse();
    }

    @Test
    void findByTeamId_shouldReturnGamesForTeam() {
        Game game = TestDataFactory.createGame();
        gameRepository.save(game);

        List<Game> found = gameRepository.findByTeamId(game.getFirstTeamId());
        assertThat(found).containsExactly(game);
    }

    @Test
    void findByLeagueIdAndSeasonYear_shouldReturnMatchingGames() {
        Game game = TestDataFactory.createGame();
        gameRepository.save(game);

        List<Game> found = gameRepository.findByLeagueIdAndSeasonYear(game.getLeagueId(), game.getSeasonYear());
        assertThat(found).containsExactly(game);
    }

    @Test
    void findUpcomingByLeagueAndSeason_shouldReturnFutureGamesOnly() {
        Game futureGame = TestDataFactory.createGame();
        Game pastGame = futureGame.toBuilder()
                .id(UUID.randomUUID())
                .date(LocalDateTime.now().minusDays(3))
                .build();

        gameRepository.save(futureGame);
        gameRepository.save(pastGame);

        List<Game> found = gameRepository.findUpcomingByLeagueAndSeason(futureGame.getLeagueId(), futureGame.getSeasonYear());
        assertThat(found).containsExactly(futureGame);
    }

    @Test
    void findUpcomingByLeagueSeasonAndTeam_shouldFilterCorrectly() {
        Game futureGame = TestDataFactory.createGame();
        Game otherGame = futureGame.toBuilder()
                .id(UUID.randomUUID())
                .firstTeamId(UUID.randomUUID())
                .build();

        gameRepository.save(futureGame);
        gameRepository.save(otherGame);

        List<Game> found = gameRepository.findUpcomingByLeagueSeasonAndTeam(
                futureGame.getLeagueId(),
                futureGame.getSeasonYear(),
                futureGame.getFirstTeamId()
        );

        assertThat(found).containsExactly(futureGame);
    }
}