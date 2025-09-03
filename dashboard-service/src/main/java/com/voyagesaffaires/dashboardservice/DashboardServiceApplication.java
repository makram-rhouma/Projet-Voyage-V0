package com.voyagesaffaires.dashboardservice;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

@SpringBootApplication
@EnableDiscoveryClient
@io.swagger.v3.oas.annotations.OpenAPIDefinition(
    info = @io.swagger.v3.oas.annotations.info.Info(
        title = "Dashboard Service - Voyages & Affaires",
        version = "1.0.0",
        description = "Agrégation de statistiques"
    ),
    servers = {
        @io.swagger.v3.oas.annotations.servers.Server(url = "/api/dashboard")
    }
)
public class DashboardServiceApplication {
  public static void main(String[] args) { SpringApplication.run(DashboardServiceApplication.class, args); }
}
