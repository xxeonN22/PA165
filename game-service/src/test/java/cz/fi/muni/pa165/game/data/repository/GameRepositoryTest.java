package cz.fi.muni.pa165.game.data.repository;

import cz.fi.muni.pa165.game.data.model.Game;
import cz.fi.muni.pa165.game.util.TestDataFactory;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
class GameRepositoryTest {

    @Autowired
    private GameRepository gameRepository;

    @Test
    void existsById_shouldReturnCorrectValue() {
        Game game = TestDataFactory.createGame();
        gameRepository.save(game);

        assertThat(gameRepository.existsById(game.getId())).isTrue();
        assertThat(gameRepository.existsById(100L)).isFalse();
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
        Game pastGame = TestDataFactory.createGame().toBuilder()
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
        Game otherGame = TestDataFactory.createGame().toBuilder()
                .firstTeamId(2L)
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

    @Test
    void findByTeamId_shouldReturnGamesWhenTeamIsSecond() {
        Game game = TestDataFactory.createGame()
                .toBuilder()
                .firstTeamId(99L)
                .secondTeamId(123L)
                .build();
        gameRepository.save(game);

        List<Game> found = gameRepository.findByTeamId(123L);
        assertThat(found).containsExactly(game);
    }

    @Test
    void findByTeamId_whenNoGamesExist_shouldReturnEmptyList() {
        List<Game> found = gameRepository.findByTeamId(9999L);
        assertThat(found).isEmpty();
    }

    @Test
    void findByLeagueIdAndSeasonYear_whenNoMatch_shouldReturnEmptyList() {
        Game game = TestDataFactory.createGame();
        gameRepository.save(game);

        List<Game> found = gameRepository.findByLeagueIdAndSeasonYear(game.getLeagueId() + 1, game.getSeasonYear());
        assertThat(found).isEmpty();
    }

    @Test
    void findByLeagueIdAndSeasonYear_shouldReturnAllGamesForLeagueAndSeason() {
        Game g1 = TestDataFactory.createGame();
        Game g2 = TestDataFactory.createGame()
                .toBuilder()
                .date(g1.getDate().plusDays(1))
                .build();
        gameRepository.saveAll(List.of(g1, g2));

        List<Game> found = gameRepository.findByLeagueIdAndSeasonYear(g1.getLeagueId(), g1.getSeasonYear());
        assertThat(found).containsExactlyInAnyOrder(g1, g2);
    }

    @Test
    void findUpcomingByLeagueAndSeason_whenAllPast_shouldReturnEmptyList() {
        Game past1 = TestDataFactory.createGame()
                .toBuilder()
                .date(LocalDateTime.now().minusDays(10))
                .build();
        gameRepository.save(past1);

        List<Game> found = gameRepository.findUpcomingByLeagueAndSeason(past1.getLeagueId(), past1.getSeasonYear());
        assertThat(found).isEmpty();
    }

    @Test
    void findUpcomingByLeagueAndSeason_shouldNotReturnGamesFromDifferentSeasonOrLeague() {
        Game future = TestDataFactory.createGame()
                .toBuilder()
                .date(LocalDateTime.now().plusDays(5))
                .leagueId(7L)
                .seasonYear(2025)
                .build();
        Game otherLeague = TestDataFactory.createGame()
                .toBuilder()
                .date(LocalDateTime.now().plusDays(5))
                .leagueId(99L)
                .seasonYear(2025)
                .build();
        Game otherSeason = TestDataFactory.createGame()
                .toBuilder()
                .date(LocalDateTime.now().plusDays(5))
                .leagueId(99L)
                .seasonYear(1999)
                .build();

        gameRepository.saveAll(List.of(future, otherLeague, otherSeason));

        List<Game> found = gameRepository.findUpcomingByLeagueAndSeason(7L, 2025);
        assertThat(found).containsExactly(future);
    }

    @Test
    void findUpcomingByLeagueSeasonAndTeam_whenTeamIsSecond_shouldReturnGame() {
        Game future = TestDataFactory.createGame()
                .toBuilder()
                .firstTeamId(50L)
                .secondTeamId(60L)
                .date(LocalDateTime.now().plusDays(2))
                .build();
        gameRepository.save(future);

        List<Game> foundAsSecond = gameRepository.findUpcomingByLeagueSeasonAndTeam(
                future.getLeagueId(), future.getSeasonYear(), 60L);
        assertThat(foundAsSecond).containsExactly(future);
    }

    @Test
    void findUpcomingByLeagueSeasonAndTeam_whenNoUpcomingGames_shouldReturnEmptyList() {
        Game past = TestDataFactory.createGame()
                .toBuilder()
                .date(LocalDateTime.now().minusDays(1))
                .build();
        gameRepository.save(past);

        List<Game> found = gameRepository.findUpcomingByLeagueSeasonAndTeam(
                past.getLeagueId(), past.getSeasonYear(), past.getFirstTeamId());
        assertThat(found).isEmpty();
    }

    @Test
    void findUpcomingByLeagueSeasonAndTeam_withMultipleGames_shouldReturnAllMatching() {
        Game f1 = TestDataFactory.createGame()
                .toBuilder()
                .date(LocalDateTime.now().plusDays(1))
                .build();
        Game f2 = TestDataFactory.createGame()
                .toBuilder()
                .date(LocalDateTime.now().plusDays(3))
                .build();
        Game otherTeam = TestDataFactory.createGame()
                .toBuilder()
                .date(LocalDateTime.now().plusDays(3))
                .firstTeamId(999L).secondTeamId(888L).build();

        gameRepository.saveAll(List.of(f1, f2, otherTeam));

        List<Game> found = gameRepository.findUpcomingByLeagueSeasonAndTeam(
                f1.getLeagueId(), f1.getSeasonYear(), f1.getFirstTeamId());
        assertThat(found).containsExactlyInAnyOrder(f1, f2);
    }
}