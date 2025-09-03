package com.voyagesaffaires.tripservice.trips;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/internal/metrics")
public class TripMetricsController {
    private final TripRepository tripRepository;
    private final TripMatchRepository matchRepository;

    public TripMetricsController(TripRepository tripRepository, TripMatchRepository matchRepository) {
        this.tripRepository = tripRepository;
        this.matchRepository = matchRepository;
    }

    @GetMapping
    public Map<String, Object> overview() {
        Map<String, Object> res = new HashMap<>();
        long trips = tripRepository.count();
        long matches = matchRepository.count();
        res.put("trips", trips);
        res.put("matches", matches);
        // byDestination
        Map<String, Long> byDest = tripRepository.findAll().stream()
                .collect(Collectors.groupingBy(Trip::getDestination, Collectors.counting()));
        List<Map<String,Object>> byDestination = byDest.entrySet().stream()
                .map(e -> Map.<String,Object>of("name", e.getKey(), "value", e.getValue()))
                .toList();
        res.put("byDestination", byDestination);
        // byPurpose
        Map<String, Long> byPurp = tripRepository.findAll().stream()
                .collect(Collectors.groupingBy(t -> t.getPurpose().name(), Collectors.counting()));
        List<Map<String,Object>> byPurpose = byPurp.entrySet().stream()
                .map(e -> Map.<String,Object>of("name", e.getKey(), "value", e.getValue()))
                .toList();
        res.put("byPurpose", byPurpose);
        return res;
    }
}
