package cz.fi.muni.pa165.player.service;

import cz.fi.muni.pa165.player.data.Player;
import cz.fi.muni.pa165.exceptions.ResourceNotFoundException;
import cz.fi.muni.pa165.player.data.repository.PlayerRepository;
import cz.fi.muni.pa165.player.util.TestDataFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;


@ExtendWith(MockitoExtension.class)
class PlayerServiceTest {

    @Mock
    private PlayerRepository playerRepository;

    @Mock
    private TeamServiceClient teamService;

    @InjectMocks
    private PlayerServiceImpl playerService;

    private Player player;
    private final Long playerId = TestDataFactory.DEFAULT_PLAYER_ID;
    private final Long nonExistentId = 100L;

    @BeforeEach
    void setUp() {
        this.player = TestDataFactory.createPlayerEntity();
    }

    @Test
    void create_validPlayer_returnsSavedPlayer() {
        Player savedPlayer = TestDataFactory.createPlayerEntityWithId(playerId);
        when(playerRepository.save(player)).thenReturn(savedPlayer);

        Player created = playerService.create(player);

        assertThat(created.getId()).isEqualTo(playerId);
        assertThat(created).isEqualTo(savedPlayer);
        verify(playerRepository).save(player);
    }

    @Test
    void update_existingPlayer_updatesSuccessfully() {
        player.setId(playerId);
        player.setFirstName("Samuel");

        when(playerRepository.findById(playerId)).thenReturn(Optional.of(player));

        Player result = playerService.update(playerId, player);

        verify(playerRepository).save(player);
        assertThat(result.getId()).isEqualTo(playerId);
        assertThat(result.getFirstName()).isEqualTo("Samuel");
    }

    @Test
    void update_nonExistingPlayer_throwsResourceNotFoundException() {
        when(playerRepository.findById(nonExistentId)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> playerService.update(nonExistentId, player));
    }

    @Test
    void findById_existingPlayer_returnsPlayer() {
        when(playerRepository.findById(player.getId())).thenReturn(Optional.of(player));

        Player result = playerService.findById(player.getId());

        assertThat(result).isEqualTo(player);
    }

    @Test
    void findById_nonExistingPlayer_throwsResourceNotFoundException() {
        when(playerRepository.findById(nonExistentId)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> playerService.findById(nonExistentId));
    }

    @Test
    void findAll_playersExist_returnsList() {
        Player playerOne = player;
        Player playerTwo = player;

        when(playerRepository.findAll()).thenReturn(List.of(playerOne, playerTwo));

        List<Player> result = playerService.findAll();

        assertThat(result).containsExactlyInAnyOrder(playerOne, playerTwo);
    }

    @Test
    void delete_existingPlayer_deletesSuccessfully() {
        Player player = TestDataFactory.createPlayerEntity();
        player.setId(playerId);

        when(playerRepository.findById(playerId)).thenReturn(Optional.of(player));
        playerService.delete(playerId);

        verify(playerRepository).deleteById(playerId);
    }

    @Test
    void delete_nonExistingPlayer_throwsResourceNotFoundException() {
        when(playerRepository.findById(nonExistentId)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> playerService.delete(nonExistentId));
    }

    @Test
    void findByTeamId_teamHasPlayers_returnsPlayers() {
        Long teamId = TestDataFactory.DEFAULT_TEAM_ID;
        when(playerRepository.findByTeamId(teamId)).thenReturn(List.of(player));

        List<Player> result = playerService.findByTeamId(teamId);

        assertThat(result).containsExactly(player);
    }

    @Test
    void findFreeAgents_playersWithoutTeam_returnsList() {
        Player freeAgent = TestDataFactory.createPlayerEntity().toBuilder().teamId(null).build();
        freeAgent.setId(playerId);

        when(playerRepository.findByTeamIdIsNull()).thenReturn(List.of(freeAgent));

        List<Player> result = playerService.findFreeAgents();

        assertThat(result).containsExactly(freeAgent);
    }
}