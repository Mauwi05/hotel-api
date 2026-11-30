package com.hotel.api.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;
import java.util.List;

/**
 * DTO de entrada para crear una reserva (Maestro-Detalle).
 * Incluye los datos de la reserva y la lista de habitaciones (detalles).
 */
public record ReservationRequest(
        @NotNull(message = "Guest ID is required")
        Long guestId,

        @NotNull(message = "Check-in date is required")
        LocalDate checkInDate,

        @NotNull(message = "Check-out date is required")
        LocalDate checkOutDate,

        // @NotEmpty: la lista debe tener al menos un elemento.
        // @Valid: hace que también se validen los objetos internos de la lista
        // (las anotaciones de ReservationDetailRequest).
        @NotEmpty(message = "At least one room detail is required")
        @Valid
        List<ReservationDetailRequest> details
) {}
