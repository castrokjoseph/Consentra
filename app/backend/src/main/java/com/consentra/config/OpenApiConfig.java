package com.consentra.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class OpenApiConfig {

    @Value("${server.port:8080}")
    private String serverPort;

    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Consentra API")
                        .version("1.0.0")
                        .description("Consentra - Consistency Tracking Platform API Documentation")
                        .contact(new Contact()
                                .name("Consentra Team")
                                .email("support@consentra.app"))
                        .license(new License()
                                .name("Private")
                                .url("https://consentra.app")))
                .servers(List.of(
                        new Server().url("http://localhost:" + serverPort + "/api").description("Local Development"),
                        new Server().url("https://api.consentra.app").description("Production")))
                .components(new Components()
                        .addSecuritySchemes("bearerAuth", new SecurityScheme()
                                .type(SecurityScheme.Type.HTTP)
                                .scheme("bearer")
                                .bearerFormat("JWT")
                                .description("JWT token from Clerk authentication")))
                .addSecurityItem(new SecurityRequirement().addList("bearerAuth"));
    }
}
