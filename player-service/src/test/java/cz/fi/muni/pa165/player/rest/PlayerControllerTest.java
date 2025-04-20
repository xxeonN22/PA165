package cz.fi.muni.pa165.player.rest;

import cz.fi.muni.pa165.api.commonDto.ApiResponseDto;
import cz.fi.muni.pa165.api.playerService.PlayerResponseDto;
import cz.fi.muni.pa165.api.teamService.PlayerShortDto;
import cz.fi.muni.pa165.exceptions.ResourceNotFoundException;
import cz.fi.muni.pa165.api.playerService.UpsertPlayerRequestDto;
import cz.fi.muni.pa165.player.facade.PlayerFacade;
import cz.fi.muni.pa165.player.util.TestDataFactory;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.ResponseEntity;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.AssertionsForClassTypes.assertThatThrownBy;
import static org.springframework.http.HttpStatus.*;

@ExtendWith(MockitoExtension.class)
class PlayerControllerTest {

    @Mock
    private PlayerFacade playerFacade;

    @InjectMocks
    private PlayerController playerController;

    private final Long playerId = TestDataFactory.DEFAULT_PLAYER_ID;

    @Test
    void create_validRequest_returnsCreatedPlayer() {
        UpsertPlayerRequestDto request = TestDataFactory.createPlayerRequestDto();
        PlayerShortDto createdPlayer = TestDataFactory.createDefaultPlayerShortDto();

        Mockito.when(playerFacade.create(request)).thenReturn(createdPlayer);

        ResponseEntity<ApiResponseDto<PlayerShortDto>> response = playerController.create(request);

        assertThat(response.getStatusCode()).isEqualTo(CREATED);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getData()).isEqualTo(createdPlayer);

        Mockito.verify(playerFacade).create(request);
    }

    @Test
    void update_validRequest_returnsUpdatedPlayer() {
        UpsertPlayerRequestDto request = TestDataFactory.createPlayerRequestDto();
        PlayerResponseDto updatedPlayer = TestDataFactory.createPlayerResponseDto();

        Mockito.when(playerFacade.update(playerId, request)).thenReturn(updatedPlayer);

        ResponseEntity<ApiResponseDto<PlayerResponseDto>> response = playerController.update(playerId, request);

        assertThat(response.getStatusCode()).isEqualTo(OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getData()).isEqualTo(updatedPlayer);

        Mockito.verify(playerFacade).update(playerId, request);
    }

    @Test
    void delete_existingPlayer_returnsNoContent() {
        Mockito.doNothing().when(playerFacade).delete(playerId);

        ResponseEntity<Void> response = playerController.delete(playerId);

        assertThat(response.getStatusCode()).isEqualTo(NO_CONTENT);

        Mockito.verify(playerFacade).delete(playerId);
    }

    @Test
    void getById_existingPlayer_returnsPlayer() {
        PlayerResponseDto player = TestDataFactory.createPlayerResponseDto();

        Mockito.when(playerFacade.findById(playerId)).thenReturn(player);

        ResponseEntity<ApiResponseDto<PlayerResponseDto>> response = playerController.getById(playerId);

        assertThat(response.getStatusCode()).isEqualTo(OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getData()).isEqualTo(player);

        Mockito.verify(playerFacade).findById(playerId);
    }

    @Test
    void getAll_returnsListOfPlayers() {
        List<PlayerResponseDto> players = List.of(TestDataFactory.createPlayerResponseDto());

        Mockito.when(playerFacade.findAll()).thenReturn(players);

        ResponseEntity<ApiResponseDto<List<PlayerResponseDto>>> response = playerController.getAll();

        assertThat(response.getStatusCode()).isEqualTo(OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getData()).isEqualTo(players);

        Mockito.verify(playerFacade).findAll();
    }

    @Test
    void getByTeam_returnsPlayersByTeam() {
        List<PlayerResponseDto> players = List.of(TestDataFactory.createPlayerResponseDto());

        Long teamId = TestDataFactory.DEFAULT_TEAM_ID;
        Mockito.when(playerFacade.findByTeamId(teamId)).thenReturn(players);

        ResponseEntity<ApiResponseDto<List<PlayerResponseDto>>> response = playerController.getByTeam(teamId);

        assertThat(response.getStatusCode()).isEqualTo(OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getData()).isEqualTo(players);

        Mockito.verify(playerFacade).findByTeamId(teamId);
    }

    @Test
    void getFreeAgents_returnsFreeAgents() {
        List<PlayerResponseDto> players = List.of(TestDataFactory.createPlayerResponseDto());

        Mockito.when(playerFacade.findFreeAgents()).thenReturn(players);

        ResponseEntity<ApiResponseDto<List<PlayerResponseDto>>> response = playerController.getFreeAgents();

        assertThat(response.getStatusCode()).isEqualTo(OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getData()).isEqualTo(players);

        Mockito.verify(playerFacade).findFreeAgents();
    }

    @Test
    void getById_nonExistingPlayer_throwsResourceNotFoundException() {
        Mockito.when(playerFacade.findById(playerId)).thenThrow(new ResourceNotFoundException("Player not found"));

        assertThatThrownBy(() -> playerController.getById(playerId))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Player not found");

        Mockito.verify(playerFacade).findById(playerId);
    }

    @Test
    void update_nonExistingPlayer_throwsResourceNotFoundException() {
        UpsertPlayerRequestDto request = TestDataFactory.createPlayerRequestDto();

        Mockito.when(playerFacade.update(playerId, request)).thenThrow(new ResourceNotFoundException("Player not found"));

        assertThatThrownBy(() -> playerController.update(playerId, request))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Player not found");

        Mockito.verify(playerFacade).update(playerId, request);
    }

    @Test
    void delete_nonExistingPlayer_throwsResourceNotFoundException() {
        Mockito.doThrow(new ResourceNotFoundException("Player not found")).when(playerFacade).delete(playerId);

        assertThatThrownBy(() -> playerController.delete(playerId))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Player not found");

        Mockito.verify(playerFacade).delete(playerId);
    }
}