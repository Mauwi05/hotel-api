package com.hotel.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.math.BigDecimal;

/**
 * DTO de entrada para crear o actualizar una habitación.
 */
public record RoomRequest(
        @NotBlank(message = "Room number is required")
        String roomNumber,

        @NotBlank(message = "Room type is required")
        String type,

        @NotNull(message = "Price per night is required")
        // @Positive: el valor debe ser mayor que 0.
        @Positive(message = "Price per night must be greater than zero")
        BigDecimal pricePerNight,

        // No lleva validación: es opcional. Si llega null, el servicio
        // decide el valor por defecto (true al crear, no cambiar al actualizar).
        Boolean available
) {}
