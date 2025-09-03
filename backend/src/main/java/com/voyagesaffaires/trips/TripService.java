package com.voyagesaffaires.trips;

import com.voyagesaffaires.matching.MatchingClient;
import com.voyagesaffaires.trips.dto.TripDtos;
import com.voyagesaffaires.users.User;
import com.voyagesaffaires.users.UserRepository;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class TripService {

    private final TripRepository tripRepository;
    private final TripMatchRepository tripMatchRepository;
    private final UserRepository userRepository;
    private final MatchingClient matchingClient;

    public TripService(TripRepository tripRepository, TripMatchRepository tripMatchRepository, UserRepository userRepository, MatchingClient matchingClient) {
        this.tripRepository = tripRepository;
        this.tripMatchRepository = tripMatchRepository;
        this.userRepository = userRepository;
        this.matchingClient = matchingClient;
    }

    private User currentUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        return userRepository.findByUsernameIgnoreCase(auth.getName()).orElseThrow();
    }

    @Transactional
    public Trip createTrip(TripDtos.CreateTripRequest req) {
        User u = currentUser();
        Trip t = new Trip();
        t.setUser(u);
        t.setCompany(u.getCompany());
        t.setDestination(req.destination);
        t.setStartDate(req.startDate);
        t.setEndDate(req.endDate);
        t.setPurpose(req.purpose);
        t.setNotes(req.notes);
        tripRepository.save(t);

        // Build candidates = other trips (exclude this one)
        List<Trip> candidates = tripRepository.findAll().stream()
                .filter(x -> !Objects.equals(x.getId(), t.getId()))
                .toList();
        // Map to AI format
        Map<String, Object> tripPayload = Map.of(
                "destination", t.getDestination(),
                "startDate", t.getStartDate().toString(),
                "endDate", t.getEndDate().toString(),
                "purpose", t.getPurpose().name(),
                "companyDomain", Optional.ofNullable(t.getCompany()).map(c -> c.getDomainActivity()).orElse(null)
        );
        List<Map<String, Object>> candidatePayloads = candidates.stream().map(c -> Map.of(
                "id", c.getId(),
                "destination", c.getDestination(),
                "startDate", c.getStartDate().toString(),
                "endDate", c.getEndDate().toString(),
                "purpose", c.getPurpose().name(),
                "companyDomain", Optional.ofNullable(c.getCompany()).map(cc -> cc.getDomainActivity()).orElse(null)
        )).collect(Collectors.toList());

        List<Map<String, Object>> matches = matchingClient.match(tripPayload, candidatePayloads);
        for (Map<String, Object> m : matches) {
            Long matchedId = ((Number) m.get("tripId")).longValue();
            double score = ((Number) m.get("score")).doubleValue();
            TripMatch tm = new TripMatch();
            tm.setTrip(t);
            tripRepository.findById(matchedId).ifPresent(mt -> tm.setMatchedTrip(mt));
            tm.setScore(score);
            if (tm.getMatchedTrip() != null && score >= 0.5) {
                tripMatchRepository.save(tm);
            }
        }

        return t;
    }

    public List<Trip> listMine() {
        return tripRepository.findByUser(currentUser());
    }

    public List<Trip> listCompany() {
        User u = currentUser();
        return tripRepository.findByCompany(u.getCompany());
    }

    public Trip getById(Long id) {
        Trip t = tripRepository.findById(id).orElseThrow();
        enforceReadAccess(t);
        return t;
    }

    @Transactional
    public Trip update(Long id, TripDtos.CreateTripRequest req) {
        Trip t = tripRepository.findById(id).orElseThrow();
        enforceWriteAccess(t);
        t.setDestination(req.destination);
        t.setStartDate(req.startDate);
        t.setEndDate(req.endDate);
        t.setPurpose(req.purpose);
        t.setNotes(req.notes);
        return tripRepository.save(t);
    }

    @Transactional
    public void delete(Long id) {
        Trip t = tripRepository.findById(id).orElseThrow();
        enforceWriteAccess(t);
        tripRepository.delete(t);
    }

    private void enforceReadAccess(Trip t) {
        User u = currentUser();
        if (t.getUser().getId().equals(u.getId())) return;
        if (u.getCompany() != null && t.getCompany() != null && u.getCompany().getId().equals(t.getCompany().getId())) return;
        throw new SecurityException("Forbidden");
    }

    private void enforceWriteAccess(Trip t) {
        User u = currentUser();
        if (t.getUser().getId().equals(u.getId())) return;
        // ENTREPRISE users can edit company trips
        if (u.getCompany() != null && t.getCompany() != null && u.getCompany().getId().equals(t.getCompany().getId())) return;
        throw new SecurityException("Forbidden");
    }

    public List<TripMatch> getMatches(Long tripId) {
        return tripMatchRepository.findByTripId(tripId);
    }
}
