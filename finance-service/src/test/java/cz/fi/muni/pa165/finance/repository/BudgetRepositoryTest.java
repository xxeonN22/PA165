package cz.fi.muni.pa165.finance.data.repository;

import cz.fi.muni.pa165.finance.data.model.Budget;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@ExtendWith(MockitoExtension.class)
class BudgetRepositoryTest {

    private BudgetRepository repository;

    private UUID teamId;
    private Budget budget;

    @BeforeEach
    void setUp() {
        repository = new BudgetRepository();
        teamId = UUID.randomUUID();
        budget = Budget.builder()
                .id(UUID.randomUUID())
                .teamId(teamId)
                .amount(500000f)
                .build();
        repository.save(budget);
    }

    @Test
    void findByTeamId_existingTeamId_returnsBudget() {
        Optional<Budget> found = repository.findByTeamId(teamId);

        assertThat(found).isPresent();
        assertThat(found.get().getAmount()).isEqualTo(500000f);
    }

    @Test
    void findByTeamId_nonExistingTeamId_returnsEmpty() {
        Optional<Budget> found = repository.findByTeamId(UUID.randomUUID());

        assertThat(found).isEmpty();
    }

    @Test
    void findById_existingId_returnsBudget() {
        Optional<Budget> found = repository.findById(budget.getId());

        assertThat(found).isPresent();
        assertThat(found.get()).isEqualTo(budget);
    }

    @Test
    void findById_nonExistingId_returnsEmpty() {
        Optional<Budget> found = repository.findById(UUID.randomUUID());

        assertThat(found).isEmpty();
    }

    @Test
    void findAll_returnsListWithOneBudget() {
        List<Budget> all = repository.findAll();

        assertThat(all).hasSize(1);
    }

    @Test
    void delete_existingId_removesBudget() {
        repository.delete(budget.getId());

        assertThat(repository.findById(budget.getId())).isEmpty();
    }
}