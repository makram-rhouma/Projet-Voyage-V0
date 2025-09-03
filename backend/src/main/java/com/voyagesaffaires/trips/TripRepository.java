package com.voyagesaffaires.trips;

import com.voyagesaffaires.users.Company;
import com.voyagesaffaires.users.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

public interface TripRepository extends JpaRepository<Trip, Long> {
    List<Trip> findByUser(User user);
    List<Trip> findByCompany(Company company);
    List<Trip> findByDestinationIgnoreCase(String destination);
    List<Trip> findByStartDateLessThanEqualAndEndDateGreaterThanEqual(LocalDate end, LocalDate start);
}
