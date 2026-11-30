package com.hotel.api.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

/**
 * DTO de entrada para /api/auth/register y /api/auth/login.
 * Es un "record": clase inmutable de Java que genera automáticamente
 * constructor, getters (email(), password()), equals, hashCode y toString.
 * Sirve para transportar los datos del JSON del cuerpo de la petición.
 */
public record AuthRequest(
        // @NotBlank: no puede ser null ni vacío ni solo espacios.
        @NotBlank(message = "Email is required")
        // @Email: valida que tenga formato de correo.
        @Email(message = "Email format is invalid")
        String email,

        @NotBlank(message = "Password is required")
        String password
) {}
