package cz.fi.muni.pa165.player.util;

import cz.fi.muni.pa165.data.enums.PlayerPosition;
import cz.fi.muni.pa165.player.data.repository.PlayerRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
@Profile("dev")
@RequiredArgsConstructor
@Slf4j
public class DatabaseSeeder implements ApplicationRunner {

    private final PlayerRepository playerRepository;

    @Value("${app.db.seed:false}")
    private boolean seedEnabled;

    @Value("${app.db.clear:false}")
    private boolean shouldClear;

    @Override
    public void run(ApplicationArguments args) {
        if (shouldClear) {
            log.warn("[DatabaseSeeder] Clearing players table as requested...");
            playerRepository.deleteAll();
        }

        if (!seedEnabled) return;

        if (playerRepository.count() > 0) {
            log.info("[DatabaseSeeder] Players already exist, skipping seed.");
            return;
        }

        log.info("[DatabaseSeeder] Seeding players...");

        playerRepository.save(PlayerDataFactory.createPlayer("Postava", "Michal", 1L, PlayerPosition.GOALKEEPER, 84, BigDecimal.valueOf(1_300_000)));
        playerRepository.save(PlayerDataFactory.createPlayer("Marek", "Ďaloga", 1L, PlayerPosition.DEFENDER, 80, BigDecimal.valueOf(1_200_000)));
        playerRepository.save(PlayerDataFactory.createPlayer("Jakub", "Flek", 1L, PlayerPosition.FORWARD, 88, BigDecimal.valueOf(1_500_000)));

        playerRepository.save(PlayerDataFactory.createPlayer("Ondřej", "Kacetl", 2L, PlayerPosition.GOALKEEPER, 83, BigDecimal.valueOf(1_300_000)));
        playerRepository.save(PlayerDataFactory.createPlayer("Patrik", "Koch", 2L, PlayerPosition.DEFENDER, 81, BigDecimal.valueOf(1_200_000)));
        playerRepository.save(PlayerDataFactory.createPlayer("Marko", "Daňo", 2L, PlayerPosition.FORWARD, 90, BigDecimal.valueOf(1_500_000)));

        playerRepository.save(PlayerDataFactory.createPlayer("Jaroslav", "Janus", 3L, PlayerPosition.GOALKEEPER, 84, BigDecimal.valueOf(1_300_000)));
        playerRepository.save(PlayerDataFactory.createPlayer("Mislav", "Rosandič", 3L, PlayerPosition.DEFENDER, 79, BigDecimal.valueOf(1_200_000)));
        playerRepository.save(PlayerDataFactory.createPlayer("Michal", "Chovan", 3L, PlayerPosition.FORWARD, 87, BigDecimal.valueOf(1_500_000)));

        playerRepository.save(PlayerDataFactory.createPlayer("Henri", "Kiviaho", 4L, PlayerPosition.GOALKEEPER, 85, BigDecimal.valueOf(1_300_000)));
        playerRepository.save(PlayerDataFactory.createPlayer("Patrik", "Bačík", 4L, PlayerPosition.DEFENDER, 80, BigDecimal.valueOf(1_200_000)));
        playerRepository.save(PlayerDataFactory.createPlayer("Samuel", "Takáč", 4L, PlayerPosition.FORWARD, 89, BigDecimal.valueOf(1_500_000)));

        log.info("[DatabaseSeeder]: Players seeded successfully.");
    }
}