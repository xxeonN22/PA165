package cz.fi.muni.pa165.user.util;

import cz.fi.muni.pa165.user.data.Manager;
import cz.fi.muni.pa165.user.data.User;
import cz.fi.muni.pa165.user.data.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@Profile("dev")
@RequiredArgsConstructor
@Slf4j
public class DatabaseSeeder implements ApplicationRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.db.seed:false}")
    private boolean seedEnabled;

    @Value("${app.db.clear:false}")
    private boolean shouldClear;

    @Override
    public void run(ApplicationArguments args) {
        if (shouldClear) {
            log.warn("[DatabaseSeeder]: Clearing user database as requested...");
            userRepository.deleteAll();
        }

        if(!seedEnabled) {
            return;
        }

        if (userRepository.count() > 0) {
            log.info("[DatabaseSeeder]: Users already exist, skipping seed.");
            return;
        }

        log.info("[DatabaseSeeder]: Seeding initial users...");

        User admin = UserDataFactory.createAdmin(
                "Samuel", "Tuka", "stuka", "samuel.tuka@gmail.com", "admin123", passwordEncoder
        );
        userRepository.save(admin);

        Manager manager1 = UserDataFactory.createManager(
                "Roland", "Olejník", "rolejnik", "roland.olejnik@gmail.com", "manager123", passwordEncoder
        );
        userRepository.save(manager1);

        Manager manager2 = UserDataFactory.createManager(
                "Radim", "Stejskal", "rstejskal", "radim.stejskal@gmail.com", "manager123", passwordEncoder
        );
        userRepository.save(manager2);

        Manager manager3 = UserDataFactory.createManager(
                "Vít", "Šebela", "vsebela", "vit.sebela@gmail.com", "manager123", passwordEncoder
        );
        userRepository.save(manager3);

        Manager manager4 = UserDataFactory.createManager(
                "Adam", "Malina", "amalina", "adam.malina@gmail.com", "manager123", passwordEncoder
        );
        userRepository.save(manager4);

        log.info("[DatabaseSeeder]: Seeding complete.");
    }
}