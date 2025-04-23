package cz.fi.muni.pa165.team;

import cz.fi.muni.pa165.team.data.EuropeChampionsLeague;
import cz.fi.muni.pa165.team.data.Team;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.cloud.openfeign.EnableFeignClients;

@Slf4j
@SpringBootApplication
//        (scanBasePackages = {
//        "cz.fi.muni.pa165.team",
//        "cz.fi.muni.pa165.rest"
//})
@EnableFeignClients
//@EntityScan(basePackageClasses = {Team.class, EuropeChampionsLeague.class})
public class TeamServiceApp {
    public static void main(String[] args) {
        SpringApplication.run(TeamServiceApp.class, args);
        log.info("[TeamServiceApp] Team service has started successfully.");
    }
}