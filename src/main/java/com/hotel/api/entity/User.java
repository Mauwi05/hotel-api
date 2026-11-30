package com.hotel.api.entity;

import jakarta.persistence.*;

/**
 * Entidad JPA que representa la tabla "users" (usuarios que pueden
 * autenticarse en la API mediante JWT).
 */
@Entity
@Table(name = "users")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Email del usuario: se usa como "username" para iniciar sesión.
    // Único y obligatorio.
    @Column(nullable = false, unique = true, length = 120)
    private String email;

    // Contraseña cifrada con BCrypt (nunca se guarda en texto plano).
    @Column(nullable = false)
    private String password;

    // Rol de seguridad, por ejemplo "ROLE_USER" o "ROLE_ADMIN".
    // Spring Security lo usa como autoridad/permiso.
    @Column(nullable = false, length = 30)
    private String role = "ROLE_USER";

    public User() {}

    // ---- Getters y setters ----

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }
}
