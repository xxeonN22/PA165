package cz.fi.muni.pa165.team.rest;

import com.fasterxml.jackson.databind.ObjectMapper;
import cz.fi.muni.pa165.api.commonDto.ApiResponseDto;
import cz.fi.muni.pa165.api.financeService.BudgetResponseDto;
import cz.fi.muni.pa165.team.api.dto.CreateTeamRequestDto;
import cz.fi.muni.pa165.team.api.dto.UpdateTeamRequestDto;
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

import java.math.BigDecimal;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class TeamControllerIT {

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
    void createTeam_validRequest_returnsCreated() throws Exception {
        Long leagueId = createLeague();
        mockCreateTeam(leagueId);
    }

    @Test
    void updateTeam_existingTeam_returnsUpdated() throws Exception {
        Long leagueId = createLeague();
        Long teamId = mockCreateTeam(leagueId);

        UpdateTeamRequestDto updateDto = TestDataFactory.createUpdateTeamRequestDto("Updated Team", BigDecimal.valueOf(3_000_000));

        mockMvc.perform(put("/teams/{teamId}", teamId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateDto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Team updated"));
    }

    @Test
    void findTeamById_existingTeam_returnsTeam() throws Exception {
        Long leagueId = createLeague();
        Long teamId = mockCreateTeam(leagueId);

        mockMvc.perform(get("/teams/{teamId}", teamId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Team retrieved"));
    }

    @Test
    void findAllTeams_returnsList() throws Exception {
        Long leagueId = createLeague();
        mockCreateTeam(leagueId);

        mockMvc.perform(get("/teams"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Teams retrieved"));
    }

    @Test
    void findAvailableTeams_returnsList() throws Exception {
        Long leagueId = createLeague();
        mockCreateTeam(leagueId);

        mockMvc.perform(get("/teams/available"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Available teams retrieved"));
    }

    @Test
    void assignManager_validRequest_returnsNoContent() throws Exception {
        Long leagueId = createLeague();
        Long teamId = mockCreateTeam(leagueId);

        when(userServiceClient.getUserById(anyLong()))
                .thenReturn(ApiResponseDto.ok("Manager found", TestDataFactory.createUserResponseDto(TestDataFactory.DEFAULT_MANAGER_ID)));

        mockMvc.perform(post("/teams/{teamId}/manager/{managerId}", teamId, TestDataFactory.DEFAULT_MANAGER_ID))
                .andExpect(status().isNoContent());
    }

    @Test
    void assignPlayer_validRequest_returnsNoContent() throws Exception {
        Long leagueId = createLeague();
        Long teamId = mockCreateTeam(leagueId);

        when(playerServiceClient.getPlayerById(anyLong()))
                .thenReturn(ApiResponseDto.ok("Player found", TestDataFactory.createPlayerResponseDto(TestDataFactory.DEFAULT_PLAYER_ID)));

        mockMvc.perform(post("/teams/{teamId}/players/{playerId}", teamId, TestDataFactory.DEFAULT_PLAYER_ID))
                .andExpect(status().isNoContent());
    }

    @Test
    void removeManager_existingManager_returnsNoContent() throws Exception {
        Long leagueId = createLeague();
        Long teamId = mockCreateTeam(leagueId);

        mockMvc.perform(delete("/teams/{teamId}/manager", teamId))
                .andExpect(status().isNoContent());
    }

    @Test
    void deleteTeam_existingTeam_returnsNoContent() throws Exception {
        Long leagueId = createLeague();
        Long teamId = mockCreateTeam(leagueId);

        mockMvc.perform(delete("/teams/{teamId}", teamId))
                .andExpect(status().isNoContent());
    }

    // ================= PRIVATE HELPERS ===================

    private Long createLeague() throws Exception {
        String body = objectMapper.writeValueAsString(TestDataFactory.createUpsertLeagueRequestDto(TestDataFactory.DEFAULT_LEAGUE_NAME, TestDataFactory.DEFAULT_COUNTRY));

        String response = mockMvc.perform(post("/teams/leagues")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();

        return objectMapper.readTree(response).path("data").path("id").asLong();
    }

    private Long mockCreateTeam(Long leagueId) throws Exception {
        CreateTeamRequestDto dto = TestDataFactory.createSimpleCreateTeamRequestDto(leagueId);

        BudgetResponseDto budgetDto = TestDataFactory.createBudgetResponseDto(
                TestDataFactory.DEFAULT_BUDGET_ID,
                TestDataFactory.DEFAULT_TEAM_ID,
                dto.getInitialBudgetAmount()
        );

        when(financeServiceClient.create(any()))
                .thenReturn(ApiResponseDto.ok("Budget created", budgetDto));

        when(financeServiceClient.getByTeamId(anyLong()))
                .thenReturn(ApiResponseDto.ok("Budget retrieved", budgetDto));

        String response = mockMvc.perform(post("/teams")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.message").value("Team created"))
                .andReturn()
                .getResponse()
                .getContentAsString();

        return objectMapper.readTree(response).path("data").path("id").asLong();
    }
}