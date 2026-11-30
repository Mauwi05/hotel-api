package com.hotel.api.exception;

/**
 * Excepción para errores de reglas de negocio (ej. email duplicado,
 * fechas inválidas). Extiende RuntimeException (no comprobada) y el
 * GlobalExceptionHandler la traduce a una respuesta HTTP 400.
 */
public class BusinessException extends RuntimeException {
    public BusinessException(String message) {
        super(message); // Guarda el mensaje que se enviará al cliente.
    }
}
