package com.hotel.api.service;

import com.hotel.api.dto.RoomRequest;
import com.hotel.api.dto.RoomResponse;
import com.hotel.api.entity.Room;
import com.hotel.api.exception.BusinessException;
import com.hotel.api.exception.ResourceNotFoundException;
import com.hotel.api.repository.RoomRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Capa de servicio de habitaciones.
 * Contiene la lógica de negocio y hace de intermediaria entre el controlador
 * (que recibe HTTP) y el repositorio (que accede a la base de datos).
 * @Service la registra como bean para inyectarla en el controlador.
 */
@Service
public class RoomService {

    private final RoomRepository roomRepository;

    public RoomService(RoomRepository roomRepository) {
        this.roomRepository = roomRepository;
    }

    /** Devuelve todas las habitaciones convertidas a DTO. */
    public List<RoomResponse> findAll() {
        // stream().map(...) transforma cada entidad Room en un RoomResponse.
        // toList() recoge el resultado en una lista inmutable.
        return roomRepository.findAll().stream().map(this::toResponse).toList();
    }

    /** Busca una habitación por id o lanza 404 si no existe. */
    public RoomResponse findById(Long id) {
        Room room = roomRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Room not found with id: " + id));
        return toResponse(room);
    }

    /**
     * Crea una habitación.
     * @Transactional hace que toda la operación se ejecute en una transacción
     * (si algo falla, se revierte).
     */
    @Transactional
    public RoomResponse create(RoomRequest request) {
        // Regla de negocio: no puede repetirse el número de habitación.
        if (roomRepository.existsByRoomNumber(request.roomNumber())) {
            throw new BusinessException("Room number already exists: " + request.roomNumber());
        }
        Room room = new Room();
        room.setRoomNumber(request.roomNumber());
        room.setType(request.type());
        room.setPricePerNight(request.pricePerNight());
        // Si el cliente no manda "available", se asume disponible = true.
        room.setAvailable(request.available() != null ? request.available() : true);
        return toResponse(roomRepository.save(room));
    }

    /** Actualiza una habitación existente. */
    @Transactional
    public RoomResponse update(Long id, RoomRequest request) {
        Room room = roomRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Room not found with id: " + id));

        // Solo comprobar duplicado si el número cambió respecto al actual.
        if (!room.getRoomNumber().equals(request.roomNumber())
                && roomRepository.existsByRoomNumber(request.roomNumber())) {
            throw new BusinessException("Room number already exists: " + request.roomNumber());
        }

        room.setRoomNumber(request.roomNumber());
        room.setType(request.type());
        room.setPricePerNight(request.pricePerNight());
        // Solo actualiza "available" si viene informado.
        if (request.available() != null) {
            room.setAvailable(request.available());
        }
        return toResponse(roomRepository.save(room));
    }

    /** Elimina una habitación; si no existe, responde 404. */
    @Transactional
    public void delete(Long id) {
        if (!roomRepository.existsById(id)) {
            throw new ResourceNotFoundException("Room not found with id: " + id);
        }
        roomRepository.deleteById(id);
    }

    /**
     * Mapeo entidad -> DTO de respuesta.
     * Se hace a mano para no exponer la entidad JPA directamente.
     */
    private RoomResponse toResponse(Room room) {
        return new RoomResponse(
                room.getId(),
                room.getRoomNumber(),
                room.getType(),
                room.getPricePerNight(),
                room.getAvailable()
        );
    }
}
