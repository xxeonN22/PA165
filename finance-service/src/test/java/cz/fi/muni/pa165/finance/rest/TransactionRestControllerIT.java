package cz.fi.muni.pa165.finance.rest;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import cz.fi.muni.pa165.api.commonDto.ApiResponseDto;
import cz.fi.muni.pa165.api.financeService.TransactionDto;
import cz.fi.muni.pa165.finance.api.dto.TransactionRequestDto;
import cz.fi.muni.pa165.finance.data.repository.TransactionRepository;
import cz.fi.muni.pa165.finance.util.TransactionTestDataFactory;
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
class TransactionRestControllerIT {

    private final MockMvc mockMvc;
    private final ObjectMapper objectMapper;
    private TransactionRequestDto transactionRequestDto;

    @Autowired
    public TransactionRestControllerIT(MockMvc mockMvc, ObjectMapper objectMapper, TransactionRepository transactionRepository) {
        this.mockMvc = mockMvc;
        this.objectMapper = objectMapper;
    }

    @BeforeEach
    void setUp() {
        this.transactionRequestDto = TransactionTestDataFactory.createTransactionRequestDto();
    }

    @Test
    void create_validRequest_persistsTransactionAndReturnsCreated() throws Exception {
        String json = objectMapper.writeValueAsString(transactionRequestDto);

        mockMvc.perform(post("/transactions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.transferType").value(transactionRequestDto.getTransferType().toString()))
                .andExpect(jsonPath("$.data.amount").value(transactionRequestDto.getAmount().doubleValue()));
    }

    @Test
    void create_invalidRequest_returnsBadRequest() throws Exception {
        TransactionRequestDto invalid = new TransactionRequestDto();
        String json = objectMapper.writeValueAsString(invalid);

        mockMvc.perform(post("/transactions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors").isArray());
    }

    @Test
    void getAll_returnsTransactions() throws Exception {
        String json = objectMapper.writeValueAsString(transactionRequestDto);

        mockMvc.perform(post("/transactions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isCreated());

        mockMvc.perform(get("/transactions"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data").isArray());
    }

    @Test
    void getById_existingTransaction_returnsTransaction() throws Exception {
        String json = objectMapper.writeValueAsString(transactionRequestDto);

        String response = mockMvc.perform(post("/transactions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();

        ApiResponseDto<TransactionDto> created = objectMapper.readValue(response, new TypeReference<>() {
        });
        Long transactionId = created.getData().getId();

        mockMvc.perform(get("/transactions/{transactionId}", transactionId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.id").value(transactionId));
    }

    @Test
    void getById_nonExistingTransaction_returnsNotFound() throws Exception {
        mockMvc.perform(get("/transactions/{transactionId}", 9999L))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Transaction with ID 9999 not found."));
    }

    @Test
    void delete_existingTransaction_returnsNoContent() throws Exception {
        String json = objectMapper.writeValueAsString(transactionRequestDto);

        String response = mockMvc.perform(post("/transactions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();

        ApiResponseDto<TransactionDto> created = objectMapper.readValue(response, new TypeReference<>() {
        });
        Long transactionId = created.getData().getId();

        mockMvc.perform(delete("/transactions/{transactionId}", transactionId))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/transactions/{transactionId}", transactionId))
                .andExpect(status().isNotFound());
    }

    @Test
    void delete_nonExistingTransaction_returnsNotFound() throws Exception {
        mockMvc.perform(delete("/transactions/{transactionId}", 9999L))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Transaction with ID 9999 not found."));
    }
}