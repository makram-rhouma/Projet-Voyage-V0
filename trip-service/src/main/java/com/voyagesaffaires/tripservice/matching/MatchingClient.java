package com.voyagesaffaires.tripservice.matching;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.List;
import java.util.Map;

@Component
public class MatchingClient {
    private final WebClient client;
    public MatchingClient(@Value("${IA_BASE_URL:http://ia:8000}") String baseUrl, WebClient.Builder builder) {
        this.client = builder.baseUrl(baseUrl).build();
    }
    public List<Map<String,Object>> match(Map<String,Object> trip, List<Map<String,Object>> candidates) {
        Map<String,Object> body = Map.of("trip", trip, "candidates", candidates);
        Map<String,Object>[] res = client.post().uri("/ia/match").contentType(MediaType.APPLICATION_JSON).bodyValue(body)
                .retrieve().bodyToMono(Map[].class).blockOptional().orElse(new Map[0]);
        return List.of(res);
    }
}
