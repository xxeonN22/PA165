package cz.fi.muni.pa165.user.service;

import cz.fi.muni.pa165.exceptions.ResourceNotFoundException;
import cz.fi.muni.pa165.user.data.Manager;

import java.util.List;

/**
 * Service interface for handling core manager-related business logic.
 */
public interface ManagerService {

    /**
     * Creates a new manager.
     *
     * @param manager the user entity to register
     * @return the registered user with a generated ID and possibly encoded password
     */
    Manager create(Manager manager);

    /**
     * Finds a manager by their unique identifier.
     *
     * @param id the ID of the Manager
     * @return the corresponding user entity
     * @throws ResourceNotFoundException if no user is found with the given ID
     */
    Manager findById(Long id);


    /**
     * Finds a manager by their email address.
     *
     * @param email the email address of the manager
     * @return the corresponding user entity
     * @throws ResourceNotFoundException if no user is found with the given email
     */
    Manager findByEmail(String email);

    /**
     * Retrieves a list of all managers.
     *
     * @return a list of all managers
     */
    List<Manager> findAll();
}