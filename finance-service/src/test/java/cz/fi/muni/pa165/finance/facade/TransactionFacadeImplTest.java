package cz.fi.muni.pa165.finance.facade;

import cz.fi.muni.pa165.api.financeService.TransactionDto;
import cz.fi.muni.pa165.finance.api.dto.TransactionRequestDto;
import cz.fi.muni.pa165.finance.data.model.Transaction;
import cz.fi.muni.pa165.finance.mappers.TransactionMapper;
import cz.fi.muni.pa165.finance.service.TransactionService;
import cz.fi.muni.pa165.finance.util.TransactionTestDataFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

class TransactionFacadeImplTest {

    private TransactionService transactionService;
    private TransactionMapper transactionMapper;
    private TransactionFacadeImpl transactionFacade;

    @BeforeEach
    void setUp() {
        this.transactionService = mock(TransactionService.class);
        this.transactionMapper = mock(TransactionMapper.class);
        this.transactionFacade = new TransactionFacadeImpl(transactionService, transactionMapper);
    }

    @Test
    void create_validRequest_transactionCreated() {
        TransactionRequestDto requestDto = TransactionTestDataFactory.createTransactionRequestDto();
        Transaction transactionEntity = TransactionTestDataFactory.createTransaction();
        TransactionDto responseDto = TransactionTestDataFactory.createTransactionDto();

        when(transactionMapper.toEntity(requestDto)).thenReturn(transactionEntity);
        when(transactionService.create(transactionEntity)).thenReturn(transactionEntity);
        when(transactionMapper.toDto(transactionEntity)).thenReturn(responseDto);

        TransactionDto result = transactionFacade.create(requestDto);

        assertThat(result).isEqualTo(responseDto);
        verify(transactionService).create(transactionEntity);
    }

    @Test
    void findById_existingId_returnsTransaction() {
        UUID id = UUID.randomUUID();
        Transaction transaction = TransactionTestDataFactory.createTransaction();
        TransactionDto dto = TransactionTestDataFactory.createTransactionDto();

        when(transactionService.findById(id)).thenReturn(transaction);
        when(transactionMapper.toDto(transaction)).thenReturn(dto);

        TransactionDto result = transactionFacade.findById(id);

        assertThat(result).isEqualTo(dto);
    }

    @Test
    void findAll_existingTransactions_returnsList() {
        List<Transaction> transactions = List.of(TransactionTestDataFactory.createTransaction());
        List<TransactionDto> dtos = List.of(TransactionTestDataFactory.createTransactionDto());

        when(transactionService.findAll()).thenReturn(transactions);
        when(transactionMapper.toDto(transactions.get(0))).thenReturn(dtos.get(0));

        List<TransactionDto> result = transactionFacade.findAll();

        assertThat(result).isEqualTo(dtos);
    }

    @Test
    void delete_existingId_transactionDeleted() {
        UUID id = UUID.randomUUID();

        transactionFacade.delete(id);

        verify(transactionService).delete(id);
    }
}