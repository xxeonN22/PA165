package cz.fi.muni.pa165.user.config;

import cz.fi.muni.pa165.user.data.enums.UserRole;
import cz.fi.muni.pa165.user.data.model.User;
import cz.fi.muni.pa165.user.data.repository.UserRepository;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
public class InsertInitialDataService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Autowired
    public InsertInitialDataService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @PostConstruct
    public void insertDummyUsers() {
        insertAdmin();
        insertDummyManagers();
    }

    private void insertAdmin() {
        User admin = new User();
        admin.setId(UUID.randomUUID());
        admin.setFirstName("Admin");
        admin.setLastName("User");
        admin.setUserName("admin");
        admin.setEmail("admin@example.com");
        admin.setPassword(passwordEncoder.encode("admin123"));
        admin.setRole(UserRole.ADMIN);

        userRepository.save(admin);
    }

    private void insertDummyManagers() {
        List<User> users = new ArrayList<>();

        for (int i = 1; i <= 10; i++) {
            User user = new User();
            user.setId(UUID.randomUUID());
            user.setFirstName("Manager" + i);
            user.setLastName("User");
            user.setUserName("manager" + i);
            user.setEmail("manager" + i + "@example.com");
            user.setPassword("password" + i);
            user.setRole(UserRole.MANAGER);
            users.add(user);
        }

        userRepository.saveAll(users);
    }
}