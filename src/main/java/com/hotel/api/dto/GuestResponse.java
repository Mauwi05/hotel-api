package com.hotel.api.dto;

/**
 * DTO de salida para un huésped.
 * Se usa para no exponer directamente la entidad JPA y controlar
 * exactamente qué campos se devuelven al cliente.
 */
public record GuestResponse(
        Long id,
        String firstName,
        String lastName,
        String email,
        String phone
) {}
