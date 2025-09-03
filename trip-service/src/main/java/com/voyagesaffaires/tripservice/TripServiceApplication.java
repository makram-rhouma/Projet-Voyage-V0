package com.voyagesaffaires.tripservice;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

@SpringBootApplication
@EnableDiscoveryClient
@io.swagger.v3.oas.annotations.OpenAPIDefinition(
    info = @io.swagger.v3.oas.annotations.info.Info(
        title = "Trip Service - Voyages & Affaires",
        version = "1.0.0",
        description = "Gestion des voyages et intégration IA (matching)"
    ),
    servers = {
        @io.swagger.v3.oas.annotations.servers.Server(url = "/api/trips")
    }
)
public class TripServiceApplication {
  public static void main(String[] args) { SpringApplication.run(TripServiceApplication.class, args); }
}
