package com.hotel.api.controller;

import com.hotel.api.dto.AuthRequest;
import com.hotel.api.dto.AuthResponse;
import com.hotel.api.entity.User;
import com.hotel.api.exception.BusinessException;
import com.hotel.api.repository.UserRepository;
import com.hotel.api.security.JwtUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

/**
 * Controlador REST de autenticación.
 * Expone:
 *   POST /api/auth/register -> crear cuenta y devolver token
 *   POST /api/auth/login    -> validar credenciales y devolver token
 * @RestController combina @Controller + @ResponseBody: los objetos
 * devueltos se serializan automáticamente a JSON.
 * @RequestMapping fija la ruta base "/api/auth" para todos sus endpoints.
 */
@RestController
@RequestMapping("/api/auth")
@Tag(name = "Authentication", description = "Endpoints for user registration and JWT login")
public class AuthController {

    // Dependencias inyectadas por constructor:
    private final AuthenticationManager authenticationManager; // valida email+password en el login
    private final UserRepository userRepository;               // acceso a la tabla de usuarios
    private final PasswordEncoder passwordEncoder;             // cifra contraseñas con BCrypt
    private final JwtUtil jwtUtil;                             // genera tokens JWT

    public AuthController(AuthenticationManager authenticationManager,
                          UserRepository userRepository,
                          PasswordEncoder passwordEncoder,
                          JwtUtil jwtUtil) {
        this.authenticationManager = authenticationManager;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil = jwtUtil;
    }

    @Operation(summary = "Register a new user", description = "Creates a new user account and returns a JWT token")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "User registered successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid input data or email already registered")
    })
    // POST /api/auth/register: crea un usuario nuevo y le devuelve un token.
    @PostMapping("/register")
    public ResponseEntity<AuthResponse> register(
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "New user credentials",
                    required = true,
                    content = @Content(
                            mediaType = "application/json",
                            examples = @ExampleObject(
                                    name = "Register Example",
                                    value = """
                                            {
                                              "email": "recepcion@hotel.com",
                                              "password": "password123"
                                            }
                                            """
                            )
                    )
            )
            @Valid @RequestBody AuthRequest request) {
        // Regla de negocio: el email no puede estar ya registrado.
        if (userRepository.existsByEmail(request.email())) {
            throw new BusinessException("Email is already registered: " + request.email());
        }

        // Crear el usuario; la contraseña se guarda cifrada (hash BCrypt).
        User user = new User();
        user.setEmail(request.email());
        user.setPassword(passwordEncoder.encode(request.password()));
        user.setRole("ROLE_USER");
        userRepository.save(user);

        // Generar el JWT y devolver 201 Created con el token.
        String token = jwtUtil.generateToken(user.getEmail());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new AuthResponse(token, user.getEmail(), user.getRole()));
    }

    @Operation(summary = "Authenticate user", description = "Validates credentials and returns a JWT token to authorize protected endpoints")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Authentication successful"),
            @ApiResponse(responseCode = "401", description = "Invalid email or password")
    })
    // POST /api/auth/login: valida las credenciales y devuelve un token.
    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "User credentials (default admin pre-loaded)",
                    required = true,
                    content = @Content(
                            mediaType = "application/json",
                            examples = @ExampleObject(
                                    name = "Admin Login",
                                    value = """
                                            {
                                              "email": "admin@hotel.com",
                                              "password": "admin123"
                                            }
                                            """
                            )
                    )
            )
            @Valid @RequestBody AuthRequest request) {
        // authenticate() consulta el usuario (CustomUserDetailsService) y compara
        // la contraseña con BCrypt. Si son incorrectas lanza BadCredentialsException
        // (que GlobalExceptionHandler traduce a 401).
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.email(), request.password())
        );

        // Credenciales válidas: recuperar el usuario y generar el token.
        User user = userRepository.findByEmail(request.email()).orElseThrow();
        String token = jwtUtil.generateToken(user.getEmail());
        return ResponseEntity.ok(new AuthResponse(token, user.getEmail(), user.getRole()));
    }
}
