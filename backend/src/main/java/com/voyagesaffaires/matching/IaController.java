package com.voyagesaffaires.matching;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.Map;

@RestController
@RequestMapping("/ia")
public class IaController {

    private final WebClient client;

    public IaController(@Value("${IA_BASE_URL:http://localhost:8000}") String baseUrl, WebClient.Builder builder) {
        this.client = builder.baseUrl(baseUrl).build();
    }

    @PostMapping("/chat")
    public ResponseEntity<Map> chat(@RequestBody Map<String, Object> body) {
        Map resp = client.post().uri("/ia/chat").contentType(MediaType.APPLICATION_JSON).bodyValue(body)
                .retrieve().bodyToMono(Map.class).block();
        return ResponseEntity.ok(resp);
    }
}
