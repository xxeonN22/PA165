package cz.fi.muni.pa165.player.service;

import cz.fi.muni.pa165.data.model.Player;
import cz.fi.muni.pa165.exceptions.ResourceNotFoundException;
import cz.fi.muni.pa165.player.data.repository.PlayerRepository;
import cz.fi.muni.pa165.player.util.TestDataFactory;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;


@ExtendWith(MockitoExtension.class)
class PlayerServiceTest {

    @Mock
    private PlayerRepository playerRepository;

    @InjectMocks
    private PlayerServiceImpl playerService;

    @Test
    void create_validPlayer_returnsSavedPlayer() {
        Player player = TestDataFactory.createPlayerEntity();
        player.setId(null);

        ArgumentCaptor<Player> captor = ArgumentCaptor.forClass(Player.class);

        Player created = playerService.create(player);

        verify(playerRepository).save(captor.capture());
        assertThat(captor.getValue().getId()).isNotNull();
        assertThat(created).isEqualTo(captor.getValue());
    }

    @Test
    void update_existingPlayer_updatesSuccessfully() {
        UUID id = TestDataFactory.DEFAULT_PLAYER_ID;
        Player updatedPlayer = TestDataFactory.createPlayerEntity();
        updatedPlayer.setFirstName("Leon");

        when(playerRepository.existsById(id)).thenReturn(true);

        Player result = playerService.update(id, updatedPlayer);

        verify(playerRepository).save(updatedPlayer);
        assertThat(result.getId()).isEqualTo(id);
        assertThat(result.getFirstName()).isEqualTo("Leon");
    }

    @Test
    void update_nonExistingPlayer_throwsResourceNotFoundException() {
        UUID id = UUID.randomUUID();
        Player updatedPlayer = TestDataFactory.createPlayerEntity();

        when(playerRepository.existsById(id)).thenReturn(false);

        assertThrows(ResourceNotFoundException.class, () -> playerService.update(id, updatedPlayer));
    }

    @Test
    void findById_existingPlayer_returnsPlayer() {
        Player player = TestDataFactory.createPlayerEntity();
        when(playerRepository.findById(player.getId())).thenReturn(Optional.of(player));

        Player result = playerService.findById(player.getId());

        assertThat(result).isEqualTo(player);
    }

    @Test
    void findById_nonExistingPlayer_throwsResourceNotFoundException() {
        UUID id = UUID.randomUUID();
        when(playerRepository.findById(id)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> playerService.findById(id));
    }

    @Test
    void findAll_playersExist_returnsList() {
        Player player1 = TestDataFactory.createPlayerEntity();
        Player player2 = TestDataFactory.createPlayerEntityWithId(UUID.randomUUID());

        when(playerRepository.findAll()).thenReturn(List.of(player1, player2));

        List<Player> result = playerService.findAll();

        assertThat(result).containsExactlyInAnyOrder(player1, player2);
    }

    @Test
    void delete_existingPlayer_deletesSuccessfully() {
        UUID id = TestDataFactory.DEFAULT_PLAYER_ID;
        when(playerRepository.existsById(id)).thenReturn(true);

        playerService.delete(id);

        verify(playerRepository).delete(id);
    }

    @Test
    void delete_nonExistingPlayer_throwsResourceNotFoundException() {
        UUID id = UUID.randomUUID();
        when(playerRepository.existsById(id)).thenReturn(false);

        assertThrows(ResourceNotFoundException.class, () -> playerService.delete(id));
    }

    @Test
    void findByTeamId_teamHasPlayers_returnsPlayers() {
        UUID teamId = TestDataFactory.DEFAULT_TEAM_ID;
        Player player = TestDataFactory.createPlayerEntity();

        when(playerRepository.findByTeamId(teamId)).thenReturn(List.of(player));

        List<Player> result = playerService.findByTeamId(teamId);

        assertThat(result).containsExactly(player);
    }

    @Test
    void findFreeAgents_playersWithoutTeam_returnsList() {
        Player freeAgent = TestDataFactory.createPlayerEntity().toBuilder().team(null).build();
        Player assigned = TestDataFactory.createPlayerEntity();

        when(playerRepository.findAll()).thenReturn(List.of(freeAgent, assigned));

        List<Player> result = playerService.findFreeAgents();

        assertThat(result).containsExactly(freeAgent);
    }
}