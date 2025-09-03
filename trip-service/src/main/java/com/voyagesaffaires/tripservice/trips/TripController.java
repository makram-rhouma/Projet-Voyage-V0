package com.voyagesaffaires.tripservice.trips;

import com.voyagesaffaires.tripservice.trips.dto.TripDtos;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import com.voyagesaffaires.tripservice.matching.MatchingClient;

@RestController
@RequestMapping("/trips")
public class TripController {
    private final TripServiceBean service;
    private final MatchingClient matchingClient;
    public TripController(TripServiceBean service, MatchingClient matchingClient) { this.service = service; this.matchingClient = matchingClient; }

    private static class AuthCtx {
        final Long uid; final Long cid;
        AuthCtx(Long uid, Long cid) { this.uid = uid; this.cid = cid; }
    }
    private AuthCtx ctx(Map<String,String> headers) {
        Long uid = headers.get("x-auth-uid") != null ? Long.valueOf(headers.get("x-auth-uid")) : null;
        Long cid = headers.get("x-auth-companyid") != null ? Long.valueOf(headers.get("x-auth-companyid")) : null;
        if (uid == null || cid == null) throw new SecurityException("Missing auth headers");
        return new AuthCtx(uid, cid);
    }

    @PostMapping
    public ResponseEntity<Map<String,Object>> create(@RequestHeader Map<String,String> headers, @Valid @RequestBody TripDtos.CreateTripRequest req) {
        var c = ctx(headers);
        Trip t = service.create(c.uid, c.cid, req);
        return ResponseEntity.ok(Map.of("id", t.getId()));
    }

    @GetMapping
    public ResponseEntity<List<Trip>> list(@RequestHeader Map<String,String> headers, @RequestParam(name="company", defaultValue = "false") boolean company) {
    var c = ctx(headers);
    return ResponseEntity.ok(company ? service.listCompany(c.cid) : service.listMine(c.uid));
    }

    // IA matching direct: POST /trips/match (proxied via Gateway en /api/trips/match)
    @PostMapping("/match")
    public ResponseEntity<List<Map<String,Object>>> match(@RequestBody Map<String,Object> body) {
        Map<String,Object> trip = (Map<String,Object>) body.get("trip");
        List<Map<String,Object>> candidates = (List<Map<String,Object>>) body.getOrDefault("candidates", List.of());
        return ResponseEntity.ok(matchingClient.match(trip, candidates));
    }
 
    @GetMapping("/{id}/matches")
    public ResponseEntity<List<TripMatch>> matches(@PathVariable Long id) { return ResponseEntity.ok(service.matches(id)); }

    @PutMapping("/{id}")
    public ResponseEntity<Trip> update(@RequestHeader Map<String,String> headers, @PathVariable Long id, @Valid @RequestBody TripDtos.CreateTripRequest req) {
        var c = ctx(headers); return ResponseEntity.ok(service.update(c.uid, c.cid, id, req)); }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@RequestHeader Map<String,String> headers, @PathVariable Long id) {
        var c = ctx(headers); service.delete(c.uid, c.cid, id); return ResponseEntity.noContent().build(); }
}
