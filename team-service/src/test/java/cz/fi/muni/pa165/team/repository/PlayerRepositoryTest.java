package cz.fi.muni.pa165.team.repository;

import cz.fi.muni.pa165.team.data.model.Player;
import cz.fi.muni.pa165.team.data.repository.PlayerRepository;
import cz.fi.muni.pa165.team.util.TestDataFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class PlayerRepositoryTest {

    private final UUID playerId = TestDataFactory.PLAYER_ID;
    private final UUID teamId = TestDataFactory.TEAM_ID_1;
    private PlayerRepository repository;

    @BeforeEach
    void setUp() {
        repository = new PlayerRepository();

        Player player = TestDataFactory.createPlayerEntity();
        player.setTeam(TestDataFactory.createTeamEntityOne());

        repository.save(player);
    }

    @Test
    void findById_existingPlayer_returnsPlayer() {
        Optional<Player> found = repository.findById(playerId);

        assertThat(found).isPresent();
        assertThat(found.get().getLastName()).isEqualTo("Satan");
    }

    @Test
    void findById_notExisting_returnsEmpty() {
        Optional<Player> found = repository.findById(UUID.randomUUID());

        assertThat(found).isEmpty();
    }

    @Test
    void findAll_returnsListWithOnePlayer() {
        List<Player> all = repository.findAll();

        assertThat(all).hasSize(1);
    }

    @Test
    void save_newPlayer_canBeRetrieved() {
        UUID newId = UUID.randomUUID();
        Player newPlayer = TestDataFactory.createPlayerEntity();
        newPlayer.setId(newId);
        newPlayer.setLastName("NewGuy");

        repository.save(newPlayer);

        Optional<Player> found = repository.findById(newId);

        assertThat(found).isPresent();
        assertThat(found.get().getLastName()).isEqualTo("NewGuy");
    }

    @Test
    void delete_existingPlayer_removedSuccessfully() {
        repository.delete(playerId);

        Optional<Player> found = repository.findById(playerId);
        assertThat(found).isEmpty();
    }

    @Test
    void findByTeamId_existingTeam_returnsPlayerList() {
        List<Player> found = repository.findByTeamId(teamId);

        assertThat(found).hasSize(1);
        assertThat(found.get(0).getId()).isEqualTo(playerId);
    }

    @Test
    void findByTeamId_teamWithNoPlayers_returnsEmptyList() {
        List<Player> found = repository.findByTeamId(TestDataFactory.TEAM_ID_2);

        assertThat(found).isEmpty();
    }

    @Test
    void findByTeamId_nullTeam_isIgnored() {
        Player player = TestDataFactory.createPlayerEntity();
        player.setId(UUID.randomUUID());
        player.setTeam(null);

        repository.save(player);

        List<Player> found = repository.findByTeamId(teamId);

        assertThat(found).hasSize(1);
    }

    @Test
    void existsById_existingPlayer_returnsTrue() {
        boolean exists = repository.existsById(playerId);

        assertThat(exists).isTrue();
    }

    @Test
    void existsById_notExistingPlayer_returnsFalse() {
        boolean exists = repository.existsById(UUID.randomUUID());

        assertThat(exists).isFalse();
    }
}