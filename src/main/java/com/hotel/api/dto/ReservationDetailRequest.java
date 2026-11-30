package com.hotel.api.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

/**
 * DTO de entrada para cada detalle (habitación) dentro de una reserva.
 */
public record ReservationDetailRequest(
        @NotNull(message = "Room ID is required")
        Long roomId,

        @NotNull(message = "Nights is required")
        // @Positive: debe ser al menos 1 noche.
        @Positive(message = "Nights must be at least 1")
        Integer nights
) {}
