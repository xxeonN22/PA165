package cz.fi.muni.pa165.team.rest;

import com.fasterxml.jackson.databind.ObjectMapper;
import cz.fi.muni.pa165.api.teamService.*;
import cz.fi.muni.pa165.team.api.dto.CreateTeamRequestDto;
import cz.fi.muni.pa165.team.api.dto.TransferPlayerRequestDto;
import cz.fi.muni.pa165.team.api.dto.UpsertLeagueRequestDto;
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

import java.math.BigDecimal;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(TeamController.class)
@AutoConfigureMockMvc(addFilters = false)
class TeamControllerWebMvcTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private TeamFacade teamFacade;

    private final Long leagueId = TestDataFactory.DEFAULT_LEAGUE_ID;
    private final Long teamId = TestDataFactory.DEFAULT_TEAM_ID;
    private final Long playerId = TestDataFactory.DEFAULT_PLAYER_ID;

    private CreateTeamRequestDto createTeamRequestDto;
    private TeamDetailResponseDto teamDetailDto;

    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp() {
        createTeamRequestDto = TestDataFactory.createSimpleCreateTeamRequestDto();
        teamDetailDto = TestDataFactory.createTeamDetailDto();
        objectMapper = new ObjectMapper();
    }

    @Test
    void createTeam_shouldReturnCreated() throws Exception {
        BaseTeamDto baseTeamDto = TestDataFactory.createBaseTeamDto(teamId, "HC Košice",new BigDecimal("1200000.00"));

        when(teamFacade.createTeam(any())).thenReturn(baseTeamDto);

        mockMvc.perform(post("/teams")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createTeamRequestDto)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.message").value("Team created"))
                .andExpect(jsonPath("$.data.name").value("HC Košice"))
                .andExpect(jsonPath("$.data.budget").value(1200000.00))
                .andExpect(jsonPath("$.data.id").value(1));
    }

    @Test
    void updateTeam_shouldReturnUpdated() throws Exception {
        BaseTeamDto baseTeamDto = TestDataFactory.createBaseTeamDto(teamId, "HC Košice", BigDecimal.valueOf(2_200_000));

        when(teamFacade.updateTeam(eq(teamId), any())).thenReturn(baseTeamDto);

        mockMvc.perform(put("/teams/{teamId}", teamId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(TestDataFactory.createUpdateTeamRequestDto("HC Košice Updated", BigDecimal.valueOf(2_200_000)))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Team updated"))
                .andExpect(jsonPath("$.data.name").value("HC Košice"))
                .andExpect(jsonPath("$.data.budget").value(2200000));
    }

    @Test
    void getTeamById_shouldReturnTeamDetail() throws Exception {
        when(teamFacade.findById(teamId)).thenReturn(teamDetailDto);

        mockMvc.perform(get("/teams/{teamId}", teamId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Team retrieved"))
                .andExpect(jsonPath("$.data.name").value("HC Košice"));
    }

    @Test
    void deleteTeam_shouldReturnNoContent() throws Exception {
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
        mockMvc.perform(post("/teams/{teamId}/players/{playerId}", teamId, playerId))
                .andExpect(status().isNoContent());

        verify(teamFacade).assignPlayer(teamId, playerId);
    }

    @Test
    void removePlayer_shouldReturnNoContent() throws Exception {
        mockMvc.perform(delete("/teams/{teamId}/players/{playerId}", teamId, playerId))
                .andExpect(status().isNoContent());

        verify(teamFacade).removePlayer(teamId, playerId);
    }

    @Test
    void assignManager_shouldReturnNoContent() throws Exception {
        Long managerId = TestDataFactory.DEFAULT_MANAGER_ID;

        mockMvc.perform(post("/teams/{teamId}/manager/{managerId}", teamId, managerId))
                .andExpect(status().isNoContent());

        verify(teamFacade).assignManager(teamId, managerId);
    }

    @Test
    void removeManager_shouldReturnNoContent() throws Exception {
        mockMvc.perform(delete("/teams/{teamId}/manager", teamId))
                .andExpect(status().isNoContent());

        verify(teamFacade).removeManager(teamId);
    }

    @Test
    void transferPlayer_shouldReturnNoContent() throws Exception {
        TransferPlayerRequestDto dto = TestDataFactory.createTransferPlayerRequestDto();

        mockMvc.perform(post("/teams/transfers")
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
        List<TeamWithLeagueAndManagerDto> teams = List.of(TestDataFactory.createTeamWithLeagueAndManagerDto());

        when(teamFacade.findByLeagueId(leagueId)).thenReturn(teams);

        mockMvc.perform(get("/teams/league/{leagueId}", leagueId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].team.name").value("HC Košice"));

        verify(teamFacade).findByLeagueId(leagueId);
    }

    @Test
    void getPlayerIds_shouldReturnListOfUUIDs() throws Exception {
        List<Long> playerIds = List.of(TestDataFactory.DEFAULT_PLAYER_ID);

        when(teamFacade.getPlayerIdsFromTeam(teamId)).thenReturn(playerIds);

        mockMvc.perform(get("/teams/{teamId}/players/ids", teamId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0]").value(TestDataFactory.DEFAULT_PLAYER_ID.toString()));

        verify(teamFacade).getPlayerIdsFromTeam(teamId);
    }

    @Test
    void getRosterWithStats_shouldReturnTeamStats() throws Exception {
        TeamPlayersStatsResponseDto statsDto = TestDataFactory.createTeamPlayersStatsResponseDto(teamId);

        when(teamFacade.getTeamRosterWithStats(teamId)).thenReturn(statsDto);

        mockMvc.perform(get("/teams/{teamId}/players/stats", teamId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.teamId").value(teamId.toString()));

        verify(teamFacade).getTeamRosterWithStats(teamId);
    }

    @Test
    void assignTeamToLeague_shouldReturnNoContent() throws Exception {
        mockMvc.perform(post("/teams/{teamId}/league/{leagueId}", teamId, leagueId))
                .andExpect(status().isNoContent());

        verify(teamFacade).assignTeamToLeague(teamId, leagueId);
    }

    @Test
    void removeTeamFromLeague_shouldReturnNoContent() throws Exception {
        mockMvc.perform(delete("/teams/{teamId}/league", teamId))
                .andExpect(status().isNoContent());

        verify(teamFacade).removeTeamFromLeague(teamId);
    }

    @Test
    void createLeague_shouldReturnCreatedLeague() throws Exception {
        LeagueWithoutTeamsDto responseDto = TestDataFactory.createLeagueWithoutTeamsDto(leagueId, "Tipsport Extraliga", "Slovakia");

        UpsertLeagueRequestDto requestDto = TestDataFactory.createUpsertLeagueRequestDto("Tipsport Extraliga", "Slovakia");

        when(teamFacade.createLeague(any())).thenReturn(responseDto);

        mockMvc.perform(post("/teams/leagues")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(ObjectConverter.convertObjectToJson(requestDto)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.id").value(responseDto.getId().toString()))
                .andExpect(jsonPath("$.data.name").value("Tipsport Extraliga"))
                .andExpect(jsonPath("$.data.country").value("Slovakia"));

        verify(teamFacade).createLeague(any());
    }

    @Test
    void updateLeague_shouldReturnUpdatedLeague() throws Exception {
        UpsertLeagueRequestDto updateDto = TestDataFactory.createUpsertLeagueRequestDto("New League", "Czech Republic");

        LeagueWithoutTeamsDto responseDto = TestDataFactory.createLeagueWithoutTeamsDto(leagueId, updateDto.getName(), updateDto.getCountry());

        when(teamFacade.updateLeague(eq(leagueId), any())).thenReturn(responseDto);

        mockMvc.perform(put("/teams/leagues/{leagueId}", leagueId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(ObjectConverter.convertObjectToJson(updateDto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.id").value(leagueId.toString()))
                .andExpect(jsonPath("$.data.name").value("New League"))
                .andExpect(jsonPath("$.data.country").value("Czech Republic"));

        verify(teamFacade).updateLeague(eq(leagueId), any());
    }

    @Test
    void deleteLeague_shouldReturnNoContent() throws Exception {
        mockMvc.perform(delete("/teams/leagues/{leagueId}", leagueId))
                .andExpect(status().isNoContent());

        verify(teamFacade).deleteLeague(leagueId);
    }

    @Test
    void getAllLeagues_shouldReturnListOfLeagues() throws Exception {
        List<LeagueWithoutTeamsDto> leagues = List.of(TestDataFactory.createLeagueWithoutTeamsDto(leagueId, "Tipsport Extraliga", "Slovakia"));

        when(teamFacade.findAllLeagues()).thenReturn(leagues);

        mockMvc.perform(get("/teams/leagues"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].id").value(TestDataFactory.DEFAULT_LEAGUE_ID.toString()))
                .andExpect(jsonPath("$.data[0].name").value("Tipsport Extraliga"));

        verify(teamFacade).findAllLeagues();
    }

    @Test
    void getLeagueById_shouldReturnLeague() throws Exception {
        EuropeChampionsLeagueDto leagueDto = TestDataFactory.createEuropeChampionsLeagueDto(leagueId, "Tipsport Extraliga", "Slovakia");

        when(teamFacade.findLeagueById(leagueId)).thenReturn(leagueDto);

        mockMvc.perform(get("/teams/leagues/{leagueId}", leagueId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.id").value(leagueId.toString()))
                .andExpect(jsonPath("$.data.name").value("Tipsport Extraliga"));

        verify(teamFacade).findLeagueById(leagueId);
    }
}