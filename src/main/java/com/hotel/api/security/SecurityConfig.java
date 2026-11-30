package com.hotel.api.security;

import jakarta.servlet.http.HttpServletResponse;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

/**
 * Configuración central de Spring Security.
 * Define qué rutas son públicas, cuáles requieren autenticación, cómo se
 * manejan los errores 401/403 y registra el filtro JWT.
 */
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;

    public SecurityConfig(JwtAuthenticationFilter jwtAuthenticationFilter) {
        this.jwtAuthenticationFilter = jwtAuthenticationFilter;
    }

    /**
     * @Bean SecurityFilterChain: es la cadena de filtros de seguridad.
     * Aquí se decide quién puede acceder a cada endpoint.
     */
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                // Desactivar CSRF: no hace falta con APIs stateless que usan JWT.
                .csrf(AbstractHttpConfigurer::disable)

                // Sin sesiones en servidor: cada petición se autentica con su token
                // (STATELESS). Es lo típico en APIs REST con JWT.
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))

                // Reglas de autorización según la URL:
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(
                                "/api/auth/**",      // login y registro: públicos
                                "/swagger-ui/**",    // interfaz Swagger: pública
                                "/swagger-ui.html",
                                "/v3/api-docs/**"    // documentación OpenAPI: pública
                        ).permitAll()
                        // Cualquier otra ruta requiere estar autenticado.
                        .anyRequest().authenticated()
                )

                // Manejo de errores de seguridad con respuestas JSON propias:
                .exceptionHandling(ex -> ex
                        // 401 cuando no hay token o es inválido.
                        .authenticationEntryPoint((request, response, authException) -> {
                            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                            response.setContentType("application/json");
                            response.getWriter().write(
                                    "{\"status\":401,\"error\":\"Unauthorized\",\"message\":\"Authentication required. Please provide a valid JWT token.\"}"
                            );
                        })
                        // 403 cuando el usuario está autenticado pero sin permisos.
                        .accessDeniedHandler((request, response, accessDeniedException) -> {
                            response.setStatus(HttpServletResponse.SC_FORBIDDEN);
                            response.setContentType("application/json");
                            response.getWriter().write(
                                    "{\"status\":403,\"error\":\"Forbidden\",\"message\":\"You do not have permission to access this resource.\"}"
                            );
                        })
                )

                // Registrar nuestro filtro JWT ANTES del filtro de usuario/contraseña
                // estándar, para autenticar por token en cada petición.
                .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    /**
     * Codificador de contraseñas: BCrypt (hash con salt, seguro y con
     * comparación lenta a propósito). Se usa al registrar usuarios y en el login.
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    /**
     * AuthenticationManager: componente que valida email+contraseña en el login
     * usando UserDetailsService + PasswordEncoder. Se expone como bean para
     * poder inyectarlo en AuthController.
     */
    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }
}
