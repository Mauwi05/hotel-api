package com.hotel.api.controller;

import com.hotel.api.dto.ReservationRequest;
import com.hotel.api.dto.ReservationResponse;
import com.hotel.api.service.ReservationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Controlador REST de reservas (Maestro-Detalle).
 * Todos los endpoints requieren token JWT (@SecurityRequirement).
 * Delega en ReservationService, que crea la cabecera y sus detalles en una
 * sola transacción gracias al Cascade de JPA.
 */
@RestController
@RequestMapping("/api/reservations")
@Tag(name = "Reservations", description = "Master-Detail reservation management with Cascade persistence")
@SecurityRequirement(name = "bearerAuth")
public class ReservationController {

    // Servicio con la lógica de negocio (inyectado por constructor).
    private final ReservationService reservationService;

    public ReservationController(ReservationService reservationService) {
        this.reservationService = reservationService;
    }

    @Operation(summary = "List all reservations", description = "Returns all reservations including their room details")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Reservations retrieved successfully"),
            @ApiResponse(responseCode = "401", description = "Unauthorized - Missing or invalid JWT token"),
            @ApiResponse(responseCode = "403", description = "Forbidden - Access denied")
    })
    // GET /api/reservations: lista todas las reservas con sus detalles.
    @GetMapping
    public ResponseEntity<List<ReservationResponse>> getAll() {
        return ResponseEntity.ok(reservationService.findAll());
    }

    @Operation(summary = "Get reservation by ID", description = "Retrieves a reservation and its nested room details")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Reservation found"),
            @ApiResponse(responseCode = "401", description = "Unauthorized - Missing or invalid JWT token"),
            @ApiResponse(responseCode = "403", description = "Forbidden - Access denied"),
            @ApiResponse(responseCode = "404", description = "Reservation not found")
    })
    // GET /api/reservations/{id}: obtiene una reserva y sus detalles anidados.
    @GetMapping("/{id}")
    public ResponseEntity<ReservationResponse> getById(
            @Parameter(description = "Unique ID of the reservation", example = "1", required = true)
            @PathVariable Long id) {
        return ResponseEntity.ok(reservationService.findById(id));
    }

    @Operation(
            summary = "Create a reservation (Master-Detail)",
            description = "Persists a reservation header along with all nested room details in a single transaction via JPA Cascade"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Reservation and details created successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid dates or missing room details"),
            @ApiResponse(responseCode = "401", description = "Unauthorized - Missing or invalid JWT token"),
            @ApiResponse(responseCode = "403", description = "Forbidden - Access denied"),
            @ApiResponse(responseCode = "404", description = "Guest or Room not found")
    })
    // POST /api/reservations: crea la reserva completa (maestro + detalles).
    // El JSON incluye "details" con la lista de habitaciones a reservar.
    @PostMapping
    public ResponseEntity<ReservationResponse> create(
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "Master-Detail reservation payload with nested room details",
                    required = true,
                    content = @Content(
                            mediaType = "application/json",
                            examples = @ExampleObject(
                                    name = "Master-Detail Reservation",
                                    value = """
                                            {
                                              "guestId": 1,
                                              "checkInDate": "2026-12-10",
                                              "checkOutDate": "2026-12-13",
                                              "details": [
                                                {
                                                  "roomId": 1,
                                                  "nights": 3
                                                },
                                                {
                                                  "roomId": 2,
                                                  "nights": 3
                                                }
                                              ]
                                            }
                                            """
                            )
                    )
            )
            @Valid @RequestBody ReservationRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(reservationService.create(request));
    }

    @Operation(summary = "Delete a reservation", description = "Deletes a reservation and cascades deletion to its details")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Reservation deleted successfully"),
            @ApiResponse(responseCode = "401", description = "Unauthorized - Missing or invalid JWT token"),
            @ApiResponse(responseCode = "403", description = "Forbidden - Access denied"),
            @ApiResponse(responseCode = "404", description = "Reservation not found")
    })
    // DELETE /api/reservations/{id}: elimina la reserva y, por cascada,
    // todos sus detalles.
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(
            @Parameter(description = "Unique ID of the reservation to delete", example = "1", required = true)
            @PathVariable Long id) {
        reservationService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
