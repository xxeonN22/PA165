package cz.fi.muni.pa165.finance.facade;

import cz.fi.muni.pa165.api.financeService.TransferFundsDto;
import cz.fi.muni.pa165.finance.api.dto.BudgetRequestDto;
import cz.fi.muni.pa165.finance.api.dto.BudgetResponseDto;
import cz.fi.muni.pa165.finance.api.dto.UpdateBudgetRequestDto;

import java.util.List;
import java.util.UUID;

/**
 * Facade interface for managing team budgets.
 * Provides high-level operations for creating, updating, retrieving, adjusting, and transferring budget data.
 */
public interface BudgetFacade {

    /**
     * Creates a new budget.
     *
     * @param dto the budget creation request
     * @return the created budget
     */
    BudgetResponseDto create(BudgetRequestDto dto);

    /**
     * Updates an existing budget by ID.
     *
     * @param id  the ID of the budget to update
     * @param dto the budget update request
     * @return the updated budget
     */
    BudgetResponseDto update(UUID id, UpdateBudgetRequestDto dto);

    /**
     * Retrieves a budget by its unique ID.
     *
     * @param id the ID of the budget
     * @return the corresponding budget
     */
    BudgetResponseDto findById(UUID id);

    /**
     * Retrieves a budget by the associated team ID.
     *
     * @param teamId the UUID of the team
     * @return the budget assigned to the team
     */
    BudgetResponseDto findByTeamId(UUID teamId);

    /**
     * Retrieves all budgets.
     *
     * @return list of all budgets
     */
    List<BudgetResponseDto> findAll();

    /**
     * Deletes a budget by its ID.
     *
     * @param id the ID of the budget to delete
     */
    void delete(UUID id);

    /**
     * Deducts funds from the team's budget.
     *
     * @param teamId the team ID whose budget should be decreased
     * @param dto    the update request specifying the amount to deduct
     * @return the updated budget after deduction
     */
    BudgetResponseDto deduct(UUID teamId, UpdateBudgetRequestDto dto);

    /**
     * Adds funds to the team's budget.
     *
     * @param teamId the team ID whose budget should be increased
     * @param dto    the update request specifying the amount to add
     * @return the updated budget after addition
     */
    BudgetResponseDto add(UUID teamId, UpdateBudgetRequestDto dto);

    /**
     * Transfers funds between two team budgets.
     *
     * @param dto the transfer request including source, target, and amount
     */
    void transferFunds(TransferFundsDto dto);
}