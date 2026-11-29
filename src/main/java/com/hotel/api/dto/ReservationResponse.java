package com.hotel.api.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record ReservationResponse(
        Long id,
        Long guestId,
        String guestName,
        LocalDate checkInDate,
        LocalDate checkOutDate,
        String status,
        BigDecimal totalAmount,
        List<ReservationDetailResponse> details
) {}
