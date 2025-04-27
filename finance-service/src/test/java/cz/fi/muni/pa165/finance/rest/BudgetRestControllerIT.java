package cz.fi.muni.pa165.finance.rest;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import cz.fi.muni.pa165.api.commonDto.ApiResponseDto;
import cz.fi.muni.pa165.api.financeService.BudgetRequestDto;
import cz.fi.muni.pa165.api.financeService.BudgetResponseDto;
import cz.fi.muni.pa165.api.financeService.UpdateBudgetRequestDto;
import cz.fi.muni.pa165.finance.data.repository.BudgetRepository;
import cz.fi.muni.pa165.finance.util.BudgetTestDataFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class BudgetRestControllerIT {

    private final MockMvc mockMvc;
    private final ObjectMapper objectMapper;
    private BudgetRequestDto budgetRequestDto;

    @Autowired
    public BudgetRestControllerIT(MockMvc mockMvc, ObjectMapper objectMapper, BudgetRepository budgetRepository) {
        this.mockMvc = mockMvc;
        this.objectMapper = objectMapper;
    }

    @BeforeEach
    void setUp() {
        this.budgetRequestDto = BudgetTestDataFactory.createBudgetRequestDto();
    }

    @Test
    void create_validRequest_persistsBudgetAndReturnsCreated() throws Exception {
        String json = objectMapper.writeValueAsString(budgetRequestDto);

        mockMvc.perform(post("/budgets")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.teamId").value(budgetRequestDto.getTeamId()));
    }

    @Test
    void create_invalidRequest_returnsBadRequest() throws Exception {
        BudgetRequestDto invalid = new BudgetRequestDto();
        String json = objectMapper.writeValueAsString(invalid);

        mockMvc.perform(post("/budgets")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors").isArray());
    }

    @Test
    void getAll_returnsBudgets() throws Exception {
        String json = objectMapper.writeValueAsString(budgetRequestDto);
        mockMvc.perform(post("/budgets")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isCreated());

        mockMvc.perform(get("/budgets"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data").isArray());
    }

    @Test
    void getById_existingBudget_returnsBudget() throws Exception {
        String json = objectMapper.writeValueAsString(budgetRequestDto);

        String response = mockMvc.perform(post("/budgets")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();

        ApiResponseDto<BudgetResponseDto> created = objectMapper.readValue(response, new TypeReference<>() {
        });
        Long budgetId = created.getData().getBudgetId();

        mockMvc.perform(get("/budgets/{budgetId}", budgetId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.budgetId").value(budgetId));
    }

    @Test
    void getById_nonExistingBudget_returnsNotFound() throws Exception {
        mockMvc.perform(get("/budgets/{budgetId}", 9999L))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Budget with ID 9999 not found."));
    }

    @Test
    void delete_existingBudget_returnsNoContent() throws Exception {
        String json = objectMapper.writeValueAsString(budgetRequestDto);

        String response = mockMvc.perform(post("/budgets")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();

        ApiResponseDto<BudgetResponseDto> created = objectMapper.readValue(response, new TypeReference<>() {
        });
        Long budgetId = created.getData().getBudgetId();

        mockMvc.perform(delete("/budgets/{budgetId}", budgetId))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/budgets/{budgetId}", budgetId))
                .andExpect(status().isNotFound());
    }

    @Test
    void delete_nonExistingBudget_returnsNotFound() throws Exception {
        mockMvc.perform(delete("/budgets/{budgetId}", 9999L))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Budget with ID 9999 not found."));
    }

    @Test
    void update_existingBudget_returnsUpdatedBudget() throws Exception {
        String createJson = objectMapper.writeValueAsString(budgetRequestDto);

        String response = mockMvc.perform(post("/budgets")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createJson))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();

        ApiResponseDto<BudgetResponseDto> created = objectMapper.readValue(response, new TypeReference<>() {
        });
        Long budgetId = created.getData().getBudgetId();

        UpdateBudgetRequestDto updateDto = BudgetTestDataFactory.createUpdateBudgetRequestDto();
        String updateJson = objectMapper.writeValueAsString(updateDto);

        mockMvc.perform(put("/budgets/{budgetId}", budgetId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(updateJson))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.amount").value(updateDto.getAmount()));
    }
}