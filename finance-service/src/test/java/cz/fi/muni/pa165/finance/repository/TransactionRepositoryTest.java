package cz.fi.muni.pa165.finance.data.repository;

import cz.fi.muni.pa165.data.enums.TransferType;
import cz.fi.muni.pa165.finance.data.model.Transaction;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Clock;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@ExtendWith(MockitoExtension.class)
class TransactionRepositoryTest {

    private TransactionRepository repository;

    private Transaction transaction;

    @BeforeEach
    void setUp() {
        repository = new TransactionRepository();
        transaction = Transaction.builder()
                .id(UUID.randomUUID())
                .fromTeamId(UUID.randomUUID())
                .toTeamId(UUID.randomUUID())
                .playerId(UUID.randomUUID())
                .amount(300_000f)
                .transferType(TransferType.TRANSFER_IN)
                .timestamp(Instant.now(Clock.systemUTC()))
                .build();
        repository.save(transaction);
    }

    @Test
    void findById_existingId_returnsTransaction() {
        Optional<Transaction> found = repository.findById(transaction.getId());

        assertThat(found).isPresent();
        assertThat(found.get().getAmount()).isEqualTo(300_000f);
    }

    @Test
    void findById_nonExistingId_returnsEmpty() {
        Optional<Transaction> found = repository.findById(UUID.randomUUID());

        assertThat(found).isEmpty();
    }

    @Test
    void findAll_returnsListWithOneTransaction() {
        List<Transaction> all = repository.findAll();

        assertThat(all).hasSize(1);
    }

    @Test
    void delete_existingId_removesTransaction() {
        repository.delete(transaction.getId());

        assertThat(repository.findById(transaction.getId())).isEmpty();
    }
}