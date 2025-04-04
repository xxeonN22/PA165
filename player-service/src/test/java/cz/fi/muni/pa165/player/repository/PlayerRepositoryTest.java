package cz.fi.muni.pa165.player.repository;

import cz.fi.muni.pa165.data.model.Player;
import cz.fi.muni.pa165.player.data.repository.PlayerRepository;
import cz.fi.muni.pa165.player.util.TestDataFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class PlayerRepositoryTest {

    private PlayerRepository playerRepository;

    @BeforeEach
    void setUp() {
        playerRepository = new PlayerRepository();
    }

    @Test
    void save_newPlayer_playerIsStored() {
        Player player = TestDataFactory.createPlayerEntity();
        playerRepository.save(player);

        Optional<Player> retrieved = playerRepository.findById(player.getId());

        assertThat(retrieved).isPresent();
        assertThat(retrieved.get()).isEqualTo(player);
    }

    @Test
    void findAll_playersExist_returnsAllPlayers() {
        Player player1 = TestDataFactory.createPlayerEntity();
        Player player2 = TestDataFactory.createPlayerEntity().toBuilder()
                .id(UUID.randomUUID())
                .firstName("Leon")
                .lastName("Draisaitl")
                .build();

        playerRepository.save(player1);
        playerRepository.save(player2);

        List<Player> players = playerRepository.findAll();

        assertThat(players).hasSize(2);
        assertThat(players).containsExactlyInAnyOrder(player1, player2);
    }

    @Test
    void findById_existingPlayer_returnsPlayer() {
        Player player = TestDataFactory.createPlayerEntity();
        playerRepository.save(player);

        Optional<Player> found = playerRepository.findById(player.getId());

        assertThat(found).isPresent();
        assertThat(found.get()).isEqualTo(player);
    }

    @Test
    void findById_nonExistingPlayer_returnsEmpty() {
        Optional<Player> result = playerRepository.findById(UUID.randomUUID());

        assertThat(result).isEmpty();
    }

    @Test
    void delete_existingPlayer_playerIsRemoved() {
        Player player = TestDataFactory.createPlayerEntity();
        playerRepository.save(player);

        playerRepository.delete(player.getId());

        Optional<Player> found = playerRepository.findById(player.getId());
        assertThat(found).isEmpty();
    }

    @Test
    void existsById_existingPlayer_returnsTrue() {
        Player player = TestDataFactory.createPlayerEntity();
        playerRepository.save(player);

        boolean exists = playerRepository.existsById(player.getId());

        assertThat(exists).isTrue();
    }

    @Test
    void existsById_nonExistingPlayer_returnsFalse() {
        boolean exists = playerRepository.existsById(UUID.randomUUID());

        assertThat(exists).isFalse();
    }

    @Test
    void findByTeamId_teamHasPlayers_returnsPlayerList() {
        Player player = TestDataFactory.createPlayerEntity();
        playerRepository.save(player);

        List<Player> players = playerRepository.findByTeamId(player.getTeam().getId());

        assertThat(players).hasSize(1);
        assertThat(players.get(0)).isEqualTo(player);
    }

    @Test
    void findByTeamId_teamHasNoPlayers_returnsEmptyList() {
        List<Player> players = playerRepository.findByTeamId(UUID.randomUUID());

        assertThat(players).isEmpty();
    }
}