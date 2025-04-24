package cz.fi.muni.pa165.finance.service;

import cz.fi.muni.pa165.api.financeService.TransferFundsDto;
import cz.fi.muni.pa165.api.financeService.UpdateBudgetRequestDto;
import cz.fi.muni.pa165.finance.data.model.Budget;

import java.util.List;

/**
 * Service interface for handling core business logic related to team budgets.
 * Supports creation, update, retrieval, adjustments, and transfers.
 */
public interface BudgetService {

    /**
     * Creates a new budget.
     *
     * @param budget the budget entity to create
     * @return the created budget
     */
    Budget create(Budget budget);

    /**
     * Updates an existing budget by ID.
     *
     * @param id            the ID of the budget to update
     * @param updatedBudget the updated budget entity
     * @return the updated budget
     */
    Budget update(Long id, Budget updatedBudget);

    /**
     * Finds a budget by its unique ID.
     *
     * @param id the ID of the budget
     * @return the found budget
     */
    Budget findById(Long id);

    /**
     * Finds a budget by the team ID.
     *
     * @param teamId the ID of the team
     * @return the budget assigned to the team
     */
    Budget findByTeamId(Long teamId);

    /**
     * Retrieves all budgets.
     *
     * @return list of all budgets
     */
    List<Budget> findAll();

    /**
     * Deletes a budget by its ID.
     *
     * @param id the ID of the budget to delete
     */
    void delete(Long id);

    /**
     * Deducts a specific amount from a team's budget.
     *
     * @param teamId the ID of the team
     * @param dto    the deduction request
     * @return the updated budget after deduction
     */
    Budget deduct(Long teamId, UpdateBudgetRequestDto dto);

    /**
     * Adds a specific amount to a team's budget.
     *
     * @param teamId the ID of the team
     * @param dto    the addition request
     * @return the updated budget after addition
     */
    Budget add(Long teamId, UpdateBudgetRequestDto dto);

    /**
     * Transfers funds between two team budgets.
     *
     * @param dto the transfer request including source, target, and amount
     */
    void transferFunds(TransferFundsDto dto);

    /**
     * Checks if team has assigned budget.
     * @param teamId the ID of the team
     * @return true if team has assigned budget.
     */
    boolean teamHasBudget(Long teamId);
}