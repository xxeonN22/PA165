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
    public Budget updateBudget(UUID teamId, BigDecimal newBudget) {
        Budget budget = budgetRepository.findById(teamId)
                .orElseThrow(() -> new EntityNotFoundException("Budget not found with ID: " + teamId));
        budget.setBudget(newBudget);
        budgetRepository.updateBudget(teamId, newBudget);
        return budget;
    }

    @Override
    public Budget getBudgetById(UUID teamId) {
        return budgetRepository.findById(teamId)
                .orElseThrow(() -> new EntityNotFoundException("Budget not found with ID: " + teamId));
    }

    @Override
    public void deductFunds(UUID teamId, BigDecimal playerPrice) {
        Budget budget = getBudgetById(teamId);
        if (budget.getAmount().compareTo(playerPrice) < 0) {
            throw new IllegalStateException("Insufficient funds for budget ID: " + teamId);
        }
        budget.setBudget(budget.getAmount().subtract(playerPrice));
        budgetRepository.updateBudget(teamId, budget.getAmount());
    }

    @Override
    public void addFunds(UUID teamId, BigDecimal saleAmount) {
        Budget budget = getBudgetById(teamId);
        budget.setBudget(budget.getAmount().add(saleAmount));
        budgetRepository.updateBudget(teamId, budget.getAmount());
    }

    @Override
    public void transferFunds(UUID fromBudgetId, UUID toBudgetId, BigDecimal transferAmount) {
        deductFunds(fromBudgetId, transferAmount);
        addFunds(toBudgetId, transferAmount);
    }

}