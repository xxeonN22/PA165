package cz.fi.muni.pa165.user.facade;

import cz.fi.muni.pa165.api.userService.ManagerResponseDto;
import cz.fi.muni.pa165.user.api.dto.ManagerCreateDto;

import java.util.List;

/**
 * Facade interface for manager-related operations.
 * Provides a simplified interface to manage manager registration, authentication, retrieval, and update.
 */
public interface ManagerFacade {

    /**
     * Creates a new manager.
     *
     * @param dto the manager registration request data
     * @return the response containing the registered manager's information
     */
    ManagerResponseDto create(ManagerCreateDto dto);

    /**
     * Retrieves a manager's details by their unique identifier.
     *
     * @param id the unique identifier of the manager
     * @return the response containing the manager's information
     */
    ManagerResponseDto getById(Long id);

    /**
     * Retrieves a manager's details by their email address.
     *
     * @param email the email address of the manager
     * @return the response containing the manager's information
     */
    ManagerResponseDto getByEmail(String email);

    /**
     * Retrieves a list of all managers.
     *
     * @return a list of manager response DTOs
     */
    List<ManagerResponseDto> getAll();
}