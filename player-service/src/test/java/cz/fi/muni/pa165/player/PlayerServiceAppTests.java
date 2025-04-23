package cz.fi.muni.pa165.player;

import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(classes = PlayerServiceApp.class)
@EntityScan(basePackages = "cz.fi.muni.pa165.data.model")
public class PlayerServiceAppTests {
    @Test
    void contextLoads() {
    }
}