package cz.fi.muni.pa165.team.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Contact;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.servers.Server;
import org.springframework.context.annotation.Configuration;

@OpenAPIDefinition(
        info = @Info(
                title = "Team API",
                version = "1.0.0",
                description = "REST API for managing teams, leagues, managers..",
                contact = @Contact(
                        name = "Samuel Tuka",
                        email = "samuel.tuka@inqool.cz"
                )
        ),
        servers = {
                @Server(url = "http://localhost:8081", description = "Development server"),
                @Server(url = "https://TODO.com", description = "Production server")
        }
)
@Configuration
public class OpenApiConfig {
}