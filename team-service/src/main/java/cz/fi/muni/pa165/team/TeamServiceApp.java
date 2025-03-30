package cz.fi.muni.pa165.team;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class TeamServiceApp {
    private static final Logger log = LoggerFactory.getLogger(TeamServiceApp.class);

    public static void main(String[] args) {
        SpringApplication.run(TeamServiceApp.class, args);
        log.info("[TeamServiceApp] Team service has started successfully.");
    }
}
