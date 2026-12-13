package com.churrasqueiro.gestao.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class OpenApiConfig {

    @Value("${server.port:8081}")
    private String serverPort;

    @Bean
    public OpenAPI gestaoOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("O Churrasqueiro — Gestão Service API")
                        .description("API REST do microsserviço de gestão de funcionários e autenticação.")
                        .version("1.0.0")
                        .contact(new Contact()
                                .name("Equipe O Churrasqueiro")))
                .servers(List.of(
                        new Server()
                                .url("http://localhost:" + serverPort)
                                .description("Servidor Local")
                ));
    }
}