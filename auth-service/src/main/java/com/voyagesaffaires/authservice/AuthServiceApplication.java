package com.voyagesaffaires.authservice;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

@SpringBootApplication
@EnableDiscoveryClient
@io.swagger.v3.oas.annotations.OpenAPIDefinition(
    info = @io.swagger.v3.oas.annotations.info.Info(
        title = "Auth Service - Voyages & Affaires",
        version = "1.0.0",
        description = "Gestion des utilisateurs, entreprises et rôles (ADMIN, ENTREPRISE, EMPLOYE)"
    ),
    servers = {
        @io.swagger.v3.oas.annotations.servers.Server(url = "/api/auth")
    }
)
public class AuthServiceApplication {
  public static void main(String[] args) { SpringApplication.run(AuthServiceApplication.class, args); }
}
