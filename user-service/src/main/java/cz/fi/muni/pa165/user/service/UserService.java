package cz.fi.muni.pa165.user.service;

import cz.fi.muni.pa165.exceptions.ResourceNotFoundException;
import cz.fi.muni.pa165.user.data.model.User;

import java.util.UUID;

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
    boolean authenticate(String email, String password);

    /**
     * Finds a user by their unique identifier.
     *
     * @param id the UUID of the user
     * @return the corresponding user entity
     * @throws ResourceNotFoundException if no user is found with the given ID
     */
    User findById(UUID id);

    /**
     * Updates an existing user's information.
     *
     * @param id          the UUID of the user to update
     * @param updatedUser the user entity containing updated values
     * @return the updated user entity
     * @throws ResourceNotFoundException if no user is found with the given ID
     */
    User update(UUID id, User updatedUser);
}