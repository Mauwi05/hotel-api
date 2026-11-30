package com.hotel.api.dto;

import java.math.BigDecimal;

/**
 * DTO de salida para una habitación.
 */
public record RoomResponse(
        Long id,
        String roomNumber,
        String type,
        BigDecimal pricePerNight,
        Boolean available
) {}
