package cz.fi.muni.pa165.finance.rest;

import com.fasterxml.jackson.databind.ObjectMapper;
import cz.fi.muni.pa165.api.financeService.TransferFundsDto;
import cz.fi.muni.pa165.finance.api.dto.BudgetRequestDto;
import cz.fi.muni.pa165.finance.api.dto.BudgetResponseDto;
import cz.fi.muni.pa165.finance.api.dto.UpdateBudgetRequestDto;
import cz.fi.muni.pa165.finance.facade.BudgetFacade;
import cz.fi.muni.pa165.finance.util.BudgetTestDataFactory;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(BudgetController.class)
@AutoConfigureMockMvc(addFilters = false)
class BudgetControllerWebMvcTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private BudgetFacade budgetFacade;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void create_validRequest_returnsCreated() throws Exception {
        BudgetRequestDto requestDto = BudgetTestDataFactory.createBudgetRequestDto();
        BudgetResponseDto responseDto = BudgetTestDataFactory.createBudgetResponseDto();

        when(budgetFacade.create(any())).thenReturn(responseDto);

        mockMvc.perform(post("/budgets")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestDto)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.budgetId").value(responseDto.getBudgetId().toString()))
                .andExpect(jsonPath("$.data.teamId").value(responseDto.getTeamId().toString()))
                .andExpect(jsonPath("$.data.amount").value(responseDto.getAmount()));
    }

    @Test
    void update_validRequest_returnsOk() throws Exception {
        UUID id = BudgetTestDataFactory.DEFAULT_BUDGET_ID;
        UpdateBudgetRequestDto updateDto = BudgetTestDataFactory.createUpdateBudgetRequestDto();
        BudgetResponseDto responseDto = BudgetTestDataFactory.createBudgetResponseDto();

        when(budgetFacade.update(eq(id), any())).thenReturn(responseDto);

        mockMvc.perform(put("/budgets/" + id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateDto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.amount").value(responseDto.getAmount()));
    }

    @Test
    void delete_existingId_returnsNoContent() throws Exception {
        UUID id = BudgetTestDataFactory.DEFAULT_BUDGET_ID;

        mockMvc.perform(delete("/budgets/" + id))
                .andExpect(status().isNoContent());

        verify(budgetFacade).delete(id);
    }

    @Test
    void getById_existingId_returnsBudget() throws Exception {
        UUID id = BudgetTestDataFactory.DEFAULT_BUDGET_ID;
        BudgetResponseDto responseDto = BudgetTestDataFactory.createBudgetResponseDto();

        when(budgetFacade.findById(id)).thenReturn(responseDto);

        mockMvc.perform(get("/budgets/" + id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.budgetId").value(id.toString()));
    }

    @Test
    void getByTeamId_existingTeam_returnsBudget() throws Exception {
        UUID teamId = BudgetTestDataFactory.DEFAULT_TEAM_ID;
        BudgetResponseDto responseDto = BudgetTestDataFactory.createBudgetResponseDto();

        when(budgetFacade.findByTeamId(teamId)).thenReturn(responseDto);

        mockMvc.perform(get("/budgets/team/" + teamId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.teamId").value(teamId.toString()));
    }

    @Test
    void getAll_returnsBudgetsList() throws Exception {
        BudgetResponseDto dto = BudgetTestDataFactory.createBudgetResponseDto();
        when(budgetFacade.findAll()).thenReturn(List.of(dto));

        mockMvc.perform(get("/budgets"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].budgetId").value(dto.getBudgetId().toString()));
    }

    @Test
    void deduct_validRequest_returnsUpdatedBudget() throws Exception {
        UUID teamId = BudgetTestDataFactory.DEFAULT_TEAM_ID;
        UpdateBudgetRequestDto dto = BudgetTestDataFactory.createUpdateBudgetRequestDto();
        BudgetResponseDto responseDto = BudgetTestDataFactory.createBudgetResponseDto();

        when(budgetFacade.deduct(eq(teamId), any())).thenReturn(responseDto);

        mockMvc.perform(post("/budgets/" + teamId + "/deduct")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.teamId").value(responseDto.getTeamId().toString()));
    }

    @Test
    void add_validRequest_returnsUpdatedBudget() throws Exception {
        UUID teamId = BudgetTestDataFactory.DEFAULT_TEAM_ID;
        UpdateBudgetRequestDto dto = BudgetTestDataFactory.createUpdateBudgetRequestDto();
        BudgetResponseDto responseDto = BudgetTestDataFactory.createBudgetResponseDto();

        when(budgetFacade.add(eq(teamId), any())).thenReturn(responseDto);

        mockMvc.perform(post("/budgets/" + teamId + "/add")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.amount").value(responseDto.getAmount()));
    }

    @Test
    void transferFunds_validRequest_returnsNoContent() throws Exception {
        TransferFundsDto dto = BudgetTestDataFactory.createTransferFundsDto();

        mockMvc.perform(post("/budgets/transfer")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isNoContent());

        verify(budgetFacade).transferFunds(refEq(dto));
    }
}