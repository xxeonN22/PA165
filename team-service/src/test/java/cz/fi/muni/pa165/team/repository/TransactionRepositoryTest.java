package cz.fi.muni.pa165.team.repository;

import cz.fi.muni.pa165.team.data.model.Transaction;
import cz.fi.muni.pa165.team.data.repository.TransactionRepository;
import cz.fi.muni.pa165.team.util.TestDataFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class TransactionRepositoryTest {

    private final UUID transactionId = TestDataFactory.TRANSACTION_ID;
    private final UUID playerId = TestDataFactory.PLAYER_ID;
    private final UUID fromTeamId = TestDataFactory.TEAM_ID_1;
    private final UUID toTeamId = TestDataFactory.TEAM_ID_2;
    private TransactionRepository repository;

    @BeforeEach
    void setUp() {
        repository = new TransactionRepository();

        Transaction transaction = TestDataFactory.createTransactionEntity();
        repository.save(transaction);
    }

    @Test
    void findById_existingTransaction_returnsTransaction() {
        Optional<Transaction> found = repository.findById(transactionId);

        assertThat(found).isPresent();
        assertThat(found.get().getAmount()).isEqualTo(500_000f);
    }

    @Test
    void findById_notExisting_returnsEmpty() {
        Optional<Transaction> found = repository.findById(UUID.randomUUID());

        assertThat(found).isEmpty();
    }

    @Test
    void findAll_returnsListWithOneTransaction() {
        List<Transaction> all = repository.findAll();

        assertThat(all).hasSize(1);
    }

    @Test
    void save_newTransaction_canBeRetrieved() {
        UUID newId = UUID.randomUUID();
        Transaction newTransaction = TestDataFactory.createTransactionEntity();
        newTransaction.setId(newId);
        newTransaction.setAmount(750_000f);

        repository.save(newTransaction);

        Optional<Transaction> found = repository.findById(newId);

        assertThat(found).isPresent();
        assertThat(found.get().getAmount()).isEqualTo(750_000f);
    }

    @Test
    void delete_existingTransaction_removedSuccessfully() {
        repository.delete(transactionId);

        Optional<Transaction> found = repository.findById(transactionId);

        assertThat(found).isEmpty();
    }

    @Test
    void findByPlayerId_existingPlayer_returnsTransactionList() {
        List<Transaction> found = repository.findByPlayerId(playerId);

        assertThat(found).hasSize(1);
        assertThat(found.get(0).getId()).isEqualTo(transactionId);
    }

    @Test
    void findByPlayerId_notExisting_returnsEmptyList() {
        List<Transaction> found = repository.findByPlayerId(UUID.randomUUID());

        assertThat(found).isEmpty();
    }

    @Test
    void findByTeam_existingFromTeam_returnsTransactionList() {
        List<Transaction> found = repository.findByTeam(fromTeamId);

        assertThat(found).hasSize(1);
        assertThat(found.get(0).getId()).isEqualTo(transactionId);
    }

    @Test
    void findByTeam_existingToTeam_returnsTransactionList() {
        List<Transaction> found = repository.findByTeam(toTeamId);

        assertThat(found).hasSize(1);
        assertThat(found.get(0).getId()).isEqualTo(transactionId);
    }

    @Test
    void findByTeam_teamNotInvolved_returnsEmptyList() {
        UUID unrelatedTeamId = UUID.randomUUID();

        List<Transaction> found = repository.findByTeam(unrelatedTeamId);

        assertThat(found).isEmpty();
    }

    @Test
    void findByTeam_toTeamIsNull_ignoredGracefully() {
        UUID newId = UUID.randomUUID();
        Transaction transaction = TestDataFactory.createTransactionEntity();
        transaction.setId(newId);
        transaction.setToTeam(null);

        repository.save(transaction);

        List<Transaction> found = repository.findByTeam(fromTeamId);

        assertThat(found).hasSize(2);
    }
}
