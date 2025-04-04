package cz.fi.muni.pa165.finance.facade;

import cz.fi.muni.pa165.api.financeService.TransactionDto;
import cz.fi.muni.pa165.finance.api.dto.TransactionRequestDto;

import java.util.List;
import java.util.UUID;

/**
 * Facade interface for managing financial transactions.
 * Provides high-level operations for creating, retrieving, and deleting transactions.
 */
public interface TransactionFacade {

    /**
     * Creates a new transaction.
     *
     * @param dto the transaction creation request
     * @return the created transaction
     */
    TransactionDto create(TransactionRequestDto dto);

    /**
     * Finds a transaction by its unique ID.
     *
     * @param id the UUID of the transaction
     * @return the corresponding transaction
     */
    TransactionDto findById(UUID id);

    /**
     * Retrieves all transactions.
     *
     * @return list of all transactions
     */
    List<TransactionDto> findAll();

    /**
     * Deletes a transaction by its unique ID.
     *
     * @param id the UUID of the transaction to delete
     */
    void delete(UUID id);
}