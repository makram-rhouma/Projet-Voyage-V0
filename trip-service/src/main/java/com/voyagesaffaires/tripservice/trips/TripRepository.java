package com.voyagesaffaires.tripservice.trips;

import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

public interface TripRepository extends JpaRepository<Trip, Long> {
    List<Trip> findByUserId(Long userId);
    List<Trip> findByCompanyId(Long companyId);
    List<Trip> findByDestinationIgnoreCase(String destination);
    List<Trip> findByStartDateLessThanEqualAndEndDateGreaterThanEqual(LocalDate end, LocalDate start);
}
