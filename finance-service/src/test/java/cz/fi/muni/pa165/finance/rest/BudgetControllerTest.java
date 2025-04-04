package cz.fi.muni.pa165.finance.rest;

import cz.fi.muni.pa165.finance.api.dto.AddFundsDto;
import cz.fi.muni.pa165.finance.api.dto.DeductFundsDto;
import cz.fi.muni.pa165.finance.api.dto.TransferFundsDto;
import cz.fi.muni.pa165.finance.api.dto.UpdateBudgetDto;
import cz.fi.muni.pa165.finance.facade.BudgetFacade;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.UUID;

import static org.mockito.Mockito.mock;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(BudgetController.class)
class BudgetControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private BudgetFacade budgetFacade;

    @TestConfiguration
    static class MockConfig {
        @Bean
        BudgetFacade budgetFacade() {
            return mock(BudgetFacade.class);
        }
    }

    @Test
    void updateBudget_validRequest_returns200() throws Exception {
        UpdateBudgetDto dto = new UpdateBudgetDto();
        dto.setTeamId(UUID.randomUUID());
        dto.setNewBudget(BigDecimal.valueOf(50000));

        mockMvc.perform(put("/budgets/" + dto.getTeamId() + "/update")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isOk());
    }

    @Test
    void updateBudget_missingBudget_returns400() throws Exception {
        UpdateBudgetDto dto = new UpdateBudgetDto();
        dto.setTeamId(UUID.randomUUID());

        mockMvc.perform(put("/budgets/" + dto.getTeamId() + "/update")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void deductFunds_nullPlayerPrice_returns400() throws Exception {
        DeductFundsDto dto = new DeductFundsDto();
        dto.setTeamId(UUID.randomUUID());

        mockMvc.perform(post("/budgets/" + dto.getTeamId() + "/funds/deduct")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void addFunds_nullSaleAmount_returns400() throws Exception {
        AddFundsDto dto = new AddFundsDto();
        dto.setTeamId(UUID.randomUUID());

        mockMvc.perform(post("/budgets/" + dto.getTeamId() + "/funds/add")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void transferFunds_missingTargetId_returns400() throws Exception {
        TransferFundsDto dto = new TransferFundsDto();
        dto.setFromBudgetId(UUID.randomUUID());
        dto.setTransferAmount(BigDecimal.valueOf(12345));
        System.out.println(objectMapper.writeValueAsString(dto));
        mockMvc.perform(post("/budgets/funds/transfer")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isBadRequest());
    }
}
