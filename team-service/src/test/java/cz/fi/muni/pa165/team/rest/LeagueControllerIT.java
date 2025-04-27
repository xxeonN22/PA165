package cz.fi.muni.pa165.team.rest;

import com.fasterxml.jackson.databind.ObjectMapper;
import cz.fi.muni.pa165.api.commonDto.ApiResponseDto;
import cz.fi.muni.pa165.api.financeService.BudgetResponseDto;
import cz.fi.muni.pa165.team.api.dto.CreateTeamRequestDto;
import cz.fi.muni.pa165.team.api.dto.UpsertLeagueRequestDto;
import cz.fi.muni.pa165.team.service.FinanceServiceClient;
import cz.fi.muni.pa165.team.service.PlayerServiceClient;
import cz.fi.muni.pa165.team.service.TeamBudgetMessageProducer;
import cz.fi.muni.pa165.team.service.UserServiceClient;
import cz.fi.muni.pa165.team.util.TestDataFactory;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class LeagueControllerIT {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private FinanceServiceClient financeServiceClient;

    @MockitoBean
    private UserServiceClient userServiceClient;

    @MockitoBean
    private PlayerServiceClient playerServiceClient;

    @MockitoBean
    private TeamBudgetMessageProducer teamBudgetMessageProducer;

    @Test
    void createLeague_validRequest_returnsCreated() throws Exception {
        UpsertLeagueRequestDto requestDto = TestDataFactory.createUpsertLeagueRequestDto("New League", "Germany");

        mockMvc.perform(post("/teams/leagues")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestDto)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.message").value("League created"))
                .andExpect(jsonPath("$.data.name").value("New League"));
    }

    @Test
    void updateLeague_existingLeague_returnsOk() throws Exception {
        Long leagueId = createLeague();

        UpsertLeagueRequestDto updateDto = TestDataFactory.createUpsertLeagueRequestDto("Updated League", "Czech Republic");

        mockMvc.perform(put("/teams/leagues/{leagueId}", leagueId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateDto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("League updated"))
                .andExpect(jsonPath("$.data.name").value("Updated League"));
    }

    @Test
    void findLeagueById_existingLeague_returnsLeague() throws Exception {
        Long leagueId = createLeague();

        mockMvc.perform(get("/teams/leagues/{leagueId}", leagueId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("League retrieved"))
                .andExpect(jsonPath("$.data.name").value(TestDataFactory.DEFAULT_LEAGUE_NAME));
    }

    @Test
    void findAllLeagues_returnsList() throws Exception {
        createLeague();

        mockMvc.perform(get("/teams/leagues"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Leagues retrieved"));
    }

    @Test
    void deleteLeague_existingLeague_returnsNoContent() throws Exception {
        Long leagueId = createLeague();
        mockMvc.perform(delete("/teams/leagues/{leagueId}", leagueId))
                .andExpect(status().isNoContent());
    }

    @Test
    void assignTeamToLeague_validRequest_returnsNoContent() throws Exception {
        Long leagueId = createLeague();
        Long teamId = createTeamWithoutLeague(); // <<< voláme createTeamWithoutLeague()!

        mockMvc.perform(post("/teams/{teamId}/league/{leagueId}", teamId, leagueId))
                .andExpect(status().isNoContent());
    }

    private Long createTeamWithoutLeague() throws Exception {
        CreateTeamRequestDto teamDto = TestDataFactory.createSimpleCreateTeamRequestDto();
        teamDto.setLeagueId(null);

        BudgetResponseDto budget = TestDataFactory.createBudgetResponseDto(TestDataFactory.DEFAULT_BUDGET_ID, TestDataFactory.DEFAULT_TEAM_ID, teamDto.getInitialBudgetAmount());

        when(financeServiceClient.create(any())).thenReturn(ApiResponseDto.ok("Budget created", budget));
        when(financeServiceClient.getByTeamId(any())).thenReturn(ApiResponseDto.ok("Budget retrieved", budget));

        String response = mockMvc.perform(post("/teams")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(teamDto)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();
        return objectMapper.readTree(response).path("data").path("id").asLong();
    }

    @Test
    void removeTeamFromLeague_validRequest_returnsNoContent() throws Exception {
        Long leagueId = createLeague();
        Long teamId = createTeam(leagueId);

        mockMvc.perform(delete("/teams/{teamId}/league", teamId))
                .andExpect(status().isNoContent());
    }

    private Long createLeague() throws Exception {
        UpsertLeagueRequestDto requestDto = TestDataFactory.createUpsertLeagueRequestDto(TestDataFactory.DEFAULT_LEAGUE_NAME, TestDataFactory.DEFAULT_COUNTRY);
        String response = mockMvc.perform(post("/teams/leagues")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestDto)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();
        return objectMapper.readTree(response).path("data").path("id").asLong();
    }

    private Long createTeam(Long leagueId) throws Exception {
        CreateTeamRequestDto teamDto = TestDataFactory.createSimpleCreateTeamRequestDto();
        teamDto.setLeagueId(leagueId);

        BudgetResponseDto budget = TestDataFactory.createBudgetResponseDto(TestDataFactory.DEFAULT_BUDGET_ID, TestDataFactory.DEFAULT_TEAM_ID, teamDto.getInitialBudgetAmount());

        when(financeServiceClient.create(any())).thenReturn(ApiResponseDto.ok("Budget created", budget));
        when(financeServiceClient.getByTeamId(any())).thenReturn(ApiResponseDto.ok("Budget retrieved", budget)); // MOCK AJ getByTeamId()

        String response = mockMvc.perform(post("/teams")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(teamDto)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();
        return objectMapper.readTree(response).path("data").path("id").asLong();
    }
}