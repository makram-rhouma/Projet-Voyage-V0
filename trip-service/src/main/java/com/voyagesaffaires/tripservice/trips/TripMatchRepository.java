package com.voyagesaffaires.tripservice.trips;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface TripMatchRepository extends JpaRepository<TripMatch, Long> {
    List<TripMatch> findByTripId(Long tripId);
}
