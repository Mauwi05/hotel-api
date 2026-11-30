package com.hotel.api.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

/**
 * Utilidad para crear y validar tokens JWT.
 * @Component la registra como bean para poder inyectarla en otras clases.
 */
@Component
public class JwtUtil {

    // Clave secreta con la que se firma el token (evita que se pueda falsificar).
    private final SecretKey key;

    // Duración del token en milisegundos.
    private final long expiration;

    /**
     * @Value inyecta valores desde application.properties:
     *   jwt.secret      -> texto de la clave
     *   jwt.expiration  -> duración en ms
     * La clave se convierte en una SecretKey HMAC válida para firmar.
     */
    public JwtUtil(@Value("${jwt.secret}") String secret,
                   @Value("${jwt.expiration}") long expiration) {
        this.key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        this.expiration = expiration;
    }

    /**
     * Genera un token JWT firmado.
     * El "subject" es el email del usuario, además se guardan fecha de
     * emisión y de expiración. El token se firma con la clave secreta.
     */
    public String generateToken(String email) {
        Date now = new Date();
        Date expiryDate = new Date(now.getTime() + expiration);

        return Jwts.builder()
                .subject(email)
                .issuedAt(now)
                .expiration(expiryDate)
                .signWith(key)
                .compact();
    }

    /** Extrae el email (subject) del token ya validado. */
    public String extractEmail(String token) {
        return parseClaims(token).getSubject();
    }

    /**
     * Comprueba si el token es válido (firma correcta y no expirado).
     * Si ocurre cualquier problema, Jwts lanza una excepción y devolvemos false.
     */
    public boolean isTokenValid(String token) {
        try {
            parseClaims(token);
            return true;
        } catch (JwtException | IllegalArgumentException ex) {
            return false;
        }
    }

    /**
     * Verifica la firma del token con la clave y devuelve sus "claims"
     * (datos internos: subject, expiración, etc.). Si la firma no coincide
     * o el token expiró, lanza excepción.
     */
    private Claims parseClaims(String token) {
        return Jwts.parser()
                .verifyWith(key)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }
}
