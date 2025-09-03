package com.voyagesaffaires.trips;

import com.voyagesaffaires.matching.MatchingClient;
import com.voyagesaffaires.trips.dto.TripDtos;
import com.voyagesaffaires.users.Company;
import com.voyagesaffaires.users.User;
import com.voyagesaffaires.users.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.security.authentication.TestingAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

public class TripServiceTest {

    TripRepository tripRepository = mock(TripRepository.class);
    TripMatchRepository tripMatchRepository = mock(TripMatchRepository.class);
    UserRepository userRepository = mock(UserRepository.class);
    MatchingClient matchingClient = mock(MatchingClient.class);

    TripService service = new TripService(tripRepository, tripMatchRepository, userRepository, matchingClient);

    @BeforeEach
    void setup() {
        User u = new User();
        u.setId(1L);
        u.setUsername("u");
        Company c = new Company();
        c.setId(10L);
        u.setCompany(c);
        when(userRepository.findByUsernameIgnoreCase("u")).thenReturn(java.util.Optional.of(u));
        SecurityContextHolder.getContext().setAuthentication(new TestingAuthenticationToken("u", "n/a"));
    }

    @Test
    void create_trip_triggers_matching() {
        when(tripRepository.findAll()).thenReturn(List.of());
        when(matchingClient.match(any(), any())).thenReturn(List.of());

        TripDtos.CreateTripRequest req = new TripDtos.CreateTripRequest();
        req.destination = "Paris";
        req.startDate = LocalDate.now();
        req.endDate = LocalDate.now().plusDays(2);
        req.purpose = TripPurpose.SEMINAIRE;
        req.notes = "N/A";

        service.createTrip(req);

        verify(tripRepository, times(1)).save(any());
        verify(matchingClient, times(1)).match(any(), any());
    }
}
