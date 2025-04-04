package cz.fi.muni.pa165.finance.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Contact;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.servers.Server;
import org.springframework.context.annotation.Configuration;

@OpenAPIDefinition(
        info = @Info(
                title = "Finance API",
                version = "1.0.0",
                description = "REST API for managing budget of team, financial transactions",
                contact = @Contact(
                        name = "Roland Olejník",
                        email = "493313@muni.cz"
                )
        ),
        servers = {
                @Server(url = "http://localhost:8086", description = "Development server"),
                @Server(url = "https://TODO.com", description = "Production server")
        }
)
@Configuration
public class OpenApiConfig {
}