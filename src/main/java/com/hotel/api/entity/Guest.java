package com.hotel.api.entity;

import jakarta.persistence.*;

/**
 * Entidad JPA que representa la tabla "guests" (huéspedes / clientes del hotel).
 */
@Entity
@Table(name = "guests")
public class Guest {

    // Clave primaria autoincremental.
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Nombre: obligatorio, máximo 80 caracteres.
    @Column(nullable = false, length = 80)
    private String firstName;

    // Apellido: obligatorio, máximo 80 caracteres.
    @Column(nullable = false, length = 80)
    private String lastName;

    // Email: obligatorio, único (no se repite entre huéspedes), máximo 120.
    @Column(nullable = false, unique = true, length = 120)
    private String email;

    // Teléfono: obligatorio, máximo 20 caracteres.
    @Column(nullable = false, length = 20)
    private String phone;

    // Constructor vacío requerido por JPA.
    public Guest() {}

    // ---- Getters y setters ----

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getFirstName() { return firstName; }
    public void setFirstName(String firstName) { this.firstName = firstName; }

    public String getLastName() { return lastName; }
    public void setLastName(String lastName) { this.lastName = lastName; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
}
