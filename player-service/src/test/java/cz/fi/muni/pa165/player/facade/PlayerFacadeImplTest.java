package cz.fi.muni.pa165.player.facade;

import cz.fi.muni.pa165.api.playerService.PlayerResponseDto;
import cz.fi.muni.pa165.api.teamService.PlayerShortDto;
import cz.fi.muni.pa165.player.data.Player;
import cz.fi.muni.pa165.api.playerService.UpsertPlayerRequestDto;
import cz.fi.muni.pa165.player.mappers.PlayerMapper;
import cz.fi.muni.pa165.player.service.PlayerService;
import cz.fi.muni.pa165.player.util.TestDataFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PlayerFacadeImplTest {

    @Mock
    private PlayerService playerService;

    @Mock
    private PlayerMapper playerMapper;

    @InjectMocks
    private PlayerFacadeImpl playerFacade;

    private Player player;
    private final Long playerId = TestDataFactory.DEFAULT_PLAYER_ID;

    @BeforeEach
    void setUp() {
        this.player = TestDataFactory.createPlayerEntity();
    }

    @Test
    void create_validRequest_returnsShortDto() {
        UpsertPlayerRequestDto requestDto = TestDataFactory.createPlayerRequestDto();
        Player createdPlayer = TestDataFactory.createPlayerEntityWithId(playerId);

        PlayerShortDto shortDto = TestDataFactory.createPlayerShortDto(playerId, "Connor", "McDavid");

        when(playerMapper.toModel(requestDto)).thenReturn(player);
        when(playerService.create(player)).thenReturn(createdPlayer);
        when(playerMapper.toShortDto(createdPlayer)).thenReturn(shortDto);

        PlayerShortDto result = playerFacade.create(requestDto);

        assertThat(result).isEqualTo(shortDto);
        verify(playerService).create(player);
    }

    @Test
    void update_validRequest_returnsUpdatedResponse() {
        UpsertPlayerRequestDto requestDto = TestDataFactory.createPlayerRequestDto();
        Player player = TestDataFactory.createPlayerEntityWithId(playerId);
        PlayerResponseDto responseDto = TestDataFactory.createPlayerResponseDto();

        when(playerMapper.toModel(requestDto)).thenReturn(player);
        when(playerService.update(playerId, player)).thenReturn(player);
        when(playerMapper.toDto(player)).thenReturn(responseDto);

        PlayerResponseDto result = playerFacade.update(playerId, requestDto);

        assertThat(result).isEqualTo(responseDto);
    }

    @Test
    void findById_existingPlayer_returnsResponseDto() {
        PlayerResponseDto playerResponseDto = TestDataFactory.createPlayerResponseDto();

        when(playerService.findById(playerId)).thenReturn(player);
        when(playerMapper.toDto(player)).thenReturn(playerResponseDto);

        PlayerResponseDto result = playerFacade.findById(playerId);

        assertThat(result).isEqualTo(playerResponseDto);
    }

    @Test
    void findAll_returnsMappedList() {
        Player playerOne = TestDataFactory.createPlayerEntityWithId(1L);
        Player playerTwo = TestDataFactory.createPlayerEntityWithId(100L);

        PlayerResponseDto dto1 = TestDataFactory.createPlayerResponseDtoWith(1L, "Connor", "McDavid");
        PlayerResponseDto dto2 = TestDataFactory.createPlayerResponseDtoWith(100L, "Leon", "Draisaitl");

        when(playerService.findAll()).thenReturn(List.of(playerOne, playerTwo));

        when(playerMapper.toDto(argThat(p -> p != null && p.getId().equals(1L)))).thenReturn(dto1);
        when(playerMapper.toDto(argThat(p -> p != null && p.getId().equals(100L)))).thenReturn(dto2);

        List<PlayerResponseDto> result = playerFacade.findAll();

        assertThat(result).containsExactlyInAnyOrder(dto1, dto2);
    }

    @Test
    void delete_existingPlayer_deletesSuccessfully() {
        playerFacade.delete(playerId);

        verify(playerService).delete(playerId);
    }

    @Test
    void findByTeamId_existingTeam_returnsPlayers() {
        Long teamId = TestDataFactory.DEFAULT_TEAM_ID;
        PlayerResponseDto playerResponseDto = TestDataFactory.createPlayerResponseDto();

        when(playerService.findByTeamId(teamId)).thenReturn(List.of(player));
        when(playerMapper.toDto(player)).thenReturn(playerResponseDto);

        List<PlayerResponseDto> result = playerFacade.findByTeamId(teamId);

        assertThat(result).containsExactly(playerResponseDto);
    }

    @Test
    void findFreeAgents_returnsUnassignedPlayers() {
        Player playerWithoutTeam = TestDataFactory.createPlayerEntity().toBuilder().teamId(null).build();
        PlayerResponseDto playerResponseDto = TestDataFactory.createPlayerResponseDto();

        playerResponseDto.setTeam(null);

        when(playerService.findFreeAgents()).thenReturn(List.of(playerWithoutTeam));
        when(playerMapper.toDto(playerWithoutTeam)).thenReturn(playerResponseDto);

        List<PlayerResponseDto> result = playerFacade.findFreeAgents();

        assertThat(result).containsExactly(playerResponseDto);
    }
}