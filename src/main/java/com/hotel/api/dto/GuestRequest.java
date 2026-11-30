package com.hotel.api.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

/**
 * DTO de entrada para crear o actualizar un huésped.
 * Las anotaciones de validación se ejecutan cuando el controlador recibe
 * el objeto con @Valid; si fallan, se responde 400 con los detalles.
 */
public record GuestRequest(
        @NotBlank(message = "First name is required")
        String firstName,

        @NotBlank(message = "Last name is required")
        String lastName,

        @NotBlank(message = "Email is required")
        @Email(message = "Email format is invalid")
        String email,

        @NotBlank(message = "Phone is required")
        String phone
) {}
