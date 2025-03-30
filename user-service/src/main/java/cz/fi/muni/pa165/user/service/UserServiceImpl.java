package cz.fi.muni.pa165.user.service;

import cz.fi.muni.pa165.user.data.model.User;
import cz.fi.muni.pa165.user.data.repository.UserRepository;
import cz.fi.muni.pa165.user.exceptions.ConflictException;
import cz.fi.muni.pa165.user.exceptions.ResourceNotFoundException;
import cz.fi.muni.pa165.user.exceptions.UnauthorizedException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class UserServiceImpl implements UserService {

    private static final Logger log = LoggerFactory.getLogger(UserServiceImpl.class);

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Autowired
    public UserServiceImpl(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public User findById(UUID id) {
        log.info("[UserService] Finding user with ID: {}", id);
        return userRepository.findById(id)
                .orElseThrow(() -> {
                    log.warn("[UserService] User with ID {} not found", id);
                    return new ResourceNotFoundException("User with ID " + id + " was not found.");
                });
    }

    @Override
    public User register(User user) {
        log.info("[UserService] Registering new user with email: {}", user.getEmail());
        if (userRepository.existsByEmail(user.getEmail())) {
            log.warn("[UserService] Registration failed. Email already in use: {}", user.getEmail());
            throw new ConflictException("User with email " + user.getEmail() + " already exists");
        }

        UUID id = UUID.randomUUID();
        user.setId(id);
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        userRepository.save(user);
        log.info("[UserService] User registered successfully with ID: {}", id);
        return user;
    }

    @Override
    public boolean authenticate(String email, String password) {
        log.info("[UserService] Authenticating user with email: {}", email);
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> {
                    log.warn("[UserService] Authentication failed. Email not found: {}", email);
                    return new UnauthorizedException("Invalid email or password");
                });

        if (!passwordEncoder.matches(password, user.getPassword())) {
            log.warn("[UserService] Authentication failed. Password mismatch for email: {}", email);
            throw new UnauthorizedException("Invalid email or password");
        }

        log.info("[UserService] Authentication successful for email: {}", email);
        return true;
    }

    @Override
    public User update(UUID id, User updatedUser) {
        log.info("[UserService] Updating user with ID: {}", id);
        if (userRepository.findById(id).isEmpty()) {
            log.warn("[UserService] Update failed. User with ID {} not found", id);
            throw new ResourceNotFoundException("User not found with id: " + id);
        }

        updatedUser.setId(id);
        updatedUser.setPassword(passwordEncoder.encode(updatedUser.getPassword()));
        userRepository.save(updatedUser);
        log.info("[UserService] User with ID {} updated successfully", id);
        return updatedUser;
    }
}