package cz.fi.muni.pa165.finance.data.repository;

import cz.fi.muni.pa165.finance.data.model.Budget;
import org.springframework.stereotype.Repository;

import java.util.*;

@Repository
public class BudgetRepository {

    private final Map<Long, Budget> budgets = new HashMap<>();

    public Optional<Budget> findByTeamId(Long teamId) {
        return budgets.values().stream()
                .filter(b -> b.getTeamId().equals(teamId))
                .findFirst();
    }

    public Optional<Budget> findById(Long id) {
        return Optional.ofNullable(budgets.get(id));
    }

    public List<Budget> findAll() {
        return new ArrayList<>(budgets.values());
    }

    public void save(Budget budget) {
        budgets.put(budget.getId(), budget);
    }

    public void delete(Long id) {
        budgets.remove(id);
    }
}
