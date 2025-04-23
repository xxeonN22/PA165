package cz.fi.muni.pa165.player.repository;

import cz.fi.muni.pa165.player.data.Player;
import cz.fi.muni.pa165.player.data.repository.PlayerRepository;
import cz.fi.muni.pa165.player.util.TestDataFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
class PlayerRepositoryTest {

    @Autowired
    private PlayerRepository playerRepository;

    private final Long nonExistentId = 123L;
    private final Long budgetId = TestDataFactory.DEFAULT_BUDGET_ID;
    private Player player;

    @BeforeEach
    void setUp() {
        this.player = TestDataFactory.createPlayerEntity();
    }

    @Test
    void save_newPlayer_playerIsStored() {
        Player saved = playerRepository.save(player);

        Optional<Player> retrieved = playerRepository.findById(saved.getId());

        assertThat(retrieved).isPresent();
        assertThat(retrieved.get()).isEqualTo(saved);
    }

    @Test
    void findAll_playersExist_returnsAllPlayers() {
        Player playerOne = TestDataFactory.createPlayerEntity();
        Player playerTwo = TestDataFactory.createPlayerEntity();

        playerRepository.saveAll(List.of(playerOne, playerTwo));

        List<Player> players = playerRepository.findAll();

        assertThat(players).hasSize(2);
        assertThat(players).containsExactlyInAnyOrder(playerOne, playerTwo);
    }

    @Test
    void findById_existingPlayer_returnsPlayer() {
        playerRepository.save(player);

        Optional<Player> found = playerRepository.findById(player.getId());

        assertThat(found).isPresent();
        assertThat(found.get()).isEqualTo(player);
    }

    @Test
    void findById_nonExistingPlayer_returnsEmpty() {
        Optional<Player> result = playerRepository.findById(nonExistentId);
        assertThat(result).isEmpty();
    }

    @Test
    void delete_existingPlayer_playerIsRemoved() {
        playerRepository.save(player);
        playerRepository.deleteById(player.getId());

        assertThat(playerRepository.findById(player.getId())).isEmpty();
    }

    @Test
    void existsById_existingPlayer_returnsTrue() {
        playerRepository.save(player);

        assertThat(playerRepository.existsById(player.getId())).isTrue();
    }

    @Test
    void existsById_nonExistingPlayer_returnsFalse() {
        assertThat(playerRepository.existsById(nonExistentId)).isFalse();
    }
}