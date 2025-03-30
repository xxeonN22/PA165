package cz.fi.muni.pa165.user.config;

import cz.fi.muni.pa165.user.data.enums.UserRole;
import cz.fi.muni.pa165.user.data.model.User;
import cz.fi.muni.pa165.user.data.repository.UserRepository;
import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
public class InsertInitialDataService {

    private static final Logger log = LoggerFactory.getLogger(InsertInitialDataService.class);

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Autowired
    public InsertInitialDataService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @PostConstruct
    public void insertDummyUsers() {
        log.info("[InitData] Starting insertion of dummy users...");
        insertAdmin();
        insertDummyManagers();
        log.info("[InitData] Dummy users inserted successfully.");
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
        log.info("[InitData] Inserted ADMIN user with email: {}", admin.getEmail());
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
            user.setPassword(passwordEncoder.encode("password" + i));
            user.setRole(UserRole.MANAGER);
            users.add(user);
            log.debug("[InitData] Prepared MANAGER user: {}", user.getEmail());
        }

        userRepository.saveAll(users);
        log.info("[InitData] Inserted {} MANAGER users.", users.size());
    }
}