package com.hotel.api.dto;

import java.math.BigDecimal;

/**
 * DTO de salida para un detalle de reserva.
 * Incluye datos "aplanados" de la habitación (id y número) para que el
 * cliente no tenga que hacer consultas adicionales.
 */
public record ReservationDetailResponse(
        Long id,
        Long roomId,
        String roomNumber,
        Integer nights,
        BigDecimal unitPrice,
        BigDecimal subtotal
) {}
