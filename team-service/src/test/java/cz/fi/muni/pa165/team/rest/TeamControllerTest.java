package cz.fi.muni.pa165.team.rest;

import cz.fi.muni.pa165.api.commonDto.ApiResponseDto;
import cz.fi.muni.pa165.api.teamService.*;
import cz.fi.muni.pa165.exceptions.ResourceNotFoundException;
import cz.fi.muni.pa165.team.api.dto.CreateTeamRequestDto;
import cz.fi.muni.pa165.team.api.dto.TransferPlayerRequestDto;
import cz.fi.muni.pa165.team.api.dto.UpdateTeamRequestDto;
import cz.fi.muni.pa165.team.api.dto.UpsertLeagueRequestDto;
import cz.fi.muni.pa165.team.facade.TeamFacade;
import cz.fi.muni.pa165.team.util.TestDataFactory;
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
class TeamControllerTest {

    @Mock
    private TeamFacade teamFacade;

    @InjectMocks
    private TeamController teamController;

    private final Long teamId = TestDataFactory.DEFAULT_TEAM_ID;
    private final Long playerId = TestDataFactory.DEFAULT_PLAYER_ID;
    private final Long managerId = TestDataFactory.DEFAULT_MANAGER_ID;
    private final Long leagueId = TestDataFactory.DEFAULT_LEAGUE_ID;

    @Test
    void createTeam_validRequest_returnsCreatedTeam() {
        CreateTeamRequestDto request = TestDataFactory.createSimpleCreateTeamRequestDto();
        BaseTeamDto createdTeam = TestDataFactory.createBaseTeamDto();

        Mockito.when(teamFacade.createTeam(request)).thenReturn(createdTeam);

        ResponseEntity<ApiResponseDto<BaseTeamDto>> response = teamController.createTeam(request);

        assertThat(response.getStatusCode()).isEqualTo(CREATED);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getData()).isEqualTo(createdTeam);

