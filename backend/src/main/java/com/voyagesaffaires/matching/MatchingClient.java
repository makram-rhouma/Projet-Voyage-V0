package com.voyagesaffaires.matching;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.BodyInserters;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.util.List;
import java.util.Map;

@Component
public class MatchingClient {

    private final WebClient webClient;

    public MatchingClient(@Value("${IA_BASE_URL:http://localhost:8000}") String baseUrl, WebClient.Builder builder) {
        this.webClient = builder.baseUrl(baseUrl).build();
    }

    public List<Map<String, Object>> match(Map<String, Object> trip, List<Map<String, Object>> candidates) {
        Map<String, Object> body = Map.of(
                "trip", trip,
                "candidates", candidates
        );
        Map<String, Object>[] resp = this.webClient.post()
                .uri("/ia/match")
                .contentType(MediaType.APPLICATION_JSON)
                .body(BodyInserters.fromValue(body))
                .retrieve()
                .bodyToMono(Map[].class)
                .onErrorResume(e -> Mono.just(new Map[0]))
                .block();
        return List.of(resp);
    }
}
