package cz.fi.muni.pa165.finance.service;

import cz.fi.muni.pa165.exceptions.ResourceNotFoundException;
import cz.fi.muni.pa165.finance.data.model.Transaction;
import cz.fi.muni.pa165.finance.data.repository.TransactionRepository;
import cz.fi.muni.pa165.finance.util.TransactionTestDataFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TransactionServiceImplTest {

    private final Long nonExistentId = 999L;
    @Mock
    private TransactionRepository transactionRepository;
    @InjectMocks
    private TransactionServiceImpl transactionService;
    private Transaction transaction;

    @BeforeEach
    void setUp() {
        transaction = TransactionTestDataFactory.createTransaction();
    }

    @Test
    void create_validTransaction_transactionCreated() {
        when(transactionRepository.save(any(Transaction.class))).thenReturn(transaction);

        Transaction created = transactionService.create(transaction);

        assertThat(created).isNotNull();
        verify(transactionRepository).save(transaction);
    }

    @Test
    void create_validTransaction_assignsId() {
        Transaction toSave = TransactionTestDataFactory.createTransaction();
        toSave.setId(null);

        Transaction saved = TransactionTestDataFactory.createTransaction();
        saved.setId(1L);

        when(transactionRepository.save(any(Transaction.class))).thenReturn(saved);

        Transaction created = transactionService.create(toSave);

        assertThat(created.getId()).isNotNull();
        assertThat(created.getId()).isEqualTo(1L);
        verify(transactionRepository).save(toSave);
    }

    @Test
    void findById_existingTransaction_returnsTransaction() {
        when(transactionRepository.findById(transaction.getId())).thenReturn(Optional.of(transaction));

        Transaction found = transactionService.findById(transaction.getId());

        assertThat(found).isEqualTo(transaction);
    }

    @Test
    void findById_nonExistentTransaction_throwsException() {
        when(transactionRepository.findById(nonExistentId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> transactionService.findById(nonExistentId))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Transaction with ID " + nonExistentId + " not found");
    }

    @Test
    void findAll_returnsAllTransactions() {
        List<Transaction> transactions = List.of(transaction);
        when(transactionRepository.findAll()).thenReturn(transactions);

        List<Transaction> all = transactionService.findAll();

        assertThat(all).containsExactlyElementsOf(transactions);
    }

    @Test
    void delete_existingTransaction_removesTransaction() {
        when(transactionRepository.findById(transaction.getId())).thenReturn(Optional.of(transaction));

        transactionService.delete(transaction.getId());

        verify(transactionRepository).deleteById(transaction.getId());
    }

    @Test
    void delete_nonExistentTransaction_throwsException() {
        when(transactionRepository.findById(nonExistentId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> transactionService.delete(nonExistentId))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Transaction with ID " + nonExistentId + " not found");
    }
}
