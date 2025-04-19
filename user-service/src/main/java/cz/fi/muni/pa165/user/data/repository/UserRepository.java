package cz.fi.muni.pa165.user.data.repository;

import cz.fi.muni.pa165.data.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Repository interface for managing {@link User} entities.
 * Provides methods for standard CRUD operations and user-specific queries.
 */
@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    /**
     * Retrieves a user by their email address.
     *
     * @param email the email address of the user to retrieve
     * @return an {@link Optional} containing the found user, or empty if no user with the given email exists
     */
    Optional<User> findByEmail(String email);

    /**
     * Checks whether a user with the specified email address exists.
     *
     * @param email the email address to check for existence
     * @return {@code true} if a user with the specified email exists, {@code false} otherwise
     */
    boolean existsByEmail(String email);
}