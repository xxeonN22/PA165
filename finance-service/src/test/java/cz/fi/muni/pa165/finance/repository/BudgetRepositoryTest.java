package cz.fi.muni.pa165.finance.repository;

import cz.fi.muni.pa165.finance.data.model.Budget;
import cz.fi.muni.pa165.finance.data.repository.BudgetRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.dao.DataIntegrityViolationException;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;

@DataJpaTest
class BudgetRepositoryTest {

    @Autowired
    private BudgetRepository budgetRepository;

    @Test
    void findByTeamId_existingTeamId_returnsBudget() {
        Budget budget = Budget.builder()
                .teamId(100L)
                .amount(BigDecimal.valueOf(500000))
                .build();
        budgetRepository.save(budget);

        Optional<Budget> found = budgetRepository.findByTeamId(100L);

        assertThat(found).isPresent();
        assertThat(found.get().getAmount()).isEqualTo(BigDecimal.valueOf(500000));
    }

    @Test
    void findByTeamId_nonExistingTeamId_returnsEmpty() {
        Optional<Budget> found = budgetRepository.findByTeamId(999L);

        assertThat(found).isEmpty();
    }

    @Test
    void findByAmountGreaterThan_existingBudgets_returnsBudgets() {
        budgetRepository.save(Budget.builder().teamId(200L).amount(BigDecimal.valueOf(10000)).build());
        budgetRepository.save(Budget.builder().teamId(300L).amount(BigDecimal.valueOf(5000)).build());

        var results = budgetRepository.findByAmountGreaterThan(BigDecimal.valueOf(7000));

        assertThat(results).hasSize(1);
        assertThat(results.get(0).getTeamId()).isEqualTo(200L);
    }

    @Test
    void findByAmountGreaterThan_noBudgets_returnsEmptyList() {
        budgetRepository.save(Budget.builder().teamId(400L).amount(BigDecimal.valueOf(500)).build());

        var results = budgetRepository.findByAmountGreaterThan(BigDecimal.valueOf(1000));

        assertThat(results).isEmpty();
    }

    @Test
    void save_budgetWithoutTeamId_throwsException() {
        Budget invalidBudget = Budget.builder()
                .amount(BigDecimal.valueOf(500000))
                .build();

        assertThatThrownBy(() -> budgetRepository.saveAndFlush(invalidBudget))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void findById_existingId_returnsBudget() {
        Budget budget = Budget.builder()
                .teamId(500L)
                .amount(BigDecimal.valueOf(3000))
                .build();
        Budget saved = budgetRepository.save(budget);

        Optional<Budget> found = budgetRepository.findById(saved.getId());

        assertThat(found).isPresent();
        assertThat(found.get()).isEqualTo(saved);
    }

    @Test
    void findById_nonExistingId_returnsEmpty() {
        Optional<Budget> found = budgetRepository.findById(99999L);

        assertThat(found).isEmpty();
    }

    @Test
    void findAll_returnsBudgetsList() {
        budgetRepository.save(Budget.builder().teamId(600L).amount(BigDecimal.valueOf(10000)).build());
        budgetRepository.save(Budget.builder().teamId(700L).amount(BigDecimal.valueOf(20000)).build());

        List<Budget> budgets = budgetRepository.findAll();

        assertThat(budgets).hasSize(2);
    }

    @Test
    void delete_existingId_removesBudget() {
        Budget budget = Budget.builder()
                .teamId(800L)
                .amount(BigDecimal.valueOf(7000))
                .build();
        Budget saved = budgetRepository.save(budget);

        budgetRepository.deleteById(saved.getId());

        Optional<Budget> found = budgetRepository.findById(saved.getId());
        assertThat(found).isEmpty();
    }

    @Test
    void delete_nonExistingId_doesNotThrow() {
        assertThatCode(() -> budgetRepository.deleteById(99999L))
                .doesNotThrowAnyException();
    }
}
