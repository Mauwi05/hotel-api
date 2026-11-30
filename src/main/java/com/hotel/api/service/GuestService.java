package com.hotel.api.service;

import com.hotel.api.dto.GuestRequest;
import com.hotel.api.dto.GuestResponse;
import com.hotel.api.entity.Guest;
import com.hotel.api.exception.BusinessException;
import com.hotel.api.exception.ResourceNotFoundException;
import com.hotel.api.repository.GuestRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Capa de servicio de huéspedes: lógica de negocio del CRUD de huéspedes.
 */
@Service
public class GuestService {

    private final GuestRepository guestRepository;

    public GuestService(GuestRepository guestRepository) {
        this.guestRepository = guestRepository;
    }

    /** Lista todos los huéspedes convertidos a DTO. */
    public List<GuestResponse> findAll() {
        return guestRepository.findAll().stream().map(this::toResponse).toList();
    }

    /** Busca un huésped por id o lanza 404. */
    public GuestResponse findById(Long id) {
        Guest guest = guestRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Guest not found with id: " + id));
        return toResponse(guest);
    }

    /** Crea un huésped validando que el email no esté ya registrado. */
    @Transactional
    public GuestResponse create(GuestRequest request) {
        if (guestRepository.existsByEmail(request.email())) {
            throw new BusinessException("Email already registered: " + request.email());
        }
        Guest guest = new Guest();
        guest.setFirstName(request.firstName());
        guest.setLastName(request.lastName());
        guest.setEmail(request.email());
        guest.setPhone(request.phone());
        return toResponse(guestRepository.save(guest));
    }

    /** Actualiza un huésped existente. */
    @Transactional
    public GuestResponse update(Long id, GuestRequest request) {
        Guest guest = guestRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Guest not found with id: " + id));

        // Si el email cambió, comprobar que el nuevo no esté ocupado por otro.
        if (!guest.getEmail().equals(request.email())
                && guestRepository.existsByEmail(request.email())) {
            throw new BusinessException("Email already registered: " + request.email());
        }

        guest.setFirstName(request.firstName());
        guest.setLastName(request.lastName());
        guest.setEmail(request.email());
        guest.setPhone(request.phone());
        return toResponse(guestRepository.save(guest));
    }

    /** Elimina un huésped por id. */
    @Transactional
    public void delete(Long id) {
        if (!guestRepository.existsById(id)) {
            throw new ResourceNotFoundException("Guest not found with id: " + id);
        }
        guestRepository.deleteById(id);
    }

    /** Mapeo entidad -> DTO de respuesta. */
    private GuestResponse toResponse(Guest guest) {
        return new GuestResponse(
                guest.getId(),
                guest.getFirstName(),
                guest.getLastName(),
                guest.getEmail(),
                guest.getPhone()
        );
    }
}
