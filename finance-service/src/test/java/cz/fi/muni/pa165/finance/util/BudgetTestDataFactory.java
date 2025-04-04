package cz.fi.muni.pa165.finance.util;

import cz.fi.muni.pa165.api.financeService.TransferFundsDto;
import cz.fi.muni.pa165.finance.api.dto.BudgetRequestDto;
import cz.fi.muni.pa165.finance.api.dto.BudgetResponseDto;
import cz.fi.muni.pa165.finance.api.dto.UpdateBudgetRequestDto;
import cz.fi.muni.pa165.finance.data.model.Budget;

import java.util.UUID;

public class BudgetTestDataFactory {

    public static final UUID DEFAULT_BUDGET_ID = UUID.fromString("11111111-1111-1111-1111-111111111111");
    public static final UUID DEFAULT_TEAM_ID = UUID.fromString("22222222-2222-2222-2222-222222222222");
    public static final UUID TARGET_TEAM_ID = UUID.fromString("33333333-3333-3333-3333-333333333333");

    public static Budget createBudget() {
        return Budget.builder()
                .id(DEFAULT_BUDGET_ID)
                .teamId(DEFAULT_TEAM_ID)
                .amount(1_000_000f)
                .build();
    }

    public static BudgetRequestDto createBudgetRequestDto() {
        return BudgetRequestDto.builder()
                .teamId(DEFAULT_TEAM_ID)
                .amount(1_000_000f)
                .build();
    }

    public static BudgetResponseDto createBudgetResponseDto() {
        return BudgetResponseDto.builder()
                .budgetId(DEFAULT_BUDGET_ID)
                .teamId(DEFAULT_TEAM_ID)
                .amount(1_000_000f)
                .build();
    }

    public static UpdateBudgetRequestDto createUpdateBudgetRequestDto() {
        return UpdateBudgetRequestDto.builder()
                .amount(100_000f)
                .build();
    }

    public static TransferFundsDto createTransferFundsDto() {
        return TransferFundsDto.builder()
                .fromTeamId(DEFAULT_TEAM_ID)
                .toTeamId(TARGET_TEAM_ID)
                .amount(250_000f)
                .build();
    }
}