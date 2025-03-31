package cz.fi.muni.pa165.player.config;

import cz.fi.muni.pa165.data.enums.PlayerPosition;
import cz.fi.muni.pa165.player.data.model.Player;
import cz.fi.muni.pa165.player.data.model.Team;
import cz.fi.muni.pa165.player.data.repository.PlayerRepository;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Random;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class InsertInitialDataService {

    private final PlayerRepository playerRepository;
    private final Random random = new Random();

    @PostConstruct
    public void insertInitialPlayers() {
        for (int i = 1; i <= 10; i++) {
            Player player = new Player();
            player.setId(UUID.randomUUID());
            player.setFirstName("Player" + i);
            player.setLastName("Lastname" + i);
            player.setMarketValue(100_000f + random.nextFloat(200_000f));
            player.setPosition(randomPlayerPosition());
            player.setStrength(50 + random.nextInt(50));

            if (i % 2 == 0) {
                Team team = new Team();
                team.setId(UUID.randomUUID());
                team.setName("Team " + i);
                player.setTeam(team);
            }

            playerRepository.save(player);
        }
    }

    private PlayerPosition randomPlayerPosition() {
        PlayerPosition[] values = PlayerPosition.values();
        return values[random.nextInt(values.length)];
    }
}