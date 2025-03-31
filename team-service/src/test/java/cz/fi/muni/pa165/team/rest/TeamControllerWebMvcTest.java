package cz.fi.muni.pa165.team.rest;

import com.fasterxml.jackson.databind.ObjectMapper;
import cz.fi.muni.pa165.api.playerService.PlayerWithStatsOnlyResponseDto;
import cz.fi.muni.pa165.api.teamService.EuropeChampionsLeagueDto;
import cz.fi.muni.pa165.api.teamService.TeamDto;
import cz.fi.muni.pa165.api.teamService.TeamPlayersStatsResponseDto;
import cz.fi.muni.pa165.api.teamService.TeamSimpleResponseDto;
import cz.fi.muni.pa165.exceptions.ConflictException;
import cz.fi.muni.pa165.exceptions.ResourceNotFoundException;
import cz.fi.muni.pa165.rest.exceptionhandling.CustomRestGlobalExceptionHandler;
import cz.fi.muni.pa165.team.api.dto.*;
import cz.fi.muni.pa165.team.facade.TeamFacade;
import cz.fi.muni.pa165.team.util.TestDataFactory;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@Import(CustomRestGlobalExceptionHandler.class)
@WebMvcTest(TeamController.class)
class TeamControllerWebMvcTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private TeamFacade teamFacade;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void createTeam_validRequest_returns201() throws Exception {
        TeamDto dto = TestDataFactory.createTeamDtoOne();

        Mockito.when(teamFacade.createTeam(any(TeamDto.class))).thenReturn(dto);

