package com.hotel.api.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;

/**
 * Entidad JPA que representa la tabla "rooms" (habitaciones del hotel).
 * Cada objeto Room equivale a una fila de esa tabla.
 */
@Entity                 // Marca la clase como entidad persistente gestionada por JPA/Hibernate.
@Table(name = "rooms")  // Nombre de la tabla en la base de datos.
public class Room {

    // @Id: clave primaria.
    // @GeneratedValue(IDENTITY): el valor lo genera la base de datos
    // (columna autoincremental / serial en PostgreSQL).
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Número de habitación: obligatorio, único y de máximo 10 caracteres.
    @Column(nullable = false, unique = true, length = 10)
    private String roomNumber;

    // Tipo de habitación (ej. "Suite Deluxe"): obligatorio, máximo 50 caracteres.
    @Column(nullable = false, length = 50)
    private String type;

    // Precio por noche. BigDecimal se usa para dinero (evita errores de redondeo
    // de double/float). precision=10 dígitos totales, scale=2 decimales.
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal pricePerNight;

    // Indica si la habitación está disponible. Por defecto true.
    @Column(nullable = false)
    private Boolean available = true;

    // Constructor vacío requerido por JPA para poder instanciar la entidad.
    public Room() {}

    // ---- Getters y setters: acceso a los campos (encapsulamiento) ----

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getRoomNumber() { return roomNumber; }
    public void setRoomNumber(String roomNumber) { this.roomNumber = roomNumber; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public BigDecimal getPricePerNight() { return pricePerNight; }
    public void setPricePerNight(BigDecimal pricePerNight) { this.pricePerNight = pricePerNight; }

    public Boolean getAvailable() { return available; }
    public void setAvailable(Boolean available) { this.available = available; }
}
