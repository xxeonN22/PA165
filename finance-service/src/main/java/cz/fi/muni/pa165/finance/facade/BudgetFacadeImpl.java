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
    public BudgetDto getBudget(UUID teamId) {
        return budgetMapper.toDto(budgetService.getBudgetById(teamId));
    }

    public BudgetDto updateBudget(UUID teamId, BigDecimal newBudget) {
        return budgetMapper.toDto(budgetService.updateBudget(teamId, newBudget));
    }

    @Override
    public void deductFunds(UUID teamId, BigDecimal playerPrice) {
        budgetService.deductFunds(teamId, playerPrice);
    }

    @Override
    public void addFunds(UUID teamId, BigDecimal saleAmount) {
        budgetService.addFunds(teamId, saleAmount);
    }

    @Override
    public void transferFunds(UUID fromBudgetId, UUID toBudgetId, BigDecimal transferAmount) {
        budgetService.transferFunds(fromBudgetId, toBudgetId, transferAmount);
    }
}