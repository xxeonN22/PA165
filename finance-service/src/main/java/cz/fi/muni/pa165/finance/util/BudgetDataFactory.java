package cz.fi.muni.pa165.finance.util;

import cz.fi.muni.pa165.finance.data.model.Budget;

import java.math.BigDecimal;

public class BudgetDataFactory {

    public static Budget createBudget(Long teamId, BigDecimal amount) {
        return Budget.builder()
                .teamId(teamId)
                .amount(amount)
                .build();
    }
}