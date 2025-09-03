package com.voyagesaffaires.trips.dto;

import com.voyagesaffaires.trips.TripPurpose;
import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public class TripDtos {
    public static class CreateTripRequest {
        @NotBlank public String destination;
        @NotNull @FutureOrPresent public LocalDate startDate;
        @NotNull public LocalDate endDate;
        @NotNull public TripPurpose purpose;
        public String notes;
    }

    public static class TripResponse {
        public Long id;
        public String destination;
        public LocalDate startDate;
        public LocalDate endDate;
        public TripPurpose purpose;
        public String notes;
        public Long userId;
        public Long companyId;
    }

    public static class MatchResponse {
        public Long matchedTripId;
        public double score;
    }
}
