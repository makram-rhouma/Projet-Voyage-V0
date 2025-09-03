package com.voyagesaffaires.dashboardservice.web;

import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestClient;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/metrics")
public class MetricsController {
    private final RestClient client;
    public MetricsController(RestClient.Builder builder) { this.client = builder.build(); }

    @GetMapping(value = "/overview", produces = MediaType.APPLICATION_JSON_VALUE)
    public Map<String, Object> overview() {
        Map<String, Object> res = new HashMap<>();
        Map trips = client.get().uri("http://trip-service:8082/internal/metrics")
                .retrieve().body(Map.class);
        if (trips == null) trips = Map.of();
        Map invs = client.get().uri("http://auth-service:8081/auth/_metrics/invitations")
                .retrieve().body(Map.class);
        if (invs == null) invs = Map.of();
        long tripsCount = ((Number)trips.getOrDefault("trips", 0)).longValue();
        long matchesCount = ((Number)trips.getOrDefault("matches", 0)).longValue();
        long invitations = ((Number)invs.getOrDefault("invitations", 0)).longValue();
        long accepted = ((Number)invs.getOrDefault("accepted", 0)).longValue();
        double rate = invitations != 0 ? (double)accepted / invitations : 0.0;
        res.put("kpis", Map.of("trips", tripsCount, "matches", matchesCount, "invitations", invitations, "invitationAcceptanceRate", rate));
        res.put("byDestination", (List<Object>) trips.getOrDefault("byDestination", List.of()));
        res.put("byPurpose", (List<Object>) trips.getOrDefault("byPurpose", List.of()));
        return res;
    }
}
