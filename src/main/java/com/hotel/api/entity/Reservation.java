package com.hotel.api.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Entidad "maestro" de una reserva (tabla "reservations").
 * Una reserva pertenece a un huésped y contiene una lista de detalles
 * (habitaciones reservadas). Relación Maestro-Detalle:
 *   Reservation (1) ---- (N) ReservationDetail
 */
@Entity
@Table(name = "reservations")
public class Reservation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Relación ManyToOne: muchas reservas pueden pertenecer al mismo huésped.
    // FetchType.LAZY: el huésped solo se carga cuando se accede a él
    // (no en cada consulta de reservas).
    // optional=false / nullable=false: toda reserva DEBE tener un huésped.
    // @JoinColumn define la columna FK "guest_id" en la tabla reservations.
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "guest_id", nullable = false)
    private Guest guest;

    // Fecha de entrada (LocalDate = solo fecha, sin hora).
    @Column(nullable = false)
    private LocalDate checkInDate;

    // Fecha de salida.
    @Column(nullable = false)
    private LocalDate checkOutDate;

    // Estado de la reserva. Arranca en "CONFIRMED".
    @Column(nullable = false, length = 20)
    private String status = "CONFIRMED";

    // Importe total de la reserva, calculado a partir de los subtotales.
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal totalAmount = BigDecimal.ZERO;

    // Relación OneToMany: una reserva tiene muchos detalles.
    //  - mappedBy = "reservation": el campo "reservation" en ReservationDetail
    //    es el dueño de la relación (donde está la FK).
    //  - cascade = ALL: al guardar/borrar la reserva, se guardan/borran
    //    automáticamente sus detalles (persistencia en cascada).
    //  - orphanRemoval = true: si un detalle se quita de la lista, se elimina
    //    también de la base de datos.
    @OneToMany(mappedBy = "reservation", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ReservationDetail> details = new ArrayList<>();

    public Reservation() {}

    /**
     * Método helper para mantener ambos lados de la relación sincronizados:
     * agrega el detalle a la lista y le asigna esta reserva como padre.
     * Gracias a esto no hace falta guardar los detalles por separado.
     */
    public void addDetail(ReservationDetail detail) {
        details.add(detail);
        detail.setReservation(this);
    }

    // ---- Getters y setters ----

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Guest getGuest() { return guest; }
    public void setGuest(Guest guest) { this.guest = guest; }

    public LocalDate getCheckInDate() { return checkInDate; }
    public void setCheckInDate(LocalDate checkInDate) { this.checkInDate = checkInDate; }

    public LocalDate getCheckOutDate() { return checkOutDate; }
    public void setCheckOutDate(LocalDate checkOutDate) { this.checkOutDate = checkOutDate; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public BigDecimal getTotalAmount() { return totalAmount; }
    public void setTotalAmount(BigDecimal totalAmount) { this.totalAmount = totalAmount; }

    public List<ReservationDetail> getDetails() { return details; }
    public void setDetails(List<ReservationDetail> details) { this.details = details; }
}
