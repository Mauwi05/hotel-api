package com.hotel.api.security;

import com.hotel.api.entity.User;
import com.hotel.api.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * Inicializador de datos.
 * CommandLineRunner: Spring ejecuta su método run() una sola vez al arrancar
 * la aplicación. Se usa aquí para crear un usuario admin por defecto si no
 * existe todavía.
 */
@Component
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        // Solo crea el admin si no existe (evita duplicarlo en cada arranque).
        if (!userRepository.existsByEmail("admin@hotel.com")) {
            User admin = new User();
            admin.setEmail("admin@hotel.com");
            // Se guarda la contraseña cifrada con BCrypt, nunca en texto plano.
            admin.setPassword(passwordEncoder.encode("admin123"));
            admin.setRole("ROLE_ADMIN");
            userRepository.save(admin);
        }
    }
}