        mockMvc.perform(post("/teams")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(dto.getId().toString()));
    }

    @Test
    void createTeam_duplicateName_returns409() throws Exception {
        TeamDto dto = TestDataFactory.createTeamDtoOne();

        Mockito.when(teamFacade.createTeam(any(TeamDto.class)))
                .thenThrow(new ConflictException("Team with name already exists"));

        mockMvc.perform(post("/teams")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.statusCode").value(409))
                .andExpect(jsonPath("$.error").value("CONFLICT"))
                .andExpect(jsonPath("$.message").value("Team with name already exists"));
    }

    @Test
    void getTeam_validId_returns200() throws Exception {
        TeamDto dto = TestDataFactory.createTeamDtoOne();

        Mockito.when(teamFacade.findById(dto.getId())).thenReturn(dto);

        mockMvc.perform(get("/teams/{teamId}", dto.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(dto.getId().toString()));
    }

    @Test
    void getTeam_notFound_returns404() throws Exception {
        UUID teamId = TestDataFactory.TEAM_ID_1;

        Mockito.when(teamFacade.findById(teamId))
                .thenThrow(new ResourceNotFoundException("Team not found"));

        mockMvc.perform(get("/teams/{teamId}", teamId))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.statusCode").value(404))
                .andExpect(jsonPath("$.error").value("NOT_FOUND"))
                .andExpect(jsonPath("$.message").value("Team not found"));
    }

    @Test
    void updateTeam_validRequest_returns200() throws Exception {
        TeamDto dto = TestDataFactory.createTeamDtoOne();

        Mockito.when(teamFacade.updateTeam(eq(dto.getId()), any(TeamDto.class))).thenReturn(dto);

        mockMvc.perform(put("/teams/{teamId}", dto.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(dto.getId().toString()));
    }

    @Test
    void updateTeam_notFound_returns404() throws Exception {
        TeamDto dto = TestDataFactory.createTeamDtoOne();

        Mockito.when(teamFacade.updateTeam(eq(dto.getId()), any(TeamDto.class)))
                .thenThrow(new ResourceNotFoundException("Team not found"));

        mockMvc.perform(put("/teams/{teamId}", dto.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.statusCode").value(404))
                .andExpect(jsonPath("$.error").value("NOT_FOUND"))
                .andExpect(jsonPath("$.message").value("Team not found"));
    }

    @Test
    void deleteTeam_validId_returns204() throws Exception {
        UUID id = TestDataFactory.TEAM_ID_1;

        mockMvc.perform(delete("/teams/{teamId}", id))
                .andExpect(status().isNoContent());

        Mockito.verify(teamFacade).deleteTeam(id);
    }

    @Test
    void deleteTeam_notFound_returns404() throws Exception {
        UUID id = TestDataFactory.TEAM_ID_1;

        Mockito.doThrow(new ResourceNotFoundException("Team not found")).when(teamFacade)
                .deleteTeam(id);

        mockMvc.perform(delete("/teams/{teamId}", id))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.statusCode").value(404))
                .andExpect(jsonPath("$.message").value("Team not found"));
    }

    @Test
    void getAllTeams_returnsList() throws Exception {
        TeamSimpleResponseDto dto = TestDataFactory.createTeamSimpleDtoOne();

        Mockito.when(teamFacade.findAll()).thenReturn(List.of(dto));

        mockMvc.perform(get("/teams"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].id").value(dto.getId().toString()));
    }

    @Test
    void getAvailableTeams_returnsList() throws Exception {
        TeamSimpleResponseDto dto = TestDataFactory.createTeamSimpleDtoOne();

        Mockito.when(teamFacade.findAvailableTeams()).thenReturn(List.of(dto));

        mockMvc.perform(get("/teams/available"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].id").value(dto.getId().toString()));
    }

    @Test
    void getTeamsByLeague_returnsList() throws Exception {
        UUID leagueId = TestDataFactory.LEAGUE_ID;
        TeamSimpleResponseDto dto = TestDataFactory.createTeamSimpleDtoOne();

        Mockito.when(teamFacade.findByLeagueId(leagueId)).thenReturn(List.of(dto));

        mockMvc.perform(get("/teams/league/{leagueId}", leagueId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].id").value(dto.getId().toString()));
    }

    @Test
    void getPlayerIds_validTeam_returnsList() throws Exception {
        UUID teamId = TestDataFactory.TEAM_ID_1;
        UUID playerId = TestDataFactory.PLAYER_ID;

        Mockito.when(teamFacade.getPlayerIdsFromTeam(teamId)).thenReturn(List.of(playerId));

        mockMvc.perform(get("/teams/{teamId}/players/ids", teamId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0]").value(playerId.toString()));
    }

    @Test
    void getPlayerIds_teamNotFound_returns404() throws Exception {
        UUID teamId = TestDataFactory.TEAM_ID_1;

        Mockito.when(teamFacade.getPlayerIdsFromTeam(teamId))
                .thenThrow(new ResourceNotFoundException("Team not found"));

        mockMvc.perform(get("/teams/{teamId}/players/ids", teamId))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.statusCode").value(404))
                .andExpect(jsonPath("$.message").value("Team not found"));
    }

    @Test
    void getTeamRosterStats_validTeam_returnsDto() throws Exception {
        UUID teamId = TestDataFactory.TEAM_ID_1;
        PlayerWithStatsOnlyResponseDto playerStats = new PlayerWithStatsOnlyResponseDto();
        playerStats.setId(TestDataFactory.PLAYER_ID);
        playerStats.setStrength(88);

        TeamPlayersStatsResponseDto dto = new TeamPlayersStatsResponseDto();
        dto.setTeamId(teamId);
        dto.setPlayers(List.of(playerStats));

        Mockito.when(teamFacade.getTeamRosterWithStats(teamId)).thenReturn(dto);

        mockMvc.perform(get("/teams/{teamId}/players/stats", teamId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.teamId").value(teamId.toString()))
                .andExpect(jsonPath("$.players[0].id").value(playerStats.getId().toString()))
                .andExpect(jsonPath("$.players[0].strength").value(88));
    }

    @Test
    void getTeamRosterStats_teamNotFound_returns404() throws Exception {
        UUID teamId = TestDataFactory.TEAM_ID_1;

        Mockito.when(teamFacade.getTeamRosterWithStats(teamId))
                .thenThrow(new ResourceNotFoundException("Team not found"));

        mockMvc.perform(get("/teams/{teamId}/players/stats", teamId))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.statusCode").value(404))
                .andExpect(jsonPath("$.message").value("Team not found"));
    }

    @Test
    void assignPlayer_validInput_returns200() throws Exception {
        UUID teamId = TestDataFactory.TEAM_ID_1;
        UUID playerId = TestDataFactory.PLAYER_ID;

        mockMvc.perform(post("/teams/{teamId}/players/{playerId}", teamId, playerId))
                .andExpect(status().isOk());

        Mockito.verify(teamFacade).assignPlayer(teamId, playerId);
    }

    @Test
    void assignPlayer_conflict_returns409() throws Exception {
        UUID teamId = TestDataFactory.TEAM_ID_1;
        UUID playerId = TestDataFactory.PLAYER_ID;

        Mockito.doThrow(new ConflictException("Player already assigned")).when(teamFacade)
                .assignPlayer(teamId, playerId);

        mockMvc.perform(post("/teams/{teamId}/players/{playerId}", teamId, playerId))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.error").value("CONFLICT"))
                .andExpect(jsonPath("$.message").value("Player already assigned"));
    }

    @Test
    void removePlayer_validInput_returns200() throws Exception {
        UUID teamId = TestDataFactory.TEAM_ID_1;
        UUID playerId = TestDataFactory.PLAYER_ID;

        mockMvc.perform(delete("/teams/{teamId}/players/{playerId}", teamId, playerId))
                .andExpect(status().isOk());

        Mockito.verify(teamFacade).removePlayer(teamId, playerId);
    }

    @Test
    void removePlayer_notPartOfTeam_returns409() throws Exception {
        UUID teamId = TestDataFactory.TEAM_ID_1;
        UUID playerId = TestDataFactory.PLAYER_ID;

        Mockito.doThrow(new ConflictException("Player is not part of the team")).when(teamFacade)
                .removePlayer(teamId, playerId);

        mockMvc.perform(delete("/teams/{teamId}/players/{playerId}", teamId, playerId))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("Player is not part of the team"));
    }

    @Test
    void transferPlayer_validInput_returns200() throws Exception {
        UUID fromTeamId = TestDataFactory.TEAM_ID_1;
        UUID toTeamId = TestDataFactory.TEAM_ID_2;
        UUID playerId = TestDataFactory.PLAYER_ID;

        mockMvc.perform(post("/teams/transfer")
                        .param("fromTeamId", fromTeamId.toString())
                        .param("toTeamId", toTeamId.toString())
                        .param("playerId", playerId.toString()))
                .andExpect(status().isOk());

        Mockito.verify(teamFacade).transferPlayer(fromTeamId, toTeamId, playerId);
    }

    @Test
    void transferPlayer_invalidTransfer_returns409() throws Exception {
        UUID fromTeamId = TestDataFactory.TEAM_ID_1;
        UUID toTeamId = TestDataFactory.TEAM_ID_2;
        UUID playerId = TestDataFactory.PLAYER_ID;

        Mockito.doThrow(new ConflictException("Invalid transfer")).when(teamFacade)
                .transferPlayer(fromTeamId, toTeamId, playerId);

        mockMvc.perform(post("/teams/transfer")
                        .param("fromTeamId", fromTeamId.toString())
                        .param("toTeamId", toTeamId.toString())
                        .param("playerId", playerId.toString()))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("Invalid transfer"));
    }

    @Test
    void assignManager_validInput_returns200() throws Exception {
        UUID teamId = TestDataFactory.TEAM_ID_1;
        UUID managerId = TestDataFactory.MANAGER_ID;

        mockMvc.perform(post("/teams/{teamId}/manager/{managerId}", teamId, managerId))
                .andExpect(status().isOk());

        Mockito.verify(teamFacade).assignManager(teamId, managerId);
    }

    @Test
    void removeManager_validInput_returns200() throws Exception {
        UUID teamId = TestDataFactory.TEAM_ID_1;

        mockMvc.perform(delete("/teams/{teamId}/manager", teamId))
                .andExpect(status().isOk());

        Mockito.verify(teamFacade).removeManager(teamId);
    }

    @Test
    void removeManager_teamNotFound_returns404() throws Exception {
        UUID teamId = TestDataFactory.TEAM_ID_1;

        Mockito.doThrow(new ResourceNotFoundException("Team not found")).when(teamFacade)
                .removeManager(teamId);

        mockMvc.perform(delete("/teams/{teamId}/manager", teamId))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Team not found"));
    }

    @Test
    void createLeague_validRequest_returns201() throws Exception {
        EuropeChampionsLeagueDto dto = TestDataFactory.createLeagueDto();

        Mockito.when(teamFacade.createLeague(any(EuropeChampionsLeagueDto.class))).thenReturn(dto);

        mockMvc.perform(post("/teams/leagues")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(dto.getId().toString()));
    }

    @Test
    void createLeague_conflict_returns409() throws Exception {
        EuropeChampionsLeagueDto dto = TestDataFactory.createLeagueDto();

        Mockito.when(teamFacade.createLeague(any(EuropeChampionsLeagueDto.class)))
                .thenThrow(new ConflictException("League already exists"));

        mockMvc.perform(post("/teams/leagues")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("League already exists"));
    }

    @Test
    void updateLeague_validRequest_returns200() throws Exception {
        UUID leagueId = TestDataFactory.LEAGUE_ID;
        EuropeChampionsLeagueDto dto = TestDataFactory.createLeagueDto();

        Mockito.when(teamFacade.updateLeague(eq(leagueId), any(EuropeChampionsLeagueDto.class))).thenReturn(dto);

        mockMvc.perform(put("/teams/leagues/{leagueId}", leagueId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(leagueId.toString()));
    }

    @Test
    void updateLeague_notFound_returns404() throws Exception {
        UUID leagueId = TestDataFactory.LEAGUE_ID;
        EuropeChampionsLeagueDto dto = TestDataFactory.createLeagueDto();

        Mockito.when(teamFacade.updateLeague(eq(leagueId), any(EuropeChampionsLeagueDto.class)))
                .thenThrow(new ResourceNotFoundException("League not found"));

        mockMvc.perform(put("/teams/leagues/{leagueId}", leagueId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("League not found"));
    }

    @Test
    void deleteLeague_valid_returns204() throws Exception {
        UUID leagueId = TestDataFactory.LEAGUE_ID;

        mockMvc.perform(delete("/teams/leagues/{leagueId}", leagueId))
                .andExpect(status().isNoContent());

        Mockito.verify(teamFacade).deleteLeague(leagueId);
    }

    @Test
    void getAllLeagues_returnsList() throws Exception {
        EuropeChampionsLeagueDto dto = TestDataFactory.createLeagueDto();

        Mockito.when(teamFacade.findAllLeagues()).thenReturn(List.of(dto));

        mockMvc.perform(get("/teams/leagues"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].id").value(dto.getId().toString()));
    }

    @Test
    void getLeagueById_valid_returnsDto() throws Exception {
        UUID leagueId = TestDataFactory.LEAGUE_ID;
        EuropeChampionsLeagueDto dto = TestDataFactory.createLeagueDto();

        Mockito.when(teamFacade.findLeagueById(leagueId)).thenReturn(dto);

        mockMvc.perform(get("/teams/leagues/{leagueId}", leagueId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(leagueId.toString()));
    }

    @Test
    void assignTeamToLeague_valid_returns200() throws Exception {
        UUID teamId = TestDataFactory.TEAM_ID_1;
        UUID leagueId = TestDataFactory.LEAGUE_ID;

        mockMvc.perform(post("/teams/{teamId}/league/{leagueId}", teamId, leagueId))
                .andExpect(status().isOk());

        Mockito.verify(teamFacade).assignTeamToLeague(teamId, leagueId);
    }
}