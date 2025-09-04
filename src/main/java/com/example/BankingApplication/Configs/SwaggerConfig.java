package com.example.BankingApplication.Configs;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.servers.Server;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@OpenAPIDefinition(
//        info = @Info(
//                title = "Your API",
//                version = "v1",
//                description = "This is the API documentation for your service."
//        ),
        servers = {
                @Server(
                        url = "http://localhost:8080",
                        description = "Local Server"
                )
        }
)
public class SwaggerConfig {
    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .info(new io.swagger.v3.oas.models.info.Info()
                        .title("Core Banking Application API")
                        .version("v1")
                        .description("API documentation for the Core Banking Application")
                        .contact(new Contact()
                                .name("Support Team")
                                .email("support@corebank.com")
                        )

                );
    }
}
