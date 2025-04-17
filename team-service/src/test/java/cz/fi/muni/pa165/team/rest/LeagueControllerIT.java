package cz.fi.muni.pa165.team.rest;

import com.fasterxml.jackson.databind.ObjectMapper;
import cz.fi.muni.pa165.api.commonDto.ApiResponseDto;
import cz.fi.muni.pa165.api.financeService.BudgetResponseDto;
import cz.fi.muni.pa165.team.api.dto.CreateTeamRequestDto;
import cz.fi.muni.pa165.team.api.dto.UpsertLeagueRequestDto;
import cz.fi.muni.pa165.team.service.FinanceServiceClient;
import cz.fi.muni.pa165.team.service.PlayerServiceClient;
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
        createLeague();

        UpsertLeagueRequestDto updateDto = TestDataFactory.createUpsertLeagueRequestDto("Updated League", "Czech Republic");

        mockMvc.perform(put("/teams/leagues/{leagueId}", TestDataFactory.DEFAULT_LEAGUE_ID)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateDto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("League updated"))
                .andExpect(jsonPath("$.data.name").value("Updated League"));
    }

    @Test
    void findLeagueById_existingLeague_returnsLeague() throws Exception {
        createLeague();

        mockMvc.perform(get("/teams/leagues/{leagueId}", TestDataFactory.DEFAULT_LEAGUE_ID))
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
        createLeague();

        mockMvc.perform(delete("/teams/leagues/{leagueId}", TestDataFactory.DEFAULT_LEAGUE_ID))
                .andExpect(status().isNoContent());
    }

    @Test
    void assignTeamToLeague_validRequest_returnsNoContent() throws Exception {
        createLeague();
        createTeam();

        mockMvc.perform(post("/teams/{teamId}/league/{leagueId}", TestDataFactory.DEFAULT_TEAM_ID, TestDataFactory.DEFAULT_LEAGUE_ID))
                .andExpect(status().isNoContent());
    }

    @Test
    void removeTeamFromLeague_validRequest_returnsNoContent() throws Exception {
        createLeague();
        createTeam();

        mockMvc.perform(delete("/teams/{teamId}/league", TestDataFactory.DEFAULT_TEAM_ID))
                .andExpect(status().isNoContent());
    }

    private void createLeague() throws Exception {
        UpsertLeagueRequestDto requestDto = TestDataFactory.createUpsertLeagueRequestDto(TestDataFactory.DEFAULT_LEAGUE_NAME, TestDataFactory.DEFAULT_COUNTRY);
        mockMvc.perform(post("/teams/leagues")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestDto)))
                .andExpect(status().isCreated());
    }

    private void createTeam() throws Exception {
        CreateTeamRequestDto teamDto = TestDataFactory.createSimpleCreateTeamRequestDto();
        BudgetResponseDto budget = TestDataFactory.createBudgetResponseDto(TestDataFactory.DEFAULT_BUDGET_ID, TestDataFactory.DEFAULT_TEAM_ID, teamDto.getInitialBudgetAmount());
        when(financeServiceClient.create(any())).thenReturn(ApiResponseDto.ok("Budget created", budget));

        mockMvc.perform(post("/teams")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(teamDto)))
                .andExpect(status().isCreated());
    }
}