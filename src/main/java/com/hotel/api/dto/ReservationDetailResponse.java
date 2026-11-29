package com.hotel.api.dto;

import java.math.BigDecimal;

public record ReservationDetailResponse(
        Long id,
        Long roomId,
        String roomNumber,
        Integer nights,
        BigDecimal unitPrice,
        BigDecimal subtotal
) {}
