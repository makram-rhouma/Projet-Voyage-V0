package com.voyagesaffaires.tripservice.trips.dto;

import com.voyagesaffaires.tripservice.trips.TripPurpose;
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
}
