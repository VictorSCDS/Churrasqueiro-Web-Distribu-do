package com.churrasqueiro.cardapio.config;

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

    @Value ("${server.port:8082}")
    private String serverPort;

    @Bean 
    public OpenAPI cardapioOpenAPI(){
        return new OpenAPI()
        .info(new Info()
            .title("O Churrasqueiro - Cardápio Service API")
            .description("API REST do microsserviço de gestão de cardapio digital, produtos, categorias e disponibilidade.")
            .version ("1.0.0")
            .contact(new Contact()
                    .name("Equipe O Churrasqueiro")))
        .servers(List.of(
                new Server()
                    .url("http://localhost:" + serverPort)
                    .description("Servidor Local")
                )
        );
    }
}