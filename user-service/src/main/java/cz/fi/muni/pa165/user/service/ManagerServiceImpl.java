package cz.fi.muni.pa165.user.service;

import cz.fi.muni.pa165.exceptions.ConflictException;
import cz.fi.muni.pa165.exceptions.ResourceNotFoundException;
import cz.fi.muni.pa165.user.data.Manager;
import cz.fi.muni.pa165.user.data.repository.ManagerRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class ManagerServiceImpl implements ManagerService {

    private final ManagerRepository managerRepository;

    @Override
    @Transactional(readOnly = true)
    public Manager findById(Long id) {
        log.info("[ManagerService] Finding manager with ID: {}", id);
        return managerRepository.findActiveById(id)
                .orElseThrow(() -> {
                    log.warn("[ManagerService] Manager with ID {} not found", id);
                    return new ResourceNotFoundException("Manager with ID " + id + " was not found.");
                });
    }

    @Override
    @Transactional
    public Manager create(Manager manager) {
        log.info("[ManagerService] Registering new user with email: {}", manager.getEmail());
        if (managerRepository.existsActiveByEmail(manager.getEmail())) {
            log.warn("[ManagerService] Registration failed. Active email already in use: {}", manager.getEmail());
            throw new ConflictException("User with email " + manager.getEmail() + " already exists");
        }

        Manager saved = managerRepository.save(manager);
        log.info("[ManagerService] User registered successfully with ID: {}", saved.getId());

        return saved;
    }

    @Override
    @Transactional(readOnly = true)
    public Manager findByEmail(String email) {
        log.info("[ManagerService] Finding manager with email: {}", email);
        return managerRepository.findActiveByEmail(email)
                .orElseThrow(() -> {
                    log.warn("[ManagerService] Manager with email {} not found", email);
                    return new ResourceNotFoundException("Manager with email " + email + " was not found.");
                });
    }

    @Override
    public List<Manager> findAll() {
        return managerRepository.findAll();
    }
}