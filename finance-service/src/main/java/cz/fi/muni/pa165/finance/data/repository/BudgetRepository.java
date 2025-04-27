package cz.fi.muni.pa165.finance.data.repository;

import cz.fi.muni.pa165.finance.data.model.Budget;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

/**
 * Repository interface for accessing {@link Budget} entities from the database.
 * Provides methods for standard CRUD operations and custom queries.
 */
@Repository
public interface BudgetRepository extends JpaRepository<Budget, Long> {

    /**
     * Finds a {@link Budget} entity by the associated team ID.
     *
     * @param teamId the ID of the team
     * @return an {@link Optional} containing the {@link Budget} if found, or empty if not found
     */
    Optional<Budget> findByTeamId(Long teamId);

    /**
     * Finds all {@link Budget} entities where the amount is greater than the specified value.
     *
     * @param amount the amount to compare
     * @return a list of {@link Budget} entities with an amount greater than the specified value
     */
    List<Budget> findByAmountGreaterThan(BigDecimal amount);
}