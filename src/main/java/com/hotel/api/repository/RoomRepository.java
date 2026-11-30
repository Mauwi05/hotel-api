package com.hotel.api.repository;

import com.hotel.api.entity.Room;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Repositorio de habitaciones.
 * Al heredar de JpaRepository<Room, Long> Spring Data JPA genera
 * automáticamente la implementación con operaciones CRUD:
 *   save, findAll, findById, existsById, deleteById, count, etc.
 * El segundo parámetro (Long) es el tipo de la clave primaria.
 */
public interface RoomRepository extends JpaRepository<Room, Long> {

    // "Query method": Spring genera el SQL a partir del nombre del método.
    // existsByRoomNumber -> SELECT COUNT(*) ... WHERE room_number = ?
    // Devuelve true si ya existe una habitación con ese número.
    boolean existsByRoomNumber(String roomNumber);
}
