package com.voyagesaffaires.forumservice;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

@SpringBootApplication
@EnableDiscoveryClient
@io.swagger.v3.oas.annotations.OpenAPIDefinition(
    info = @io.swagger.v3.oas.annotations.info.Info(
        title = "Forum Service - Voyages & Affaires",
        version = "1.0.0",
        description = "Posts et réactions (like/dislike)"
    ),
    servers = {
        @io.swagger.v3.oas.annotations.servers.Server(url = "/api/forum")
    }
)
public class ForumServiceApplication {
  public static void main(String[] args) { SpringApplication.run(ForumServiceApplication.class, args); }
}
