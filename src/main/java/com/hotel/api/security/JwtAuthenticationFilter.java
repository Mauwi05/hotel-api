package com.hotel.api.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/**
 * Filtro que se ejecuta UNA vez por cada petición HTTP (OncePerRequestFilter).
 * Su tarea: leer el token JWT del header "Authorization", validarlo y, si es
 * correcto, registrar al usuario como autenticado en el SecurityContext.
 * Se ejecuta ANTES de los controladores.
 */
@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtUtil jwtUtil;
    private final CustomUserDetailsService userDetailsService;

    public JwtAuthenticationFilter(JwtUtil jwtUtil, CustomUserDetailsService userDetailsService) {
        this.jwtUtil = jwtUtil;
        this.userDetailsService = userDetailsService;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {

        // 1) Leer el header "Authorization" (formato esperado: "Bearer <token>").
        String authHeader = request.getHeader("Authorization");

        // 2) Solo continuar si empieza con "Bearer ".
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            // substring(7) quita la palabra "Bearer " y deja solo el token.
            String token = authHeader.substring(7);

            // 3) Validar firma/expiración y que aún no haya autenticación previa.
            if (jwtUtil.isTokenValid(token)
                    && SecurityContextHolder.getContext().getAuthentication() == null) {
                String email = jwtUtil.extractEmail(token);

                // 4) Cargar los datos/roles del usuario desde la base de datos.
                UserDetails userDetails = userDetailsService.loadUserByUsername(email);

                // 5) Crear el objeto de autenticación con sus permisos.
                UsernamePasswordAuthenticationToken authToken =
                        new UsernamePasswordAuthenticationToken(
                                userDetails, null, userDetails.getAuthorities());
                authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));

                // 6) Guardar la autenticación en el contexto de seguridad.
                // A partir de aquí, la petición se considera "logeada".
                SecurityContextHolder.getContext().setAuthentication(authToken);
            }
        }

        // 7) Dejar que la petición siga su curso (siguiente filtro/controlador).
        filterChain.doFilter(request, response);
    }
}
