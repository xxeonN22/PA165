package cz.fi.muni.pa165.finance.facade;

import cz.fi.muni.pa165.finance.api.dto.BudgetDto;

import java.math.BigDecimal;
import java.util.UUID;

public interface BudgetFacade {

    BudgetDto getBudget(UUID teamId);

    BudgetDto updateBudget(UUID teamId, BigDecimal newBudget);

    void deductFunds(UUID teamId, BigDecimal playerPrice);

    void addFunds(UUID teamId, BigDecimal saleAmount);

    void transferFunds(UUID fromBudgetId, UUID toBudgetId, BigDecimal transferAmount);
}
