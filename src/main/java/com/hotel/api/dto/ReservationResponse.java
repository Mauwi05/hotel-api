package com.hotel.api.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * DTO de salida para una reserva completa (maestro + lista de detalles).
 */
public record ReservationResponse(
        Long id,
        Long guestId,
        String guestName,            // Nombre completo del huésped (nombre + apellido)
        LocalDate checkInDate,
        LocalDate checkOutDate,
        String status,
        BigDecimal totalAmount,
        List<ReservationDetailResponse> details  // Detalles anidados dentro de la reserva
) {}
