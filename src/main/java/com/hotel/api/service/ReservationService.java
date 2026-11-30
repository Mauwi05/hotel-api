package com.hotel.api.service;

import com.hotel.api.dto.ReservationDetailRequest;
import com.hotel.api.dto.ReservationDetailResponse;
import com.hotel.api.dto.ReservationRequest;
import com.hotel.api.dto.ReservationResponse;
import com.hotel.api.entity.Guest;
import com.hotel.api.entity.Reservation;
import com.hotel.api.entity.ReservationDetail;
import com.hotel.api.entity.Room;
import com.hotel.api.exception.BusinessException;
import com.hotel.api.exception.ResourceNotFoundException;
import com.hotel.api.repository.GuestRepository;
import com.hotel.api.repository.ReservationRepository;
import com.hotel.api.repository.RoomRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

/**
 * Capa de servicio de reservas.
 * Aquí se implementa el patrón Maestro-Detalle:
 *   - Se crea una Reservation (maestro).
 *   - Se le agregan varios ReservationDetail (detalles / habitaciones).
 *   - Se guarda SOLO el maestro y JPA guarda los detalles por cascada.
 */
@Service
public class ReservationService {

    private final ReservationRepository reservationRepository;
    private final GuestRepository guestRepository;
    private final RoomRepository roomRepository;

    public ReservationService(ReservationRepository reservationRepository,
                              GuestRepository guestRepository,
                              RoomRepository roomRepository) {
        this.reservationRepository = reservationRepository;
        this.guestRepository = guestRepository;
        this.roomRepository = roomRepository;
    }

    /**
     * Lista todas las reservas.
     * readOnly = true: transacción de solo lectura (optimiza y evita escrituras).
     * También permite cargar perezosamente (LAZY) las relaciones dentro de
     * la transacción sin error de "lazy initialization".
     */
    @Transactional(readOnly = true)
    public List<ReservationResponse> findAll() {
        return reservationRepository.findAll().stream().map(this::toResponse).toList();
    }

    /** Busca una reserva por id o lanza 404. */
    @Transactional(readOnly = true)
    public ReservationResponse findById(Long id) {
        Reservation reservation = reservationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation not found with id: " + id));
        return toResponse(reservation);
    }

    /**
     * Crea una reserva completa (maestro + detalles).
     * Pasos:
     *   1. Validar fechas.
     *   2. Cargar el huésped.
     *   3. Crear la cabecera de la reserva.
     *   4. Recorrer los detalles: cargar cada habitación, calcular subtotal,
     *      crear el detalle y agregarlo a la reserva.
     *   5. Calcular el total y guardar (la cascada guarda los detalles).
     */
    @Transactional
    public ReservationResponse create(ReservationRequest request) {
        // Regla: la fecha de salida debe ser posterior a la de entrada.
        if (!request.checkOutDate().isAfter(request.checkInDate())) {
            throw new BusinessException("Check-out date must be after check-in date");
        }

        // Cargar el huésped que hace la reserva (404 si no existe).
        Guest guest = guestRepository.findById(request.guestId())
                .orElseThrow(() -> new ResourceNotFoundException("Guest not found with id: " + request.guestId()));

        // Crear la cabecera (maestro).
        Reservation reservation = new Reservation();
        reservation.setGuest(guest);
        reservation.setCheckInDate(request.checkInDate());
        reservation.setCheckOutDate(request.checkOutDate());
        reservation.setStatus("CONFIRMED");

        // Acumulador del importe total de la reserva.
        BigDecimal total = BigDecimal.ZERO;

        // Recorrer cada habitación solicitada (detalle).
        for (ReservationDetailRequest item : request.details()) {
            Room room = roomRepository.findById(item.roomId())
                    .orElseThrow(() -> new ResourceNotFoundException("Room not found with id: " + item.roomId()));

            // subtotal = precioPorNoche * noches
            BigDecimal subtotal = room.getPricePerNight().multiply(BigDecimal.valueOf(item.nights()));

            ReservationDetail detail = new ReservationDetail();
            detail.setRoom(room);
            detail.setNights(item.nights());
            detail.setUnitPrice(room.getPricePerNight());
            detail.setSubtotal(subtotal);

            // addDetail sincroniza ambos lados de la relación (ver entidad Reservation).
            reservation.addDetail(detail);
            total = total.add(subtotal);
        }

        reservation.setTotalAmount(total);

        // Al guardar SOLO el maestro, CascadeType.ALL persiste automáticamente
        // todos los detalles asociados en la misma transacción.
        Reservation saved = reservationRepository.save(reservation);
        return toResponse(saved);
    }

    /** Elimina la reserva; la cascada borra también sus detalles. */
    @Transactional
    public void delete(Long id) {
        if (!reservationRepository.existsById(id)) {
            throw new ResourceNotFoundException("Reservation not found with id: " + id);
        }
        reservationRepository.deleteById(id);
    }

    /**
     * Mapeo entidad -> DTO de respuesta.
     * Aquí se accede a relaciones LAZY (guest, details, room), por eso el
     * método se invoca dentro de una transacción abierta.
     */
    private ReservationResponse toResponse(Reservation reservation) {
        // Convertir cada detalle de la entidad a su DTO, "aplanando"
        // los datos de la habitación (id y número).
        List<ReservationDetailResponse> detailResponses = reservation.getDetails().stream()
                .map(d -> new ReservationDetailResponse(
                        d.getId(),
                        d.getRoom().getId(),
                        d.getRoom().getRoomNumber(),
                        d.getNights(),
                        d.getUnitPrice(),
                        d.getSubtotal()
                ))
                .toList();

        // Nombre completo del huésped para mostrarlo en la respuesta.
        String fullName = reservation.getGuest().getFirstName() + " " + reservation.getGuest().getLastName();

        return new ReservationResponse(
                reservation.getId(),
                reservation.getGuest().getId(),
                fullName,
                reservation.getCheckInDate(),
                reservation.getCheckOutDate(),
                reservation.getStatus(),
                reservation.getTotalAmount(),
                detailResponses
        );
    }
}
