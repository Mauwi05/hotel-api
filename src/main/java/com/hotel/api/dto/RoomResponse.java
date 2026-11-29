package com.hotel.api.dto;

import java.math.BigDecimal;

public record RoomResponse(
        Long id,
        String roomNumber,
        String type,
        BigDecimal pricePerNight,
        Boolean available
) {}
