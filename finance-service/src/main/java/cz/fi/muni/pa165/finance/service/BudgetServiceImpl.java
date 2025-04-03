package cz.fi.muni.pa165.finance.service;

import cz.fi.muni.pa165.finance.data.repository.BudgetRepository;
import cz.fi.muni.pa165.finance.data.model.Budget;
import cz.fi.muni.pa165.finance.exceptions.EntityNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.UUID;

@Service
public class BudgetServiceImpl implements BudgetService{

    private final BudgetRepository budgetRepository;

    @Autowired
    public BudgetServiceImpl(BudgetRepository budgetRepository) {
        this.budgetRepository = budgetRepository;
    }

    @Override
    public Budget updateBudget(UUID budgetId, BigDecimal newBudget) {
        Budget budget = budgetRepository.findById(budgetId)
                .orElseThrow(() -> new EntityNotFoundException("Budget not found with ID: " + budgetId));
        budget.setBudget(newBudget);
        budgetRepository.updateBudget(budgetId, newBudget);
        return budget;
    }

    @Override
    public Budget getBudgetById(UUID budgetId) {
        return budgetRepository.findById(budgetId)
                .orElseThrow(() -> new EntityNotFoundException("Budget not found with ID: " + budgetId));
    }

    @Override
    public void deductFunds(UUID budgetId, BigDecimal playerPrice) {
        Budget budget = getBudgetById(budgetId);
        if (budget.getAmount().compareTo(playerPrice) < 0) {
            throw new IllegalStateException("Insufficient funds for budget ID: " + budgetId);
        }
        budget.setBudget(budget.getAmount().subtract(playerPrice));
        budgetRepository.updateBudget(budgetId, budget.getAmount());
    }

    @Override
    public void addFunds(UUID budgetId, BigDecimal saleAmount) {
        Budget budget = getBudgetById(budgetId);
        budget.setBudget(budget.getAmount().add(saleAmount));
        budgetRepository.updateBudget(budgetId, budget.getAmount());
    }

    @Override
    public void transferFunds(UUID fromBudgetId, UUID toBudgetId, BigDecimal transferAmount) {
        deductFunds(fromBudgetId, transferAmount);
        addFunds(toBudgetId, transferAmount);
    }

}