package com.hotel.api.dto;

/**
 * DTO de salida para las respuestas de autenticación.
 * Devuelve el token JWT y datos básicos del usuario autenticado.
 */
public record AuthResponse(
        String token,   // JWT que el cliente debe enviar en "Authorization: Bearer <token>"
        String email,   // Email del usuario
        String role     // Rol asignado (ej. ROLE_USER / ROLE_ADMIN)
) {}
