package com.hotel.api.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;

/**
 * Entidad "detalle" de una reserva (tabla "reservation_details").
 * Cada fila representa una habitación incluida en una reserva, con sus
 * noches, precio unitario y subtotal.
 */
@Entity
@Table(name = "reservation_details")
public class ReservationDetail {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Relación ManyToOne hacia la reserva "padre".
    // Es el lado dueño de la relación: aquí está la FK "reservation_id".
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "reservation_id", nullable = false)
    private Reservation reservation;

    // Relación ManyToOne hacia la habitación reservada (FK "room_id").
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "room_id", nullable = false)
    private Room room;

    // Cantidad de noches reservadas en esa habitación.
    @Column(nullable = false)
    private Integer nights;

    // Precio por noche "congelado" al momento de la reserva
    // (así un cambio futuro de precio no altera reservas antiguas).
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal unitPrice;

    // Subtotal = unitPrice * nights.
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal subtotal;

    public ReservationDetail() {}

    // ---- Getters y setters ----

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Reservation getReservation() { return reservation; }
    public void setReservation(Reservation reservation) { this.reservation = reservation; }

    public Room getRoom() { return room; }
    public void setRoom(Room room) { this.room = room; }

    public Integer getNights() { return nights; }
    public void setNights(Integer nights) { this.nights = nights; }

    public BigDecimal getUnitPrice() { return unitPrice; }
    public void setUnitPrice(BigDecimal unitPrice) { this.unitPrice = unitPrice; }

    public BigDecimal getSubtotal() { return subtotal; }
    public void setSubtotal(BigDecimal subtotal) { this.subtotal = subtotal; }
}
