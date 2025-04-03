package cz.fi.muni.pa165.finance.data.repository;

import cz.fi.muni.pa165.finance.data.model.Budget;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

@Repository
public class BudgetRepository {

    private final Map<UUID, Budget> budgets = new HashMap<>();

    public Optional<Budget> findById(UUID id) {
        return Optional.ofNullable(budgets.get(id));
    }

    public void updateBudget(UUID id, BigDecimal newBudget) {
        Budget budget = budgets.get(id);
        if (budget != null) {
            budget.setBudget(newBudget);
        } else {
            throw new IllegalArgumentException("Budget with id " + id + " not found.");
        }
    }
}
