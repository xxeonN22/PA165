package cz.fi.muni.pa165.finance.data.repository;

import cz.fi.muni.pa165.finance.data.model.Transaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repository interface for accessing {@link Transaction} entities from the database.
 * Provides methods for standard CRUD operations and custom queries.
 */
@Repository
public interface TransactionRepository extends JpaRepository<Transaction, Long> {

    /**
     * Finds all {@link Transaction} entities where the specified team is the sender.
     *
     * @param fromTeamId the ID of the team sending the transaction
     * @return a list of {@link Transaction} entities where the fromTeamId matches
     */
    List<Transaction> findByFromTeamId(Long fromTeamId);

    /**
     * Finds all {@link Transaction} entities where the specified team is the recipient.
     *
     * @param toTeamId the ID of the team receiving the transaction
     * @return a list of {@link Transaction} entities where the toTeamId matches
     */
    List<Transaction> findByToTeamId(Long toTeamId);
}