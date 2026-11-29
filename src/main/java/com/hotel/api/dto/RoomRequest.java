package com.hotel.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.math.BigDecimal;

public record RoomRequest(
        @NotBlank(message = "Room number is required")
        String roomNumber,

        @NotBlank(message = "Room type is required")
        String type,

        @NotNull(message = "Price per night is required")
        @Positive(message = "Price per night must be greater than zero")
        BigDecimal pricePerNight,

        Boolean available
) {}
