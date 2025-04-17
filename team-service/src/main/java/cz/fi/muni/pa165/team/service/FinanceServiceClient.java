package cz.fi.muni.pa165.team.service;

import cz.fi.muni.pa165.api.commonDto.ApiResponseDto;
import cz.fi.muni.pa165.api.financeService.BudgetRequestDto;
import cz.fi.muni.pa165.api.financeService.BudgetResponseDto;
import cz.fi.muni.pa165.api.financeService.TransferFundsDto;
import cz.fi.muni.pa165.api.financeService.UpdateBudgetRequestDto;
import jakarta.validation.Valid;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

/**
 * Feign client for communication with the Finance Service.
 * Provides an interface to perform financial operations such as fund transfers between team budgets.
 */
@FeignClient(name = "finance-service", url = "${finance.service.url}")
public interface FinanceServiceClient {

    /**
     * Initiates a transfer of funds between two team budgets.
     *
     * @param dto the transfer details including source team, target team, and amount
     */
    @PostMapping("/budgets/transfer")
    void transfer(@Valid @RequestBody TransferFundsDto dto);

    /**
     * Creates a new budget for a team.
     *
     * @param dto the budget creation details
     * @return response DTO with budget ID and other data
     */
    @PostMapping("/budgets")
    ApiResponseDto<BudgetResponseDto> create(@Valid @RequestBody BudgetRequestDto dto);

    /**
     * Updates the budget amount.
     *
     * @param budgetId ID of the budget to update
     * @param dto      the new budget data
     * @return updated budget wrapped in ApiResponseDto
     */
    @PutMapping("/budgets/{budgetId}")
    ApiResponseDto<BudgetResponseDto> update(
            @PathVariable("budgetId") Long budgetId,
            @Valid @RequestBody UpdateBudgetRequestDto dto);

    /**
     * Retrieves budget by its ID.
     *
     * @param budgetId ID of the budget
     * @return the retrieved budget
     */
    @GetMapping("/budgets/{budgetId}")
    ApiResponseDto<BudgetResponseDto> getById(@PathVariable("budgetId") Long budgetId);

    /**
     * Retrieves budget by team ID.
     *
     * @param teamId ID of the team
     * @return the budget assigned to the team
     */
    @GetMapping("/budgets/team/{teamId}")
    ApiResponseDto<BudgetResponseDto> getByTeamId(@PathVariable("teamId") Long teamId);
}