        Mockito.verify(teamFacade).createTeam(request);
    }

    @Test
    void updateTeam_validRequest_returnsUpdatedTeam() {
        UpdateTeamRequestDto request = TestDataFactory.createUpdateTeamRequestDto(TestDataFactory.DEFAULT_TEAM_NAME, TestDataFactory.DEFAULT_BUDGET);
        BaseTeamDto updatedTeam = TestDataFactory.createBaseTeamDto();

        Mockito.when(teamFacade.updateTeam(teamId, request)).thenReturn(updatedTeam);

        ResponseEntity<ApiResponseDto<BaseTeamDto>> response = teamController.updateTeam(teamId, request);

        assertThat(response.getStatusCode()).isEqualTo(OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getData()).isEqualTo(updatedTeam);

        Mockito.verify(teamFacade).updateTeam(teamId, request);
    }

    @Test
    void deleteTeam_existingTeam_returnsNoContent() {
        Mockito.doNothing().when(teamFacade).deleteTeam(teamId);

        ResponseEntity<Void> response = teamController.deleteTeam(teamId);

        assertThat(response.getStatusCode()).isEqualTo(NO_CONTENT);

        Mockito.verify(teamFacade).deleteTeam(teamId);
    }

    @Test
    void getTeamById_existingTeam_returnsTeamDetail() {
        TeamDetailResponseDto expected = TestDataFactory.createTeamDetailDto();

        Mockito.when(teamFacade.findById(teamId)).thenReturn(expected);

        ResponseEntity<ApiResponseDto<TeamDetailResponseDto>> response = teamController.getTeamById(teamId);

        assertThat(response.getStatusCode()).isEqualTo(OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getData()).isEqualTo(expected);

        Mockito.verify(teamFacade).findById(teamId);
    }

    @Test
    void getAllTeams_returnsListOfTeams() {
        List<TeamWithLeagueAndManagerDto> teams = List.of(TestDataFactory.createTeamWithLeagueAndManagerDto());

        Mockito.when(teamFacade.findAll()).thenReturn(teams);

        ResponseEntity<ApiResponseDto<List<TeamWithLeagueAndManagerDto>>> response = teamController.getAllTeams();

        assertThat(response.getStatusCode()).isEqualTo(OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getData()).isEqualTo(teams);

        Mockito.verify(teamFacade).findAll();
    }

    @Test
    void getAvailableTeams_returnsAvailableTeams() {
        List<TeamWithLeagueAndManagerDto> teams = List.of(TestDataFactory.createTeamWithLeagueAndManagerDto());

        Mockito.when(teamFacade.findAvailableTeams()).thenReturn(teams);

        ResponseEntity<ApiResponseDto<List<TeamWithLeagueAndManagerDto>>> response = teamController.getAvailableTeams();

        assertThat(response.getStatusCode()).isEqualTo(OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getData()).isEqualTo(teams);

        Mockito.verify(teamFacade).findAvailableTeams();
    }

    @Test
    void getTeamsByLeague_returnsTeamsInLeague() {
        List<TeamWithLeagueAndManagerDto> teams = List.of(TestDataFactory.createTeamWithLeagueAndManagerDto());

        Mockito.when(teamFacade.findByLeagueId(leagueId)).thenReturn(teams);

        ResponseEntity<ApiResponseDto<List<TeamWithLeagueAndManagerDto>>> response = teamController.getTeamsByLeague(leagueId);

        assertThat(response.getStatusCode()).isEqualTo(OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getData()).isEqualTo(teams);

        Mockito.verify(teamFacade).findByLeagueId(leagueId);
    }

    @Test
    void getPlayerIds_returnsListOfPlayerIds() {
        List<Long> playerIds = List.of(1L, 2L, 3L);

        Mockito.when(teamFacade.getPlayerIdsFromTeam(teamId)).thenReturn(playerIds);

        ResponseEntity<ApiResponseDto<List<Long>>> response = teamController.getPlayerIds(teamId);

        assertThat(response.getStatusCode()).isEqualTo(OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getData()).isEqualTo(playerIds);

        Mockito.verify(teamFacade).getPlayerIdsFromTeam(teamId);
    }

    @Test
    void getRosterWithStats_returnsRoster() {
        TeamPlayersStatsResponseDto roster = TestDataFactory.createTeamPlayersStatsResponseDto(teamId);

        Mockito.when(teamFacade.getTeamRosterWithStats(teamId)).thenReturn(roster);

        ResponseEntity<ApiResponseDto<TeamPlayersStatsResponseDto>> response = teamController.getRosterWithStats(teamId);

        assertThat(response.getStatusCode()).isEqualTo(OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getData()).isEqualTo(roster);

        Mockito.verify(teamFacade).getTeamRosterWithStats(teamId);
    }

    @Test
    void assignPlayer_success() {
        Mockito.doNothing().when(teamFacade).assignPlayer(teamId, playerId);

        ResponseEntity<Void> response = teamController.assignPlayer(teamId, playerId);

        assertThat(response.getStatusCode()).isEqualTo(NO_CONTENT);

        Mockito.verify(teamFacade).assignPlayer(teamId, playerId);
    }

    @Test
    void removePlayer_success() {
        Mockito.doNothing().when(teamFacade).removePlayer(teamId, playerId);

        ResponseEntity<Void> response = teamController.removePlayer(teamId, playerId);

        assertThat(response.getStatusCode()).isEqualTo(NO_CONTENT);

        Mockito.verify(teamFacade).removePlayer(teamId, playerId);
    }

    @Test
    void transferPlayer_success() {
        TransferPlayerRequestDto request = TestDataFactory.createTransferPlayerRequestDto();

        Mockito.doNothing().when(teamFacade).transferPlayer(request.getFromTeamId(), request.getToTeamId(), request.getPlayerId());

        ResponseEntity<Void> response = teamController.transferPlayer(request);

        assertThat(response.getStatusCode()).isEqualTo(NO_CONTENT);

        Mockito.verify(teamFacade).transferPlayer(request.getFromTeamId(), request.getToTeamId(), request.getPlayerId());
    }

    @Test
    void assignManager_success() {
        Mockito.doNothing().when(teamFacade).assignManager(teamId, managerId);

        ResponseEntity<Void> response = teamController.assignManager(teamId, managerId);

        assertThat(response.getStatusCode()).isEqualTo(NO_CONTENT);

        Mockito.verify(teamFacade).assignManager(teamId, managerId);
    }

    @Test
    void removeManager_success() {
        Mockito.doNothing().when(teamFacade).removeManager(teamId);

        ResponseEntity<Void> response = teamController.removeManager(teamId);

        assertThat(response.getStatusCode()).isEqualTo(NO_CONTENT);

        Mockito.verify(teamFacade).removeManager(teamId);
    }

    @Test
    void createLeague_success() {
        UpsertLeagueRequestDto request = TestDataFactory.createUpsertLeagueRequestDto(TestDataFactory.DEFAULT_LEAGUE_NAME, TestDataFactory.DEFAULT_COUNTRY);
        LeagueWithoutTeamsDto createdLeague = TestDataFactory.createDefaultLeagueDto();

        Mockito.when(teamFacade.createLeague(request)).thenReturn(createdLeague);

        ResponseEntity<ApiResponseDto<LeagueWithoutTeamsDto>> response = teamController.createLeague(request);

        assertThat(response.getStatusCode()).isEqualTo(CREATED);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getData()).isEqualTo(createdLeague);

        Mockito.verify(teamFacade).createLeague(request);
    }

    @Test
    void updateLeague_success() {
        UpsertLeagueRequestDto request = TestDataFactory.createUpsertLeagueRequestDto(TestDataFactory.DEFAULT_LEAGUE_NAME, TestDataFactory.DEFAULT_COUNTRY);
        LeagueWithoutTeamsDto updatedLeague = TestDataFactory.createDefaultLeagueDto();

        Mockito.when(teamFacade.updateLeague(leagueId, request)).thenReturn(updatedLeague);

        ResponseEntity<ApiResponseDto<LeagueWithoutTeamsDto>> response = teamController.updateLeague(leagueId, request);

        assertThat(response.getStatusCode()).isEqualTo(OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getData()).isEqualTo(updatedLeague);

        Mockito.verify(teamFacade).updateLeague(leagueId, request);
    }

    @Test
    void deleteLeague_success() {
        Mockito.doNothing().when(teamFacade).deleteLeague(leagueId);

        ResponseEntity<Void> response = teamController.deleteLeague(leagueId);

        assertThat(response.getStatusCode()).isEqualTo(NO_CONTENT);

        Mockito.verify(teamFacade).deleteLeague(leagueId);
    }

    @Test
    void getAllLeagues_success() {
        List<LeagueWithoutTeamsDto> leagues = List.of(TestDataFactory.createDefaultLeagueDto());

        Mockito.when(teamFacade.findAllLeagues()).thenReturn(leagues);

        ResponseEntity<ApiResponseDto<List<LeagueWithoutTeamsDto>>> response = teamController.getAllLeagues();

        assertThat(response.getStatusCode()).isEqualTo(OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getData()).isEqualTo(leagues);

        Mockito.verify(teamFacade).findAllLeagues();
    }

    @Test
    void getLeagueById_success() {
        EuropeChampionsLeagueDto league = TestDataFactory.createEuropeChampionsLeagueDto(TestDataFactory.DEFAULT_LEAGUE_ID, TestDataFactory.DEFAULT_LEAGUE_NAME, TestDataFactory.DEFAULT_COUNTRY);

        Mockito.when(teamFacade.findLeagueById(leagueId)).thenReturn(league);

        ResponseEntity<ApiResponseDto<EuropeChampionsLeagueDto>> response = teamController.getLeagueById(leagueId);

        assertThat(response.getStatusCode()).isEqualTo(OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getData()).isEqualTo(league);

        Mockito.verify(teamFacade).findLeagueById(leagueId);
    }

    @Test
    void getTeamById_nonExistingTeam_throwsResourceNotFoundException() {
        Mockito.when(teamFacade.findById(teamId))
                .thenThrow(new ResourceNotFoundException("Team not found"));

        assertThatThrownBy(() -> teamController.getTeamById(teamId))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Team not found");

        Mockito.verify(teamFacade).findById(teamId);
    }

    @Test
    void updateTeam_nonExistingTeam_throwsResourceNotFoundException() {
        UpdateTeamRequestDto request = TestDataFactory.createUpdateTeamRequestDto(TestDataFactory.DEFAULT_TEAM_NAME, TestDataFactory.DEFAULT_BUDGET);

        Mockito.when(teamFacade.updateTeam(teamId, request))
                .thenThrow(new ResourceNotFoundException("Team not found"));

        assertThatThrownBy(() -> teamController.updateTeam(teamId, request))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Team not found");

        Mockito.verify(teamFacade).updateTeam(teamId, request);
    }

    @Test
    void deleteTeam_nonExistingTeam_throwsResourceNotFoundException() {
        Mockito.doThrow(new ResourceNotFoundException("Team not found"))
                .when(teamFacade).deleteTeam(teamId);

        assertThatThrownBy(() -> teamController.deleteTeam(teamId))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Team not found");

        Mockito.verify(teamFacade).deleteTeam(teamId);
    }

    @Test
    void assignPlayer_invalidPlayerOrTeam_throwsResourceNotFoundException() {
        Mockito.doThrow(new ResourceNotFoundException("Player or team not found"))
                .when(teamFacade).assignPlayer(teamId, playerId);

        assertThatThrownBy(() -> teamController.assignPlayer(teamId, playerId))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Player or team not found");

        Mockito.verify(teamFacade).assignPlayer(teamId, playerId);
    }

    @Test
    void removePlayer_invalidPlayerOrTeam_throwsResourceNotFoundException() {
        Mockito.doThrow(new ResourceNotFoundException("Player not found"))
                .when(teamFacade).removePlayer(teamId, playerId);

        assertThatThrownBy(() -> teamController.removePlayer(teamId, playerId))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Player not found");

        Mockito.verify(teamFacade).removePlayer(teamId, playerId);
    }

    @Test
    void transferPlayer_invalidTeamsOrPlayer_throwsResourceNotFoundException() {
        TransferPlayerRequestDto request = TestDataFactory.createTransferPlayerRequestDto();

        Mockito.doThrow(new ResourceNotFoundException("Transfer failed"))
                .when(teamFacade)
                .transferPlayer(request.getFromTeamId(), request.getToTeamId(), request.getPlayerId());

        assertThatThrownBy(() -> teamController.transferPlayer(request))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Transfer failed");

        Mockito.verify(teamFacade).transferPlayer(request.getFromTeamId(), request.getToTeamId(), request.getPlayerId());
    }

    @Test
    void assignManager_invalidTeamOrManager_throwsResourceNotFoundException() {
        Mockito.doThrow(new ResourceNotFoundException("Manager or team not found"))
                .when(teamFacade).assignManager(teamId, managerId);

        assertThatThrownBy(() -> teamController.assignManager(teamId, managerId))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Manager or team not found");

        Mockito.verify(teamFacade).assignManager(teamId, managerId);
    }

    @Test
    void removeManager_nonExistingTeam_throwsResourceNotFoundException() {
        Mockito.doThrow(new ResourceNotFoundException("Team not found"))
                .when(teamFacade).removeManager(teamId);

        assertThatThrownBy(() -> teamController.removeManager(teamId))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Team not found");

        Mockito.verify(teamFacade).removeManager(teamId);
    }

    @Test
    void getLeagueById_nonExistingLeague_throwsResourceNotFoundException() {
        Mockito.when(teamFacade.findLeagueById(leagueId))
                .thenThrow(new ResourceNotFoundException("League not found"));

        assertThatThrownBy(() -> teamController.getLeagueById(leagueId))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("League not found");

        Mockito.verify(teamFacade).findLeagueById(leagueId);
    }

    @Test
    void deleteLeague_nonExistingLeague_throwsResourceNotFoundException() {
        Mockito.doThrow(new ResourceNotFoundException("League not found")).when(teamFacade).deleteLeague(leagueId);

        assertThatThrownBy(() -> teamController.deleteLeague(leagueId))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("League not found");

        Mockito.verify(teamFacade).deleteLeague(leagueId);
    }
}