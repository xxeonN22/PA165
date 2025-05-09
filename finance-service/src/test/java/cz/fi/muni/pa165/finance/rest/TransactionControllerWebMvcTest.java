package cz.fi.muni.pa165.finance.rest;

import com.fasterxml.jackson.databind.ObjectMapper;
import cz.fi.muni.pa165.api.financeService.TransactionDto;
import cz.fi.muni.pa165.data.enums.TransactionType;
import cz.fi.muni.pa165.exceptions.ResourceNotFoundException;
import cz.fi.muni.pa165.finance.api.dto.TransactionRequestDto;
import cz.fi.muni.pa165.finance.facade.TransactionFacade;
import cz.fi.muni.pa165.finance.util.ObjectConverter;
import cz.fi.muni.pa165.finance.util.TransactionTestDataFactory;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(TransactionController.class)
@AutoConfigureMockMvc(addFilters = false)
class TransactionControllerWebMvcTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private TransactionFacade transactionFacade;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void create_validRequest_returnsCreated() throws Exception {
        TransactionRequestDto request = TransactionTestDataFactory.createTransactionRequestDto();
        TransactionDto response = TransactionTestDataFactory.createTransactionDto();

        when(transactionFacade.create(any(TransactionRequestDto.class))).thenReturn(response);

        mockMvc.perform(post("/transactions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(ObjectConverter.convertObjectToJson(request)))
                .andExpect(status().isCreated())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.data.id").value(response.getId().toString()))
                .andExpect(jsonPath("$.data.amount").value(response.getAmount()))
                .andExpect(jsonPath("$.data.transferType").value(response.getTransferType().name()));
    }

    @Test
    void create_missingAmount_returnsBadRequest() throws Exception {
        TransactionRequestDto invalidRequest = TransactionRequestDto.builder()
                .fromTeamId(1L)
                .toTeamId(2L)
                .transferType(TransactionType.TRANSFER_OUT)
                .build();

        mockMvc.perform(post("/transactions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidRequest)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void getById_existingId_returnsTransaction() throws Exception {
        Long id = TransactionTestDataFactory.DEFAULT_TRANSACTION_ID;
        TransactionDto response = TransactionTestDataFactory.createTransactionDto();

        when(transactionFacade.findById(id)).thenReturn(response);

        mockMvc.perform(get("/transactions/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.id").value(id.toString()))
                .andExpect(jsonPath("$.data.amount").value(response.getAmount()));
    }

    @Test
    void getById_nonExistingTransaction_returnsNotFound() throws Exception {
        Long nonExistingId = 999L;

        when(transactionFacade.findById(nonExistingId)).thenThrow(new ResourceNotFoundException("Transaction not found"));

        mockMvc.perform(get("/transactions/" + nonExistingId))
                .andExpect(status().isNotFound());
    }

    @Test
    void getAll_returnsAllTransactions() throws Exception {
        List<TransactionDto> list = List.of(TransactionTestDataFactory.createTransactionDto());

        when(transactionFacade.findAll()).thenReturn(list);

        mockMvc.perform(get("/transactions"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].id").value(list.get(0).getId().toString()))
                .andExpect(jsonPath("$.data[0].amount").value(list.get(0).getAmount()));
    }

    @Test
    void delete_existingId_returnsNoContent() throws Exception {
        Long id = TransactionTestDataFactory.DEFAULT_TRANSACTION_ID;

        mockMvc.perform(delete("/transactions/{id}", id))
                .andExpect(status().isNoContent());

        verify(transactionFacade).delete(id);
    }
}