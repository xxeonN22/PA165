package cz.fi.muni.pa165.user.service;

import cz.fi.muni.pa165.exceptions.ResourceNotFoundException;
import cz.fi.muni.pa165.data.model.User;

/**
 * Service interface for handling core user-related business logic.
 */
public interface UserService {

    /**
     * Registers a new user in the system.
     *
     * @param user the user entity to register
     * @return the registered user with a generated ID and possibly encoded password
     */
    User register(User user);

    /**
     * Authenticates a user by verifying their email and password.
     *
     * @param email    the user's email address
     * @param password the user's plain-text password
     * @return {@code true} if authentication is successful, {@code false} otherwise
     */
    User authenticate(String email, String password);

    /**
     * Finds a user by their unique identifier.
     *
     * @param id the ID of the user
     * @return the corresponding user entity
     * @throws ResourceNotFoundException if no user is found with the given ID
     */
    User findById(Long id);

    /**
     * Updates an existing user's information.
     *
     * @param id          the ID of the user to update
     * @param updatedUser the user entity containing updated values
     * @return the updated user entity
     * @throws ResourceNotFoundException if no user is found with the given ID
     */
    User update(Long id, User updatedUser);

    /**
     * Soft-deletes a user by setting their {@code deletedAt} timestamp.
     *
     * @param id the ID of the user to soft-delete
     * @throws ResourceNotFoundException if no active user is found with the given ID
     */
    void delete(Long id);
}