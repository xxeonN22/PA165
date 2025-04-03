package cz.fi.muni.pa165.finance.facade;

import cz.fi.muni.pa165.finance.api.dto.BudgetDto;
import cz.fi.muni.pa165.finance.mappers.BudgetMapper;
import cz.fi.muni.pa165.finance.service.BudgetService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.UUID;

@Service
public class BudgetFacadeImpl implements BudgetFacade {

    private final BudgetService budgetService;
    private final BudgetMapper budgetMapper;

    @Autowired
    public BudgetFacadeImpl(BudgetService budgetService, BudgetMapper budgetMapper) {
        this.budgetService = budgetService;
        this.budgetMapper = budgetMapper;
    }

    @Override
    public BudgetDto getBudget(UUID budgetId) {
        return budgetMapper.toDto(budgetService.getBudgetById(budgetId));
    }

    public BudgetDto updateBudget(UUID budgetId, BigDecimal newBudget) {
        return budgetMapper.toDto(budgetService.updateBudget(budgetId, newBudget));
    }

    @Override
    public void deductFunds(UUID budgetId, BigDecimal playerPrice) {
        budgetService.deductFunds(budgetId, playerPrice);
    }

    @Override
    public void addFunds(UUID budgetId, BigDecimal saleAmount) {
        budgetService.addFunds(budgetId, saleAmount);
    }

    @Override
    public void transferFunds(UUID fromBudgetId, UUID toBudgetId, BigDecimal transferAmount) {
        budgetService.transferFunds(fromBudgetId, toBudgetId, transferAmount);
    }
}