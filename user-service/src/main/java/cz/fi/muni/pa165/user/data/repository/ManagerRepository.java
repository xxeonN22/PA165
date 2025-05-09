package cz.fi.muni.pa165.user.data.repository;

import cz.fi.muni.pa165.user.data.Manager;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Repository interface for managing {@link Manager} entities.
 * Provides methods for standard CRUD operations and manager-specific queries,
 * with additional support for handling active (non-deleted) managers.
 */
@Repository
public interface ManagerRepository extends JpaRepository<Manager, Long> {

    /**
     * Finds an active manager by their ID.
     * An active manager is defined as a manager whose {@code deletedAt} field is {@code NULL}.
     *
     * @param id the ID of the manager
     * @return an {@link Optional} containing the active manager if found, or empty if not found or soft-deleted
     */
    @Query("SELECT manager FROM Manager manager WHERE manager.id = :id AND manager.deletedAt IS NULL")
    Optional<Manager> findActiveById(@Param("id") Long id);

    /**
     * Finds an active manager by their email address.
     * An active manager is defined as a manager whose {@code deletedAt} field is {@code NULL}.
     *
     * @param email the email address of the manager
     * @return an {@link Optional} containing the active manager if found, or empty if not found or soft-deleted
     */
    @Query("SELECT manager FROM Manager manager WHERE manager.email = :email AND manager.deletedAt IS NULL")
    Optional<Manager> findActiveByEmail(@Param("email") String email);

    /**
     * Checks whether an active manager with the specified email address exists.
     * An active manager is defined as a manager whose {@code deletedAt} field is {@code NULL}.
     *
     * @param email the email address to check for
     * @return {@code true} if an active manager with the given email exists, {@code false} otherwise
     */
    @Query("SELECT CASE WHEN COUNT(manager) > 0 THEN true ELSE false END " +
            "FROM Manager manager WHERE manager.email = :email AND manager.deletedAt IS NULL")
    boolean existsActiveByEmail(@Param("email") String email);
}