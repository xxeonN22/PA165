package cz.fi.muni.pa165.game.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Contact;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.servers.Server;
import org.springframework.context.annotation.Configuration;

@OpenAPIDefinition(
        info = @Info(
                title = "Game API",
                version = "1.0.0",
                description = "REST API for managing games, simulating matches and storing results",
                contact = @Contact(
                        name = "Radim Stejskal",
                        email = "514102@mail.muni.cz"
                )
        ),
        servers = {
                @Server(url = "http://localhost:8083", description = "Development server"),
                @Server(url = "https://TODO.com", description = "Production server")
        }
)
@Configuration
public class OpenApiConfig {
}