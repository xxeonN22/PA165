package cz.fi.muni.pa165.finance.service;

import cz.fi.muni.pa165.exceptions.ResourceNotFoundException;
import cz.fi.muni.pa165.finance.data.model.Transaction;
import cz.fi.muni.pa165.finance.data.repository.TransactionRepository;
import cz.fi.muni.pa165.finance.util.TransactionTestDataFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.AssertionsForClassTypes.assertThatThrownBy;

class TransactionServiceImplTest {

    private TransactionServiceImpl transactionService;
    private TransactionRepository transactionRepository;

    @BeforeEach
    void setUp() {
        transactionRepository = new TransactionRepository();
        transactionService = new TransactionServiceImpl(transactionRepository);
    }

    @Test
    void create_validTransaction_transactionCreated() {
        Transaction tx = TransactionTestDataFactory.createTransaction();
        tx.setId(null);

        Transaction created = transactionService.create(tx);

        assertThat(created.getId()).isNotNull();
        assertThat(transactionRepository.findById(created.getId())).isPresent();
        assertThat(transactionRepository.findAll()).contains(created);
    }

    @Test
    void findById_existingTransaction_returnsTransaction() {
        Transaction tx = TransactionTestDataFactory.createTransaction();
        transactionRepository.save(tx);

        Transaction found = transactionService.findById(tx.getId());

        assertThat(found).isEqualTo(tx);
    }

    @Test
    void findById_nonExistentTransaction_throwsException() {
        UUID nonExistentId = UUID.randomUUID();

        assertThatThrownBy(() -> transactionService.findById(nonExistentId))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Transaction with ID " + nonExistentId + " not found");
    }

    @Test
    void findAll_returnsAllTransactions() {
        Transaction tx1 = TransactionTestDataFactory.createTransaction();
        Transaction tx2 = TransactionTestDataFactory.createTransaction();
        tx2.setId(UUID.randomUUID());
        tx2.setAmount(123000f);
        tx2.setTimestamp(Instant.now().minus(1, ChronoUnit.DAYS));

        transactionRepository.save(tx1);
        transactionRepository.save(tx2);

        List<Transaction> all = transactionService.findAll();

        assertThat(all).containsExactlyInAnyOrder(tx1, tx2);
    }

    @Test
    void delete_existingTransaction_removesTransaction() {
        Transaction tx = TransactionTestDataFactory.createTransaction();
        transactionRepository.save(tx);

        transactionService.delete(tx.getId());

        assertThat(transactionRepository.findById(tx.getId())).isEmpty();
    }

    @Test
    void delete_nonExistentTransaction_throwsException() {
        UUID nonExistentId = UUID.randomUUID();

        assertThatThrownBy(() -> transactionService.delete(nonExistentId))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Transaction with ID " + nonExistentId + " not found");
    }
}