package cz.fi.muni.pa165.game;

import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

@Slf4j
@SpringBootApplication(
        scanBasePackages = {
                "cz.fi.muni.pa165.game",
                "cz.fi.muni.pa165.rest"
        })
@EnableFeignClients
public class GameServiceApp {
    public static void main(String[] args) {
        SpringApplication.run(GameServiceApp.class, args);
        log.info("[GameServiceApp] : Game service has started successfully.");
    }
}