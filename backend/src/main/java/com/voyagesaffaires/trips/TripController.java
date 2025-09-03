package com.voyagesaffaires.trips;

import com.voyagesaffaires.trips.dto.TripDtos;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/trips")
public class TripController {

    private final TripService tripService;

    public TripController(TripService tripService) { this.tripService = tripService; }

    @PostMapping
    @Operation(summary = "Create a trip and trigger matching")
    public ResponseEntity<Map<String, Object>> create(@Valid @RequestBody TripDtos.CreateTripRequest req) {
        Trip t = tripService.createTrip(req);
        return ResponseEntity.ok(Map.of("id", t.getId()));
    }

    @GetMapping
    @Operation(summary = "List trips: mine or company")
    public ResponseEntity<List<Trip>> list(
            @RequestParam(name = "company", required = false, defaultValue = "false") boolean company,
            @RequestParam(name = "destination", required = false) String destination) {
        var list = company ? tripService.listCompany() : tripService.listMine();
        if (destination != null && !destination.isBlank()) {
            list = list.stream().filter(t -> t.getDestination().equalsIgnoreCase(destination)).toList();
        }
        return ResponseEntity.ok(list);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get trip by id")
    public ResponseEntity<Trip> get(@PathVariable Long id) {
        return ResponseEntity.ok(tripService.getById(id));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update a trip (ownership enforced)")
    public ResponseEntity<Trip> update(@PathVariable Long id, @Valid @RequestBody TripDtos.CreateTripRequest req) {
        return ResponseEntity.ok(tripService.update(id, req));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a trip (ownership enforced)")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        tripService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}/matches")
    public ResponseEntity<List<Map<String, Object>>> matches(@PathVariable Long id) {
        var matches = tripService.getMatches(id).stream().map(m -> Map.of(
                "id", m.getId(),
                "matchedTripId", m.getMatchedTrip().getId(),
                "score", m.getScore()
        )).toList();
        return ResponseEntity.ok(matches);
    }
}
