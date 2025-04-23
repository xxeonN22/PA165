package cz.fi.muni.pa165.user;

import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;

@Slf4j
@SpringBootApplication(scanBasePackages = {
        "cz.fi.muni.pa165.user",
        "cz.fi.muni.pa165.rest"
})
@EntityScan(basePackages = "cz.fi.muni.pa165.data.model")
public class UserServiceApp {
    public static void main(String[] args) {
        SpringApplication.run(UserServiceApp.class, args);
        log.info("[UserServiceApp] User Service has started successfully.");
    }
}