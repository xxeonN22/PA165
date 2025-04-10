package cz.fi.muni.pa165.player.facade;

import cz.fi.muni.pa165.api.playerService.PlayerResponseDto;
import cz.fi.muni.pa165.data.enums.PlayerPosition;
import cz.fi.muni.pa165.data.model.Player;
import cz.fi.muni.pa165.player.api.dto.UpsertPlayerRequestDto;
import cz.fi.muni.pa165.player.mappers.PlayerMapper;
import cz.fi.muni.pa165.player.service.PlayerService;
import cz.fi.muni.pa165.player.util.TestDataFactory;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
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

    @Test
    void create_validRequest_returnsResponse() {
        UpsertPlayerRequestDto requestDto = TestDataFactory.createPlayerRequestDto();
        Player playerEntity = TestDataFactory.createPlayerEntity();
        Player createdPlayer = TestDataFactory.createPlayerEntityWithId(100L);
        PlayerResponseDto responseDto = TestDataFactory.createPlayerResponseDto();

        when(playerMapper.toModel(requestDto)).thenReturn(playerEntity);
        when(playerService.create(playerEntity)).thenReturn(createdPlayer);
        when(playerMapper.toDto(createdPlayer)).thenReturn(responseDto);

        PlayerResponseDto result = playerFacade.create(requestDto);

        assertThat(result).isEqualTo(responseDto);
        verify(playerService).create(playerEntity);
    }

    @Test
    void update_validRequest_returnsUpdatedResponse() {
        Long playerId = 100L;
        UpsertPlayerRequestDto requestDto = TestDataFactory.createPlayerRequestDto();
        Player playerEntity = TestDataFactory.createPlayerEntityWithId(playerId);
        PlayerResponseDto responseDto = TestDataFactory.createPlayerResponseDto();

        when(playerMapper.toModel(requestDto)).thenReturn(playerEntity);
        when(playerService.update(playerId, playerEntity)).thenReturn(playerEntity);
        when(playerMapper.toDto(playerEntity)).thenReturn(responseDto);

        PlayerResponseDto result = playerFacade.update(playerId, requestDto);

        assertThat(result).isEqualTo(responseDto);
    }

    @Test
    void findById_existingPlayer_returnsResponseDto() {
        Long id = TestDataFactory.DEFAULT_PLAYER_ID;
        Player player = TestDataFactory.createPlayerEntity();
        PlayerResponseDto dto = TestDataFactory.createPlayerResponseDto();

        when(playerService.findById(id)).thenReturn(player);
        when(playerMapper.toDto(player)).thenReturn(dto);

        PlayerResponseDto result = playerFacade.findById(id);

        assertThat(result).isEqualTo(dto);
    }

    @Test
    void findAll_returnsMappedList() {
        Player p1 = TestDataFactory.createPlayerEntityWithId(1L);
        Player p2 = TestDataFactory.createPlayerEntityWithId(100L);

        PlayerResponseDto dto1 = TestDataFactory.createPlayerResponseDtoWith(1L, "Connor", "McDavid");
        PlayerResponseDto dto2 = TestDataFactory.createPlayerResponseDtoWith(100L, "Leon", "Draisaitl");

        when(playerService.findAll()).thenReturn(List.of(p1, p2));

        when(playerMapper.toDto(argThat(p -> p != null && p.getId().equals(1L)))).thenReturn(dto1);
        when(playerMapper.toDto(argThat(p -> p != null && p.getId().equals(100L)))).thenReturn(dto2);

        List<PlayerResponseDto> result = playerFacade.findAll();

        assertThat(result).containsExactlyInAnyOrder(dto1, dto2);
    }

    @Test
    void delete_existingPlayer_deletesSuccessfully() {
        Long id = TestDataFactory.DEFAULT_PLAYER_ID;

        playerFacade.delete(id);

        verify(playerService).delete(id);
    }

    @Test
    void findByTeamId_existingTeam_returnsPlayers() {
        Long teamId = TestDataFactory.DEFAULT_TEAM_ID;
        Player p1 = TestDataFactory.createPlayerEntity();
        PlayerResponseDto dto = TestDataFactory.createPlayerResponseDto();

        when(playerService.findByTeamId(teamId)).thenReturn(List.of(p1));
        when(playerMapper.toDto(p1)).thenReturn(dto);

        List<PlayerResponseDto> result = playerFacade.findByTeamId(teamId);

        assertThat(result).containsExactly(dto);
    }

    @Test
    void findFreeAgents_returnsUnassignedPlayers() {
        Player p = TestDataFactory.createPlayerEntity().toBuilder().team(null).build();
        PlayerResponseDto dto = TestDataFactory.createPlayerResponseDto();
        dto.setTeam(null);

        when(playerService.findFreeAgents()).thenReturn(List.of(p));
        when(playerMapper.toDto(p)).thenReturn(dto);

        List<PlayerResponseDto> result = playerFacade.findFreeAgents();

        assertThat(result).containsExactly(dto);
    }
}