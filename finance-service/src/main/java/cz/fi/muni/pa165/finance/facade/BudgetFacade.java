package cz.fi.muni.pa165.finance.facade;

import cz.fi.muni.pa165.finance.api.dto.BudgetDto;

import java.math.BigDecimal;
import java.util.UUID;

public interface BudgetFacade {

    BudgetDto getBudget(UUID budgetId);

    BudgetDto updateBudget(UUID budgetId, BigDecimal newBudget);

    void deductFunds(UUID budgetId, BigDecimal playerPrice);

    void addFunds(UUID budgetId, BigDecimal saleAmount);

    void transferFunds(UUID fromBudgetId, UUID toBudgetId, BigDecimal transferAmount);
}
