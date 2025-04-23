package cz.fi.muni.pa165.player;

import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

@Slf4j
@SpringBootApplication(scanBasePackages = {
        "cz.fi.muni.pa165.player",
        "cz.fi.muni.pa165.rest",
})
@EnableFeignClients
public class PlayerServiceApp
{
    public static void main( String[] args )
    {
        SpringApplication.run(PlayerServiceApp.class, args);
        log.info("[PlayerServiceApp] : Player service has started successfully.");
    }
}