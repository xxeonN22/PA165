package cz.fi.muni.pa165.game.util;

import cz.fi.muni.pa165.game.data.model.Game;
import cz.fi.muni.pa165.game.data.repository.GameRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

@Component
@Profile("dev")
@RequiredArgsConstructor
@Slf4j
public class DatabaseSeeder implements ApplicationRunner {

    private final GameRepository gameRepository;

    @Value("${app.db.seed:false}")
    private boolean seedEnabled;

    @Value("${app.db.clear:false}")
    private boolean shouldClear;

    @Override
    public void run(ApplicationArguments args) {
        if (shouldClear) {
            log.warn("[DatabaseSeeder] Clearing games table as requested...");
            gameRepository.deleteAll();
        }

        if (!seedEnabled) return;

        if (gameRepository.count() > 0) {
            log.info("[DatabaseSeeder] Games already exist, skipping seed.");
            return;
        }

        log.info("[DatabaseSeeder] Seeding games...");

        List<Game> games = List.of(
                GameDataFactory.createGame(1L, 2025, 1L, 2L, LocalDateTime.now().minusDays(10),
                        GameDataFactory.createResult(3, 2)),
                GameDataFactory.createGame(1L, 2025, 2L, 1L, LocalDateTime.now().minusDays(5),
                        GameDataFactory.createResult(1, 1)),
                GameDataFactory.createGame(1L, 2025, 1L, 2L, LocalDateTime.now().minusDays(2),
                        GameDataFactory.createResult(0, 2)),

                GameDataFactory.createGame(2L, 2025, 3L, 4L, LocalDateTime.now().minusDays(9),
                        GameDataFactory.createResult(1, 4)),
                GameDataFactory.createGame(2L, 2025, 4L, 3L, LocalDateTime.now().minusDays(6),
                        GameDataFactory.createResult(2, 2)),
                GameDataFactory.createGame(2L, 2025, 3L, 4L, LocalDateTime.now().minusDays(1),
                        GameDataFactory.createResult(3, 3))
        );

        gameRepository.saveAll(games);

        log.info("[DatabaseSeeder] Seeding complete.");
    }
}