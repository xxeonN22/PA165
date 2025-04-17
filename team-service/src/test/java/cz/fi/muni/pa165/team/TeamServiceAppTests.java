package cz.fi.muni.pa165.team;

import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(classes = TeamServiceApp.class)
@EntityScan(basePackages = "cz.fi.muni.pa165.data.model")
public class TeamServiceAppTests {
    @Test
    void contextLoads() {
    }
}