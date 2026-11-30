package com.hotel.api.repository;

import com.hotel.api.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

/**
 * Repositorio de usuarios. Hereda el CRUD estándar de JpaRepository.
 */
public interface UserRepository extends JpaRepository<User, Long> {

    // Busca un usuario por email. Optional representa que puede no existir,
    // obligando a manejar el caso "vacío" sin NullPointerException.
    Optional<User> findByEmail(String email);

    // Comprueba si ya existe un usuario con ese email (registro de usuarios).
    boolean existsByEmail(String email);
}
