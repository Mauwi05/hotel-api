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

    @Transactional(readOnly = true)
    public List<ReservationResponse> findAll() {
        return reservationRepository.findAll().stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public ReservationResponse findById(Long id) {
        Reservation reservation = reservationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation not found with id: " + id));
        return toResponse(reservation);
    }

    @Transactional
    public ReservationResponse create(ReservationRequest request) {
        if (!request.checkOutDate().isAfter(request.checkInDate())) {
            throw new BusinessException("Check-out date must be after check-in date");
        }

        Guest guest = guestRepository.findById(request.guestId())
                .orElseThrow(() -> new ResourceNotFoundException("Guest not found with id: " + request.guestId()));

        Reservation reservation = new Reservation();
        reservation.setGuest(guest);
        reservation.setCheckInDate(request.checkInDate());
        reservation.setCheckOutDate(request.checkOutDate());
        reservation.setStatus("CONFIRMED");

        BigDecimal total = BigDecimal.ZERO;

        for (ReservationDetailRequest item : request.details()) {
            Room room = roomRepository.findById(item.roomId())
                    .orElseThrow(() -> new ResourceNotFoundException("Room not found with id: " + item.roomId()));

            BigDecimal subtotal = room.getPricePerNight().multiply(BigDecimal.valueOf(item.nights()));

            ReservationDetail detail = new ReservationDetail();
            detail.setRoom(room);
            detail.setNights(item.nights());
            detail.setUnitPrice(room.getPricePerNight());
            detail.setSubtotal(subtotal);

            reservation.addDetail(detail);
            total = total.add(subtotal);
        }

        reservation.setTotalAmount(total);
        // Al guardar solo el Maestro, CascadeType.ALL persiste automáticamente todos los detalles
        Reservation saved = reservationRepository.save(reservation);
        return toResponse(saved);
    }

    @Transactional
    public void delete(Long id) {
        if (!reservationRepository.existsById(id)) {
            throw new ResourceNotFoundException("Reservation not found with id: " + id);
        }
        reservationRepository.deleteById(id);
    }

    private ReservationResponse toResponse(Reservation reservation) {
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
