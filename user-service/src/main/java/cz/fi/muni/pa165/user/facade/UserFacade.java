package cz.fi.muni.pa165.user.facade;

import cz.fi.muni.pa165.api.userService.UserResponseDto;
import cz.fi.muni.pa165.user.api.dto.UserLoginRequestDto;
import cz.fi.muni.pa165.user.api.dto.UserLoginResponseDto;
import cz.fi.muni.pa165.user.api.dto.UserRegisterRequestDto;
import cz.fi.muni.pa165.user.api.dto.UserUpdateRequestDto;

/**
 * Facade interface for user-related operations.
 * Provides a simplified interface to manage user registration, authentication, retrieval, and update.
 */
public interface UserFacade {

    /**
     * Registers a new user in the system.
     *
     * @param dto the user registration request data
     * @return the response containing the registered user's information
     */
    UserResponseDto register(UserRegisterRequestDto dto);

    /**
     * Authenticates a user based on login credentials.
     *
     * @param dto the user login data containing username/email and password
     * @return {@code true} if authentication is successful, {@code false} otherwise
     */
    UserLoginResponseDto authenticate(UserLoginRequestDto dto);

    /**
     * Retrieves a user's details by their unique identifier.
     *
     * @param id the unique identifier of the user
     * @return the response containing the user's information
     */
    UserResponseDto getById(Long id);

    /**
     * Updates an existing user's information.
     *
     * @param id  the unique identifier of the user to update
     * @param dto the update request data
     * @return the updated user response
     */
    UserResponseDto update(Long id, UserUpdateRequestDto dto);

    /**
     * Soft-deletes a user by their ID.
     *
     * @param id the unique identifier of the user to delete
     */
    void delete(Long id);
}