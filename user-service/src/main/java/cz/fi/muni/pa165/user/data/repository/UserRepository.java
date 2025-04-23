package cz.fi.muni.pa165.user.data.repository;

import cz.fi.muni.pa165.data.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Repository interface for managing {@link User} entities.
 * Provides methods for standard CRUD operations and user-specific queries,
 * with additional support for handling active (non-deleted) users.
 */
@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    /**
     * Finds an active user by their ID.
     * An active user is defined as a user whose {@code deletedAt} field is {@code NULL}.
     *
     * @param id the ID of the user
     * @return an {@link Optional} containing the active user if found, or empty if not found or soft-deleted
     */
    @Query("SELECT user FROM User user WHERE user.id = :id AND user.deletedAt IS NULL")
    Optional<User> findActiveById(@Param("id") Long id);

    /**
     * Finds an active user by their email address.
     * An active user is defined as a user whose {@code deletedAt} field is {@code NULL}.
     *
     * @param email the email address of the user
     * @return an {@link Optional} containing the active user if found, or empty if not found or soft-deleted
     */
    @Query("SELECT user FROM User user WHERE user.email = :email AND user.deletedAt IS NULL")
    Optional<User> findActiveByEmail(@Param("email") String email);

    /**
     * Checks whether an active user with the specified email address exists.
     * An active user is defined as a user whose {@code deletedAt} field is {@code NULL}.
     *
     * @param email the email address to check for
     * @return {@code true} if an active user with the given email exists, {@code false} otherwise
     */
    @Query("SELECT CASE WHEN COUNT(user) > 0 THEN true ELSE false END " +
            "FROM User user WHERE user.email = :email AND user.deletedAt IS NULL")
    boolean existsActiveByEmail(@Param("email") String email);

    /**
     * Checks whether an active user with the specified username exists.
     * An active user is defined as a user whose {@code deletedAt} field is {@code NULL}.
     *
     * @param userName the username to check for
     * @return {@code true} if an active user with the given username exists, {@code false} otherwise
     */
    @Query("SELECT CASE WHEN COUNT(user) > 0 THEN true ELSE false END " +
            "FROM User user WHERE user.userName = :userName AND user.deletedAt IS NULL")
    boolean existsActiveByUserName(@Param("userName") String userName);
}