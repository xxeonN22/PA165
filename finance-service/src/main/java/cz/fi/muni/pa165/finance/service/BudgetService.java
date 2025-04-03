package cz.fi.muni.pa165.finance.service;

import cz.fi.muni.pa165.finance.data.model.Budget;

import java.math.BigDecimal;
import java.util.UUID;

public interface BudgetService {

    Budget getBudgetById(UUID teamId);

    Budget updateBudget(UUID teamId, BigDecimal newBudget);

    void deductFunds(UUID teamId, BigDecimal playerPrice);

    void addFunds(UUID teamId, BigDecimal saleAmount);

    void transferFunds(UUID fromBudgetId, UUID toBudgetId, BigDecimal transferAmount);
}