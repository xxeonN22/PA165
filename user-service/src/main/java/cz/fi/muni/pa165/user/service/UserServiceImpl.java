package cz.fi.muni.pa165.user.service;

import cz.fi.muni.pa165.data.enums.UserRole;
import cz.fi.muni.pa165.exceptions.ConflictException;
import cz.fi.muni.pa165.exceptions.ResourceNotFoundException;
import cz.fi.muni.pa165.exceptions.UnauthorizedException;
import cz.fi.muni.pa165.data.model.User;
import cz.fi.muni.pa165.user.data.repository.UserRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Autowired
    public UserServiceImpl(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional(readOnly = true)
    public User findById(Long id) {
        log.info("[UserService] Finding user with ID: {}", id);
        return userRepository.findById(id)
                .orElseThrow(() -> {
                    log.warn("[UserService] User with ID {} not found", id);
                    return new ResourceNotFoundException("User with ID " + id + " was not found.");
                });
    }

    @Override
    @Transactional
    public User register(User user) {
        log.info("[UserService] Registering new user with email: {}", user.getEmail());
        if (userRepository.existsByEmail(user.getEmail())) {
            log.warn("[UserService] Registration failed. Email already in use: {}", user.getEmail());
            throw new ConflictException("User with email " + user.getEmail() + " already exists");
        }

        user.setPassword(passwordEncoder.encode(user.getPassword()));
        User saved = userRepository.save(user);
        log.info("[UserService] User registered successfully");
        return saved;
    }


    @Override
    public User authenticate(String email, String password) {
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
        return user;
    }

    @Override
    @Transactional
    public User update(Long id, User updatedUser) {
        log.info("[UserService] Updating user with ID: {}", id);
        User existingUser = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + id));

        String currentPassword = existingUser.getPassword();
        UserRole currentRole = existingUser.getRole();

        BeanUtils.copyProperties(updatedUser, existingUser, "id", "password", "role");

        if (updatedUser.getPassword() == null || updatedUser.getPassword().isBlank()) {
            existingUser.setPassword(currentPassword);
        } else {
            existingUser.setPassword(passwordEncoder.encode(updatedUser.getPassword()));
        }

        existingUser.setRole(currentRole);

        User saved = userRepository.save(existingUser);
        log.info("[UserService] User with ID {} updated successfully", id);
        return saved;
    }
}