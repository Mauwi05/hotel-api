package com.hotel.api.repository;

import com.hotel.api.entity.Reservation;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

/**
 * Repositorio de reservas. Hereda el CRUD estándar de JpaRepository.
 */
public interface ReservationRepository extends JpaRepository<Reservation, Long> {

    // Query method derivado: busca todas las reservas cuyo huésped tenga
    // el id indicado -> WHERE guest_id = ?
    // (no está en uso actualmente, pero queda disponible).
    List<Reservation> findByGuestId(Long guestId);
}
