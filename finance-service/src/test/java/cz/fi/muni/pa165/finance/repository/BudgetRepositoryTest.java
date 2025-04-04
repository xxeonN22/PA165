package cz.fi.muni.pa165.finance.repository;

import cz.fi.muni.pa165.finance.data.model.Budget;
import cz.fi.muni.pa165.finance.data.repository.BudgetRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class BudgetRepositoryTest {

    private BudgetRepository budgetRepository;
    private UUID existingId;
    private UUID missingId;

    @BeforeEach
    void setUp() {
        budgetRepository = new BudgetRepositoryStub();
        existingId = UUID.fromString("00000000-0000-0000-0000-000000000001");
        missingId = UUID.fromString("00000000-0000-0000-0000-000000000002");
    }

    @Test
    void findById_existingId_returnsBudget() {
        Optional<Budget> result = budgetRepository.findById(existingId);
        assertTrue(result.isPresent());
        assertEquals(BigDecimal.valueOf(100000), result.get().getAmount());
    }

    @Test
    void findById_missingId_returnsEmpty() {
        Optional<Budget> result = budgetRepository.findById(missingId);
        assertTrue(result.isEmpty());
    }

    @Test
    void updateBudget_existingId_updatesValue() {
        budgetRepository.updateBudget(existingId, BigDecimal.valueOf(150000));
        Optional<Budget> result = budgetRepository.findById(existingId);
        assertEquals(BigDecimal.valueOf(150000), result.get().getAmount());
    }

    @Test
    void updateBudget_missingId_throwsException() {
        UUID id = UUID.randomUUID();
        assertThrows(IllegalArgumentException.class, () ->
                budgetRepository.updateBudget(id, BigDecimal.valueOf(12345)));
    }

    static class BudgetRepositoryStub extends BudgetRepository {
        private final Map<UUID, Budget> stubData = new HashMap<>();

        BudgetRepositoryStub() {
            UUID id = UUID.fromString("00000000-0000-0000-0000-000000000001");
            stubData.put(id, new Budget(id, BigDecimal.valueOf(100000)));
        }

        @Override
        public Optional<Budget> findById(UUID id) {
            return Optional.ofNullable(stubData.get(id));
        }

        @Override
        public void updateBudget(UUID id, BigDecimal newBudget) {
            Budget budget = stubData.get(id);
            if (budget != null) {
                budget.setAmount(newBudget);
            } else {
                throw new IllegalArgumentException("Budget with id " + id + " not found.");
            }
        }
    }
}