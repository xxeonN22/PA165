package cz.fi.muni.pa165.finance.repository;

import cz.fi.muni.pa165.finance.data.model.Budget;
import cz.fi.muni.pa165.finance.data.repository.BudgetRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@ExtendWith(MockitoExtension.class)
class BudgetRepositoryTest {

    private BudgetRepository repository;

    private Long teamId;
    private Budget budget;

    @BeforeEach
    void setUp() {
        repository = new BudgetRepository();
        teamId = 100L;
        budget = Budget.builder()
                .id(1L)
                .teamId(teamId)
                .amount(BigDecimal.valueOf(500000))
                .build();
        repository.save(budget);
    }

    @Test
    void findByTeamId_existingTeamId_returnsBudget() {
        Optional<Budget> found = repository.findByTeamId(teamId);

        assertThat(found).isPresent();
        assertThat(found.get().getAmount()).isEqualTo(BigDecimal.valueOf(500000));
    }

    @Test
    void findByTeamId_nonExistingTeamId_returnsEmpty() {
        Optional<Budget> found = repository.findByTeamId(999L);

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
        Optional<Budget> found = repository.findById(999L);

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