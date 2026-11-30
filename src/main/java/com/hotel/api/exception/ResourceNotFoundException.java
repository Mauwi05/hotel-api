package com.hotel.api.exception;

/**
 * Excepción que se lanza cuando un recurso (habitación, huésped, reserva...)
 * no existe. El GlobalExceptionHandler la convierte en HTTP 404 Not Found.
 */
public class ResourceNotFoundException extends RuntimeException {
    public ResourceNotFoundException(String message) {
        super(message);
    }
}
