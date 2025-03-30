package cz.fi.muni.pa165.user;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class UserServiceApp {

    private static final Logger log = LoggerFactory.getLogger(UserServiceApp.class);

    public static void main(String[] args) {
        SpringApplication.run(UserServiceApp.class, args);
        log.info("[UserServiceApp] User Service has started successfully.");
    }
}