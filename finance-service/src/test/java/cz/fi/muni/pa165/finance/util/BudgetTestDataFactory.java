package cz.fi.muni.pa165.finance.util;

import cz.fi.muni.pa165.api.financeService.BudgetRequestDto;
import cz.fi.muni.pa165.api.financeService.BudgetResponseDto;
import cz.fi.muni.pa165.api.financeService.TransferFundsDto;
import cz.fi.muni.pa165.api.financeService.UpdateBudgetRequestDto;
import cz.fi.muni.pa165.finance.data.model.Budget;

import java.math.BigDecimal;

public class BudgetTestDataFactory {

    public static final Long DEFAULT_BUDGET_ID = 1L;
    public static final Long DEFAULT_TEAM_ID = 2L;
    public static final Long TARGET_TEAM_ID = 3L;

    public static Budget createBudget() {
        return Budget.builder()
                .teamId(DEFAULT_TEAM_ID)
                .amount(BigDecimal.valueOf(1_000_000))
                .build();
    }

    public static BudgetRequestDto createBudgetRequestDto() {
        return BudgetRequestDto.builder()
                .teamId(DEFAULT_TEAM_ID)
                .amount(BigDecimal.valueOf(1_000_000))
                .build();
    }

    public static BudgetResponseDto createBudgetResponseDto() {
        return BudgetResponseDto.builder()
                .budgetId(DEFAULT_BUDGET_ID)
                .teamId(DEFAULT_TEAM_ID)
                .amount(BigDecimal.valueOf(1_000_000))
                .build();
    }

    public static UpdateBudgetRequestDto createUpdateBudgetRequestDto() {
        return UpdateBudgetRequestDto.builder()
                .amount(BigDecimal.valueOf(100_000))
                .build();
    }

    public static TransferFundsDto createTransferFundsDto() {
        return TransferFundsDto.builder()
                .fromTeamId(DEFAULT_TEAM_ID)
                .toTeamId(TARGET_TEAM_ID)
                .amount(BigDecimal.valueOf(250_000))
                .build();
    }

    public static TransferFundsDto createTransferFundsDto(Long fromTeamId, Long toTeamId, BigDecimal amount) {
        return TransferFundsDto.builder()
                .fromTeamId(fromTeamId)
                .toTeamId(toTeamId)
                .amount(amount)
                .build();
    }
}