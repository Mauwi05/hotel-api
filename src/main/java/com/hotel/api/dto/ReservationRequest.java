package com.hotel.api.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;
import java.util.List;

public record ReservationRequest(
        @NotNull(message = "Guest ID is required")
        Long guestId,

        @NotNull(message = "Check-in date is required")
        LocalDate checkInDate,

        @NotNull(message = "Check-out date is required")
        LocalDate checkOutDate,

        @NotEmpty(message = "At least one room detail is required")
        @Valid
        List<ReservationDetailRequest> details
) {}
