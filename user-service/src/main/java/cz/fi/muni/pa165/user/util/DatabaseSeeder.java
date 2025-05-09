package cz.fi.muni.pa165.user.util;

import cz.fi.muni.pa165.user.data.Manager;
import cz.fi.muni.pa165.user.data.repository.ManagerRepository;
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

    private final ManagerRepository managerRepository;

    @Value("${app.db.seed:false}")
    private boolean seedEnabled;

    @Value("${app.db.clear:false}")
    private boolean shouldClear;

    @Override
    public void run(ApplicationArguments args) {
        if (shouldClear) {
            log.warn("[DatabaseSeeder]: Clearing user database as requested...");
            managerRepository.deleteAll();
        }

        if(!seedEnabled) {
            return;
        }

        if (managerRepository.count() > 0) {
            log.info("[DatabaseSeeder]: Users already exist, skipping seed.");
            return;
        }

        log.info("[DatabaseSeeder]: Seeding initial users...");

        Manager manager1 = UserDataFactory.createManager(
                "Roland", "Olejník",  "roland.olejnik@gmail.com"
        );
        managerRepository.save(manager1);

        Manager manager2 = UserDataFactory.createManager(
                "Radim", "Stejskal", "radim.stejskal@gmail.com"
        );
        managerRepository.save(manager2);

        Manager manager3 = UserDataFactory.createManager(
                "Vít", "Šebela", "vit.sebela@gmail.com"
        );
        managerRepository.save(manager3);

        Manager manager4 = UserDataFactory.createManager(
                "Adam", "Malina", "adam.malina@gmail.com"
        );
        managerRepository.save(manager4);

        log.info("[DatabaseSeeder]: Seeding complete.");
    }
}