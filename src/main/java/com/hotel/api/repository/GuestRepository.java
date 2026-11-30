package com.hotel.api.repository;

import com.hotel.api.entity.Guest;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Repositorio de huéspedes. Hereda el CRUD estándar de JpaRepository.
 */
public interface GuestRepository extends JpaRepository<Guest, Long> {

    // Verifica si ya existe un huésped con ese email (evita duplicados).
    boolean existsByEmail(String email);
}
