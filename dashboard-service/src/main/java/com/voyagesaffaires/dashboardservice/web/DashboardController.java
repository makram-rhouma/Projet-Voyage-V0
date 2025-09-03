package com.voyagesaffaires.dashboardservice.web;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

import java.util.Map;

@RestController
@RequestMapping("/dashboard")
public class DashboardController {
  @GetMapping("/overview")
  public Mono<Map<String,Object>> overview() {
    return Mono.just(Map.of(
        "nbVoyages", 24,
        "nbEntreprises", 5,
        "voyagesParDestination", Map.of("Paris", 10, "Berlin", 5),
        "tauxInvitations", 0.75
    ));
  }
}
