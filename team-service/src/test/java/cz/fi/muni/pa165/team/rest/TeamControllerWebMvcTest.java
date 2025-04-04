package cz.fi.muni.pa165.team.rest;

import com.fasterxml.jackson.databind.ObjectMapper;
import cz.fi.muni.pa165.api.teamService.*;
import cz.fi.muni.pa165.team.api.dto.CreateTeamRequestDto;
import cz.fi.muni.pa165.team.api.dto.TransferPlayerRequestDto;
import cz.fi.muni.pa165.team.api.dto.UpdateLeagueRequestDto;
import cz.fi.muni.pa165.team.api.dto.UpdateTeamRequestDto;
import cz.fi.muni.pa165.team.facade.TeamFacade;
import cz.fi.muni.pa165.team.util.ObjectConverter;
import cz.fi.muni.pa165.team.util.TestDataFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(TeamController.class)
@AutoConfigureMockMvc
class TeamControllerWebMvcTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private TeamFacade teamFacade;

    private CreateTeamRequestDto createTeamRequestDto;
    private UpdateTeamRequestDto updateTeamRequestDto;
    private TeamDto teamDto;
    private TeamDetailResponseDto teamDetailDto;
    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp() {
        createTeamRequestDto = TestDataFactory.createCreateTeamRequestDto();
        updateTeamRequestDto = TestDataFactory.createUpdateTeamRequestDto();
        teamDto = TestDataFactory.createTeamDto();
        teamDetailDto = TestDataFactory.createTeamDetailDto();
        objectMapper = new ObjectMapper();
    }

    @Test
    void createTeam_shouldReturnCreated() throws Exception {
        when(teamFacade.createTeam(any())).thenReturn(teamDto);

        mockMvc.perform(post("/teams")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createTeamRequestDto)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.message").value("Team created"))
                .andExpect(jsonPath("$.data.team.name").value("HC Košice"));
    }

    @Test
    void updateTeam_shouldReturnUpdated() throws Exception {
        UUID teamId = TestDataFactory.DEFAULT_TEAM_ID;
        when(teamFacade.updateTeam(eq(teamId), any())).thenReturn(teamDto);

        mockMvc.perform(put("/teams/{teamId}", teamId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateTeamRequestDto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Team updated"))
                .andExpect(jsonPath("$.data.team.name").value("HC Košice"));
    }

    @Test
    void getTeamById_shouldReturnTeamDetail() throws Exception {
        UUID teamId = TestDataFactory.DEFAULT_TEAM_ID;
        when(teamFacade.findById(teamId)).thenReturn(teamDetailDto);

        mockMvc.perform(get("/teams/{teamId}", teamId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Team retrieved"))
                .andExpect(jsonPath("$.data.name").value("HC Košice"));
    }

    @Test
    void deleteTeam_shouldReturnNoContent() throws Exception {
        UUID teamId = TestDataFactory.DEFAULT_TEAM_ID;

        mockMvc.perform(delete("/teams/{teamId}", teamId))
                .andExpect(status().isNoContent());

        verify(teamFacade).deleteTeam(teamId);
    }

    @Test
    void getAllTeams_shouldReturnList() throws Exception {
        TeamWithLeagueAndManagerDto teamWithLeagueAndManagerDto = TestDataFactory.createTeamWithLeagueAndManagerDto();
        when(teamFacade.findAll()).thenReturn(List.of(teamWithLeagueAndManagerDto));

        mockMvc.perform(get("/teams"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Teams retrieved"))
                .andExpect(jsonPath("$.data[0].team.name").value("HC Košice"));
    }

    @Test
    void assignPlayer_shouldReturnNoContent() throws Exception {
        UUID teamId = TestDataFactory.DEFAULT_TEAM_ID;
        UUID playerId = TestDataFactory.DEFAULT_PLAYER_ID;

        mockMvc.perform(post("/teams/{teamId}/players/{playerId}", teamId, playerId))
                .andExpect(status().isNoContent());

        verify(teamFacade).assignPlayer(teamId, playerId);
    }

    @Test
    void removePlayer_shouldReturnNoContent() throws Exception {
        UUID teamId = TestDataFactory.DEFAULT_TEAM_ID;
        UUID playerId = TestDataFactory.DEFAULT_PLAYER_ID;

        mockMvc.perform(delete("/teams/{teamId}/players/{playerId}", teamId, playerId))
                .andExpect(status().isNoContent());

        verify(teamFacade).removePlayer(teamId, playerId);
    }

    @Test
    void assignManager_shouldReturnNoContent() throws Exception {
        UUID teamId = TestDataFactory.DEFAULT_TEAM_ID;
        UUID managerId = TestDataFactory.DEFAULT_MANAGER_ID;

        mockMvc.perform(post("/teams/{teamId}/manager/{managerId}", teamId, managerId))
                .andExpect(status().isNoContent());

        verify(teamFacade).assignManager(teamId, managerId);
    }

    @Test
    void removeManager_shouldReturnNoContent() throws Exception {
        UUID teamId = TestDataFactory.DEFAULT_TEAM_ID;

        mockMvc.perform(delete("/teams/{teamId}/manager", teamId))
                .andExpect(status().isNoContent());

        verify(teamFacade).removeManager(teamId);
    }

    @Test
    void transferPlayer_shouldReturnNoContent() throws Exception {
        TransferPlayerRequestDto dto = TestDataFactory.createTransferPlayerRequestDto();

        mockMvc.perform(post("/teams/transfer")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isNoContent());

        verify(teamFacade).transferPlayer(dto.getFromTeamId(), dto.getToTeamId(), dto.getPlayerId());
    }

    @Test
    void getAvailableTeams_shouldReturnAvailableTeams() throws Exception {
        List<TeamWithLeagueAndManagerDto> availableTeams = List.of(TestDataFactory.createTeamWithLeagueAndManagerDto());

        when(teamFacade.findAvailableTeams()).thenReturn(availableTeams);

        mockMvc.perform(get("/teams/available"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].team.name").value("HC Košice"));

        verify(teamFacade).findAvailableTeams();
    }

    @Test
    void getTeamsByLeague_shouldReturnTeams() throws Exception {
        UUID leagueId = TestDataFactory.DEFAULT_LEAGUE_ID;
        List<TeamWithLeagueAndManagerDto> teams = List.of(TestDataFactory.createTeamWithLeagueAndManagerDto());

        when(teamFacade.findByLeagueId(leagueId)).thenReturn(teams);

        mockMvc.perform(get("/teams/league/{leagueId}", leagueId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].team.name").value("HC Košice"));

        verify(teamFacade).findByLeagueId(leagueId);
    }

    @Test
    void getPlayerIds_shouldReturnListOfUUIDs() throws Exception {
        UUID teamId = TestDataFactory.DEFAULT_TEAM_ID;
        List<UUID> playerIds = List.of(TestDataFactory.DEFAULT_PLAYER_ID);

        when(teamFacade.getPlayerIdsFromTeam(teamId)).thenReturn(playerIds);

        mockMvc.perform(get("/teams/{teamId}/players/ids", teamId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0]").value(TestDataFactory.DEFAULT_PLAYER_ID.toString()));

        verify(teamFacade).getPlayerIdsFromTeam(teamId);
    }

    @Test
    void getRosterWithStats_shouldReturnTeamStats() throws Exception {
        UUID teamId = TestDataFactory.DEFAULT_TEAM_ID;
        TeamPlayersStatsResponseDto statsDto = TeamPlayersStatsResponseDto.builder()
                .teamId(teamId)
                .players(List.of())
                .build();

        when(teamFacade.getTeamRosterWithStats(teamId)).thenReturn(statsDto);

        mockMvc.perform(get("/teams/{teamId}/players/stats", teamId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.teamId").value(teamId.toString()));

        verify(teamFacade).getTeamRosterWithStats(teamId);
    }

    @Test
    void assignTeamToLeague_shouldReturnNoContent() throws Exception {
        UUID teamId = TestDataFactory.DEFAULT_TEAM_ID;
        UUID leagueId = TestDataFactory.DEFAULT_LEAGUE_ID;

        mockMvc.perform(post("/teams/{teamId}/league/{leagueId}", teamId, leagueId))
                .andExpect(status().isNoContent());

        verify(teamFacade).assignTeamToLeague(teamId, leagueId);
    }

    @Test
    void removeTeamFromLeague_shouldReturnNoContent() throws Exception {
        UUID teamId = TestDataFactory.DEFAULT_TEAM_ID;

        mockMvc.perform(delete("/teams/{teamId}/league", teamId))
                .andExpect(status().isNoContent());

        verify(teamFacade).removeTeamFromLeague(teamId);
    }

    @Test
    void createLeague_shouldReturnCreatedLeague() throws Exception {
        LeagueWithoutTeamsDto requestDto = TestDataFactory.createLeagueWithoutTeamsDto();
        EuropeChampionsLeagueDto responseDto = EuropeChampionsLeagueDto.builder()
                .id(requestDto.getId())
                .name(requestDto.getName())
                .country(requestDto.getCountry())
                .build();

        when(teamFacade.createLeague(any())).thenReturn(responseDto);

        mockMvc.perform(post("/teams/leagues")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(ObjectConverter.convertObjectToJson(requestDto)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.id").value(requestDto.getId().toString()))
                .andExpect(jsonPath("$.data.name").value("Tipsport Extraliga"));

        verify(teamFacade).createLeague(any());
    }

    @Test
    void updateLeague_shouldReturnUpdatedLeague() throws Exception {
        UUID leagueId = TestDataFactory.DEFAULT_LEAGUE_ID;
        UpdateLeagueRequestDto updateDto = UpdateLeagueRequestDto.builder()
                .name("New League")
                .country("Czech Republic")
                .build();

        EuropeChampionsLeagueDto responseDto = EuropeChampionsLeagueDto.builder()
                .id(leagueId)
                .name(updateDto.getName())
                .country(updateDto.getCountry())
                .build();

        when(teamFacade.updateLeague(eq(leagueId), any())).thenReturn(responseDto);

        mockMvc.perform(put("/teams/leagues/{leagueId}", leagueId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(ObjectConverter.convertObjectToJson(updateDto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.id").value(leagueId.toString()))
                .andExpect(jsonPath("$.data.name").value("New League"));

        verify(teamFacade).updateLeague(eq(leagueId), any());
    }

    @Test
    void deleteLeague_shouldReturnNoContent() throws Exception {
        UUID leagueId = TestDataFactory.DEFAULT_LEAGUE_ID;

        mockMvc.perform(delete("/teams/leagues/{leagueId}", leagueId))
                .andExpect(status().isNoContent());

        verify(teamFacade).deleteLeague(leagueId);
    }

    @Test
    void getAllLeagues_shouldReturnListOfLeagues() throws Exception {
        List<LeagueWithoutTeamsDto> leagues = List.of(TestDataFactory.createLeagueWithoutTeamsDto());

        when(teamFacade.findAllLeagues()).thenReturn(leagues);

        mockMvc.perform(get("/teams/leagues"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].id").value(TestDataFactory.DEFAULT_LEAGUE_ID.toString()))
                .andExpect(jsonPath("$.data[0].name").value("Tipsport Extraliga"));

        verify(teamFacade).findAllLeagues();
    }

    @Test
    void getLeagueById_shouldReturnLeague() throws Exception {
        UUID leagueId = TestDataFactory.DEFAULT_LEAGUE_ID;
        EuropeChampionsLeagueDto leagueDto = EuropeChampionsLeagueDto.builder()
                .id(leagueId)
                .name("Tipsport Extraliga")
                .country("Slovakia")
                .build();

        when(teamFacade.findLeagueById(leagueId)).thenReturn(leagueDto);

        mockMvc.perform(get("/teams/leagues/{leagueId}", leagueId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.id").value(leagueId.toString()))
                .andExpect(jsonPath("$.data.name").value("Tipsport Extraliga"));

        verify(teamFacade).findLeagueById(leagueId);
    }
}