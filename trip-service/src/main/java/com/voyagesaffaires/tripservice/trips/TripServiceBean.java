package com.voyagesaffaires.tripservice.trips;

import com.voyagesaffaires.tripservice.matching.MatchingClient;
import com.voyagesaffaires.tripservice.trips.dto.TripDtos;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

@Service
public class TripServiceBean {
    private final TripRepository tripRepository;
    private final TripMatchRepository matchRepository;
    private final MatchingClient matchingClient;

    public TripServiceBean(TripRepository tripRepository, TripMatchRepository matchRepository, MatchingClient matchingClient) {
        this.tripRepository = tripRepository;
        this.matchRepository = matchRepository;
        this.matchingClient = matchingClient;
    }

    @Transactional
    public Trip create(Long userId, Long companyId, TripDtos.CreateTripRequest req) {
        Trip t = new Trip();
        t.setUserId(userId); t.setCompanyId(companyId);
        t.setDestination(req.destination); t.setStartDate(req.startDate); t.setEndDate(req.endDate);
        t.setPurpose(req.purpose); t.setNotes(req.notes);
        tripRepository.save(t);
        // Candidates: other trips
        List<Trip> candidates = tripRepository.findAll().stream().filter(x -> !Objects.equals(x.getId(), t.getId())).toList();
        Map<String,Object> tripPayload = Map.of(
                "destination", t.getDestination(),
                "startDate", t.getStartDate().toString(),
                "endDate", t.getEndDate().toString(),
                "purpose", t.getPurpose().name(),
                "companyDomain", ""
        );
        List<Map<String,Object>> candidatePayloads = candidates.stream().map(c -> Map.<String,Object>of(
                "id", c.getId(),
                "destination", c.getDestination(),
                "startDate", c.getStartDate().toString(),
                "endDate", c.getEndDate().toString(),
                "purpose", c.getPurpose().name(),
                "companyDomain", ""
        )).toList();
        List<Map<String,Object>> matches = matchingClient.match(tripPayload, candidatePayloads);
        for (Map<String,Object> m : matches) {
            Long matchedId = ((Number)m.get("tripId")).longValue();
            double score = ((Number)m.get("score")).doubleValue();
            if (score >= 0.5) {
                TripMatch tm = new TripMatch(); tm.setTripId(t.getId()); tm.setMatchedTripId(matchedId); tm.setScore(score);
                matchRepository.save(tm);
            }
        }
        return t;
    }

    public List<Trip> listMine(Long userId) { return tripRepository.findByUserId(userId); }
    public List<Trip> listCompany(Long companyId) { return tripRepository.findByCompanyId(companyId); }
    public List<TripMatch> matches(Long tripId) { return matchRepository.findByTripId(tripId); }

    @Transactional public Trip update(Long userId, Long companyId, Long id, TripDtos.CreateTripRequest req) {
        Trip t = tripRepository.findById(id).orElseThrow();
        if (!t.getUserId().equals(userId) && !t.getCompanyId().equals(companyId)) throw new SecurityException("Forbidden");
        t.setDestination(req.destination); t.setStartDate(req.startDate); t.setEndDate(req.endDate);
        t.setPurpose(req.purpose); t.setNotes(req.notes);
        return tripRepository.save(t);
    }

    @Transactional public void delete(Long userId, Long companyId, Long id) {
        Trip t = tripRepository.findById(id).orElseThrow();
        if (!t.getUserId().equals(userId) && !t.getCompanyId().equals(companyId)) throw new SecurityException("Forbidden");
        tripRepository.delete(t);
    }
}
