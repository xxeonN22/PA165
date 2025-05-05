package cz.fi.muni.pa165.finance;

import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

@Slf4j
@SpringBootApplication(
        scanBasePackages = {
                "cz.fi.muni.pa165.finance",
                "cz.fi.muni.pa165.rest"
        })
@EnableFeignClients
public class FinanceServiceApp {
    public static void main(String[] args) {
        SpringApplication.run(FinanceServiceApp.class, args);
        log.info("[FinanceServiceApp] Finance service has started successfully.");
    }
}