package cz.fi.muni.pa165.team.rest;

import com.fasterxml.jackson.databind.ObjectMapper;
import cz.fi.muni.pa165.api.commonDto.ApiResponseDto;
import cz.fi.muni.pa165.api.financeService.BudgetResponseDto;
import cz.fi.muni.pa165.api.playerService.PlayerResponseDto;
import cz.fi.muni.pa165.api.userService.UserResponseDto;
import cz.fi.muni.pa165.team.api.dto.CreateTeamRequestDto;
import cz.fi.muni.pa165.team.api.dto.UpdateTeamRequestDto;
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

    @Test
    void createTeam_validRequest_returnsCreated() throws Exception {
        CreateTeamRequestDto dto = TestDataFactory.createSimpleCreateTeamRequestDto();
        BudgetResponseDto budget = TestDataFactory.createBudgetResponseDto(TestDataFactory.DEFAULT_BUDGET_ID, TestDataFactory.DEFAULT_TEAM_ID, dto.getInitialBudgetAmount());
        when(financeServiceClient.create(any())).thenReturn(ApiResponseDto.ok("Budget created", budget));

        mockMvc.perform(post("/teams")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.message").value("Team created"))
                .andExpect(jsonPath("$.data.name").value(TestDataFactory.DEFAULT_TEAM_NAME));
    }

    @Test
    void updateTeam_existingTeam_returnsUpdated() throws Exception {
        createTeam();

        UpdateTeamRequestDto updateDto = TestDataFactory.createUpdateTeamRequestDto("Updated Team", BigDecimal.valueOf(3000000));

        mockMvc.perform(put("/teams/{teamId}", TestDataFactory.DEFAULT_TEAM_ID)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateDto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Team updated"));
    }

    @Test
    void findTeamById_existingTeam_returnsTeam() throws Exception {
        createTeam();

        mockMvc.perform(get("/teams/{teamId}", TestDataFactory.DEFAULT_TEAM_ID))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Team retrieved"));
    }

    @Test
    void findAllTeams_returnsList() throws Exception {
        createTeam();

        mockMvc.perform(get("/teams"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Teams retrieved"));
    }

    @Test
    void findAvailableTeams_returnsList() throws Exception {
        createTeam();

        mockMvc.perform(get("/teams/available"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Available teams retrieved"));
    }

    @Test
    void assignManager_validRequest_returnsNoContent() throws Exception {
        createTeam();

        UserResponseDto managerDto = TestDataFactory.createUserResponseDto(TestDataFactory.DEFAULT_MANAGER_ID);
        when(userServiceClient.getUserById(anyLong())).thenReturn(ApiResponseDto.ok("Manager found", managerDto));

        mockMvc.perform(post("/teams/{teamId}/manager/{managerId}", TestDataFactory.DEFAULT_TEAM_ID, TestDataFactory.DEFAULT_MANAGER_ID))
                .andExpect(status().isNoContent());
    }

    @Test
    void assignPlayer_validRequest_returnsNoContent() throws Exception {
        createTeam();

        PlayerResponseDto playerDto = TestDataFactory.createPlayerResponseDto(TestDataFactory.DEFAULT_PLAYER_ID);
        when(playerServiceClient.getPlayerById(anyLong())).thenReturn(ApiResponseDto.ok("Player found", playerDto));

        mockMvc.perform(post("/teams/{teamId}/players/{playerId}", TestDataFactory.DEFAULT_TEAM_ID, TestDataFactory.DEFAULT_PLAYER_ID))
                .andExpect(status().isNoContent());
    }

    @Test
    void removeManager_existingManager_returnsNoContent() throws Exception {
        createTeam();

        mockMvc.perform(delete("/teams/{teamId}/manager", TestDataFactory.DEFAULT_TEAM_ID))
                .andExpect(status().isNoContent());
    }

    @Test
    void deleteTeam_existingTeam_returnsNoContent() throws Exception {
        createTeam();

        mockMvc.perform(delete("/teams/{teamId}", TestDataFactory.DEFAULT_TEAM_ID))
                .andExpect(status().isNoContent());
    }

    private void createTeam() throws Exception {
        CreateTeamRequestDto dto = TestDataFactory.createSimpleCreateTeamRequestDto();
        BudgetResponseDto budget = TestDataFactory.createBudgetResponseDto(TestDataFactory.DEFAULT_BUDGET_ID, TestDataFactory.DEFAULT_TEAM_ID, dto.getInitialBudgetAmount());
        when(financeServiceClient.create(any())).thenReturn(ApiResponseDto.ok("Budget created", budget));
        mockMvc.perform(post("/teams")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isCreated());
    }
}