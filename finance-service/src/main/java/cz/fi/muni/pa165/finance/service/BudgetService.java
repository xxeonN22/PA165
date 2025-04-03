package cz.fi.muni.pa165.finance.service;

import cz.fi.muni.pa165.finance.data.model.Budget;

import java.math.BigDecimal;
import java.util.UUID;

public interface BudgetService {

    Budget getBudgetById(UUID budgetId);

    Budget updateBudget(UUID budgetId, BigDecimal newBudget);

    void deductFunds(UUID budgetId, BigDecimal playerPrice);

    void addFunds(UUID budgetId, BigDecimal saleAmount);

    void transferFunds(UUID fromBudgetId, UUID toBudgetId, BigDecimal transferAmount);
}