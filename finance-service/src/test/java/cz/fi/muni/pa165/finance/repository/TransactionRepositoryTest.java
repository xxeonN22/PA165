package cz.fi.muni.pa165.finance.repository;

import cz.fi.muni.pa165.finance.data.model.Transaction;
import cz.fi.muni.pa165.data.enums.TransferType;
import cz.fi.muni.pa165.finance.data.repository.TransactionRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.dao.DataIntegrityViolationException;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;

@DataJpaTest
class TransactionRepositoryTest {

    @Autowired
    private TransactionRepository transactionRepository;

    @Test
    void findById_existingId_returnsTransaction() {
        Transaction transaction = Transaction.builder()
                .fromTeamId(100L)
                .toTeamId(200L)
                .playerId(300L)
                .amount(BigDecimal.valueOf(50000))
                .transferType(TransferType.TEAM_TRANSFER)
                .build();
        Transaction saved = transactionRepository.save(transaction);

        Optional<Transaction> found = transactionRepository.findById(saved.getId());

        assertThat(found).isPresent();
        assertThat(found.get()).isEqualTo(saved);
    }

    @Test
    void findById_nonExistingId_returnsEmpty() {
        Optional<Transaction> found = transactionRepository.findById(99999L);

        assertThat(found).isEmpty();
    }

    @Test
    void findAll_returnsTransactionsList() {
        transactionRepository.save(Transaction.builder()
                .fromTeamId(101L)
                .toTeamId(201L)
                .playerId(301L)
                .amount(BigDecimal.valueOf(100000))
                .transferType(TransferType.TRANSFER_OUT)
                .build());

        transactionRepository.save(Transaction.builder()
                .fromTeamId(102L)
                .toTeamId(202L)
                .playerId(302L)
                .amount(BigDecimal.valueOf(200000))
                .transferType(TransferType.TRANSFER_IN)
                .build());

        List<Transaction> transactions = transactionRepository.findAll();

        assertThat(transactions).hasSize(2);
    }

    @Test
    void delete_existingId_removesTransaction() {
        Transaction transaction = Transaction.builder()
                .fromTeamId(103L)
                .toTeamId(203L)
                .playerId(303L)
                .amount(BigDecimal.valueOf(300000))
                .transferType(TransferType.TRANSFER_OUT)
                .build();
        Transaction saved = transactionRepository.save(transaction);

        transactionRepository.deleteById(saved.getId());

        Optional<Transaction> found = transactionRepository.findById(saved.getId());
        assertThat(found).isEmpty();
    }

    @Test
    void delete_nonExistingId_doesNotThrow() {
        assertThatCode(() -> transactionRepository.deleteById(99999L))
                .doesNotThrowAnyException();
    }

    @Test
    void save_transactionWithoutFromTeamId_throwsException() {
        Transaction invalidTransaction = Transaction.builder()
                .toTeamId(200L)
                .playerId(300L)
                .amount(BigDecimal.valueOf(10000))
                .transferType(TransferType.TRANSFER_IN)
                .build();

        assertThatThrownBy(() -> transactionRepository.saveAndFlush(invalidTransaction))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void save_transactionWithoutAmount_throwsException() {
        Transaction invalidTransaction = Transaction.builder()
                .fromTeamId(100L)
                .toTeamId(200L)
                .playerId(300L)
                .transferType(TransferType.TRANSFER_OUT)
                .build();

        assertThatThrownBy(() -> transactionRepository.saveAndFlush(invalidTransaction))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void save_transactionWithoutTransferType_throwsException() {
        Transaction invalidTransaction = Transaction.builder()
                .fromTeamId(100L)
                .toTeamId(200L)
                .playerId(300L)
                .amount(BigDecimal.valueOf(15000))
                .build();

        assertThatThrownBy(() -> transactionRepository.saveAndFlush(invalidTransaction))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void findByFromTeamId_existingFromTeamId_returnsTransactions() {
        Transaction tx1 = Transaction.builder()
                .fromTeamId(400L)
                .toTeamId(500L)
                .playerId(600L)
                .amount(BigDecimal.valueOf(10000))
                .transferType(TransferType.TRANSFER_OUT)
                .build();
        Transaction tx2 = Transaction.builder()
                .fromTeamId(400L)
                .toTeamId(501L)
                .playerId(601L)
                .amount(BigDecimal.valueOf(15000))
                .transferType(TransferType.TRANSFER_IN)
                .build();

        transactionRepository.save(tx1);
        transactionRepository.save(tx2);

        List<Transaction> found = transactionRepository.findByFromTeamId(400L);

        assertThat(found).hasSize(2);
    }

    @Test
    void findByFromTeamId_nonExistingFromTeamId_returnsEmpty() {
        List<Transaction> found = transactionRepository.findByFromTeamId(99999L);

        assertThat(found).isEmpty();
    }

    @Test
    void findByToTeamId_existingToTeamId_returnsTransactions() {
        Transaction tx1 = Transaction.builder()
                .fromTeamId(700L)
                .toTeamId(800L)
                .playerId(900L)
                .amount(BigDecimal.valueOf(20000))
                .transferType(TransferType.TEAM_TRANSFER)
                .build();
        Transaction tx2 = Transaction.builder()
                .fromTeamId(701L)
                .toTeamId(800L)
                .playerId(901L)
                .amount(BigDecimal.valueOf(25000))
                .transferType(TransferType.TRANSFER_IN)
                .build();

        transactionRepository.save(tx1);
        transactionRepository.save(tx2);

        List<Transaction> found = transactionRepository.findByToTeamId(800L);

        assertThat(found).hasSize(2);
    }

    @Test
    void findByToTeamId_nonExistingToTeamId_returnsEmpty() {
        List<Transaction> found = transactionRepository.findByToTeamId(88888L);

        assertThat(found).isEmpty();
    }


}