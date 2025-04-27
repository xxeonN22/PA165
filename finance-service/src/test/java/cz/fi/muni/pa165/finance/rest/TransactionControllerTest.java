package cz.fi.muni.pa165.finance.rest;

import cz.fi.muni.pa165.api.commonDto.ApiResponseDto;
import cz.fi.muni.pa165.api.financeService.TransactionDto;
import cz.fi.muni.pa165.exceptions.ResourceNotFoundException;
import cz.fi.muni.pa165.finance.api.dto.TransactionRequestDto;
import cz.fi.muni.pa165.finance.facade.TransactionFacade;
import cz.fi.muni.pa165.finance.util.TransactionTestDataFactory;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TransactionControllerTest {

    @Mock
    private TransactionFacade transactionFacade;

    @InjectMocks
    private TransactionController transactionController;

    private final Long transactionId = TransactionTestDataFactory.DEFAULT_TRANSACTION_ID;

    @Test
    void create_validTransaction_returnsCreatedTransaction() {
        TransactionRequestDto request = TransactionTestDataFactory.createTransactionRequestDto();
        TransactionDto expected = TransactionTestDataFactory.createTransactionDto();

        when(transactionFacade.create(request)).thenReturn(expected);

        ResponseEntity<ApiResponseDto<TransactionDto>> response = transactionController.create(request);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getData()).isEqualTo(expected);

        verify(transactionFacade).create(request);
    }

    @Test
    void create_invalidTransaction_throwsIllegalArgumentException() {
        TransactionRequestDto invalidRequest = TransactionTestDataFactory.createInvalidTransactionRequestDto();

        when(transactionFacade.create(invalidRequest))
                .thenThrow(new IllegalArgumentException("Invalid transaction data"));

        assertThatThrownBy(() -> transactionController.create(invalidRequest))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Invalid transaction data");

        verify(transactionFacade).create(invalidRequest);
    }

    @Test
    void delete_existingTransaction_deletesSuccessfully() {
        doNothing().when(transactionFacade).delete(transactionId);

        ResponseEntity<Void> response = transactionController.delete(transactionId);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NO_CONTENT);
        assertThat(response.getBody()).isNull();

        verify(transactionFacade).delete(transactionId);
    }

    @Test
    void delete_nonExistingTransaction_throwsResourceNotFoundException() {
        doThrow(new ResourceNotFoundException("Transaction not found"))
                .when(transactionFacade).delete(transactionId);

        assertThatThrownBy(() -> transactionController.delete(transactionId))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Transaction not found");

        verify(transactionFacade).delete(transactionId);
    }

    @Test
    void getById_existingTransaction_returnsTransaction() {
        TransactionDto expected = TransactionTestDataFactory.createTransactionDto();

        when(transactionFacade.findById(transactionId)).thenReturn(expected);

        ResponseEntity<ApiResponseDto<TransactionDto>> response = transactionController.getById(transactionId);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getData()).isEqualTo(expected);

        verify(transactionFacade).findById(transactionId);
    }

    @Test
    void getById_nonExistingTransaction_throwsResourceNotFoundException() {
        when(transactionFacade.findById(transactionId))
                .thenThrow(new ResourceNotFoundException("Transaction not found"));

        assertThatThrownBy(() -> transactionController.getById(transactionId))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Transaction not found");

        verify(transactionFacade).findById(transactionId);
    }

    @Test
    void getAll_returnsAllTransactions() {
        List<TransactionDto> expectedList = List.of(TransactionTestDataFactory.createTransactionDto());

        when(transactionFacade.findAll()).thenReturn(expectedList);

        ResponseEntity<ApiResponseDto<List<TransactionDto>>> response = transactionController.getAll();

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getData()).isEqualTo(expectedList);

        verify(transactionFacade).findAll();
    }
}