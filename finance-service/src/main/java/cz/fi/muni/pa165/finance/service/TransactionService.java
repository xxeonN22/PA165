package cz.fi.muni.pa165.finance.service;

import cz.fi.muni.pa165.finance.data.model.Transaction;

import java.util.List;
import java.util.UUID;

/**
 * Service interface for handling business logic related to transactions.
 * Provides operations to create, retrieve, and delete financial transactions.
 */
public interface TransactionService {

    /**
     * Creates a new transaction.
     *
     * @param transaction the transaction entity to create
     * @return the created transaction
     */
    Transaction create(Transaction transaction);

    /**
     * Finds a transaction by its unique ID.
     *
     * @param id the UUID of the transaction
     * @return the found transaction
     */
    Transaction findById(UUID id);

    /**
     * Retrieves all transactions.
     *
     * @return a list of all transactions
     */
    List<Transaction> findAll();

    /**
     * Deletes a transaction by its ID.
     *
     * @param id the UUID of the transaction to delete
     */
    void delete(UUID id);
}