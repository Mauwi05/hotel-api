package com.hotel.api.controller;

import com.hotel.api.dto.RoomRequest;
import com.hotel.api.dto.RoomResponse;
import com.hotel.api.service.RoomService;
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
 * Controlador REST de habitaciones (CRUD).
 * Todos los endpoints requieren token JWT (@SecurityRequirement).
 * El controlador solo recibe la petición y delega la lógica a RoomService.
 */
@RestController
@RequestMapping("/api/rooms")
@Tag(name = "Rooms", description = "CRUD operations for hotel rooms catalog")
@SecurityRequirement(name = "bearerAuth")
public class RoomController {

    // Servicio con la lógica de negocio (inyectado por constructor).
    private final RoomService roomService;

    public RoomController(RoomService roomService) {
        this.roomService = roomService;
    }

    @Operation(summary = "List all rooms", description = "Returns the complete catalog of hotel rooms")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Rooms retrieved successfully"),
            @ApiResponse(responseCode = "401", description = "Unauthorized - Missing or invalid JWT token"),
            @ApiResponse(responseCode = "403", description = "Forbidden - Access denied")
    })
    // GET /api/rooms: devuelve todas las habitaciones.
    @GetMapping
    public ResponseEntity<List<RoomResponse>> getAll() {
        return ResponseEntity.ok(roomService.findAll());
    }

    @Operation(summary = "Get room by ID", description = "Retrieves a single hotel room by its unique identifier")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Room found"),
            @ApiResponse(responseCode = "401", description = "Unauthorized - Missing or invalid JWT token"),
            @ApiResponse(responseCode = "403", description = "Forbidden - Access denied"),
            @ApiResponse(responseCode = "404", description = "Room not found")
    })
    // GET /api/rooms/{id}: devuelve una habitación concreta.
    // @PathVariable toma el {id} de la URL y lo pasa como parámetro.
    @GetMapping("/{id}")
    public ResponseEntity<RoomResponse> getById(
            @Parameter(description = "Unique ID of the room", example = "1", required = true)
            @PathVariable Long id) {
        return ResponseEntity.ok(roomService.findById(id));
    }

    @Operation(summary = "Create a new room", description = "Adds a new room to the hotel catalog")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Room created successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid room data or duplicate room number"),
            @ApiResponse(responseCode = "401", description = "Unauthorized - Missing or invalid JWT token"),
            @ApiResponse(responseCode = "403", description = "Forbidden - Access denied")
    })
    // POST /api/rooms: crea una habitación.
    // @RequestBody convierte el JSON entrante en un RoomRequest.
    // @Valid activa las validaciones del DTO; si fallan -> 400.
    // ResponseEntity.status(CREATED) devuelve HTTP 201.
    @PostMapping
    public ResponseEntity<RoomResponse> create(
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "Room data to create",
                    required = true,
                    content = @Content(
                            mediaType = "application/json",
                            examples = @ExampleObject(
                                    name = "Suite Room",
                                    value = """
                                            {
                                              "roomNumber": "101",
                                              "type": "Suite Deluxe",
                                              "pricePerNight": 1850.00,
                                              "available": true
                                            }
                                            """
                            )
                    )
            )
            @Valid @RequestBody RoomRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(roomService.create(request));
    }

    @Operation(summary = "Update an existing room", description = "Updates details of an existing hotel room")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Room updated successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid room data or duplicate room number"),
            @ApiResponse(responseCode = "401", description = "Unauthorized - Missing or invalid JWT token"),
            @ApiResponse(responseCode = "403", description = "Forbidden - Access denied"),
            @ApiResponse(responseCode = "404", description = "Room not found")
    })
    // PUT /api/rooms/{id}: actualiza una habitación existente.
    @PutMapping("/{id}")
    public ResponseEntity<RoomResponse> update(
            @Parameter(description = "Unique ID of the room to update", example = "1", required = true)
            @PathVariable Long id,
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "Updated room payload",
                    required = true,
                    content = @Content(
                            mediaType = "application/json",
                            examples = @ExampleObject(
                                    name = "Update Room Example",
                                    value = """
                                            {
                                              "roomNumber": "101",
                                              "type": "Suite Presidencial",
                                              "pricePerNight": 2500.00,
                                              "available": true
                                            }
                                            """
                            )
                    )
            )
            @Valid @RequestBody RoomRequest request) {
        return ResponseEntity.ok(roomService.update(id, request));
    }

    @Operation(summary = "Delete a room", description = "Deletes a room by its ID if it has no associated reservations")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Room deleted successfully"),
            @ApiResponse(responseCode = "401", description = "Unauthorized - Missing or invalid JWT token"),
            @ApiResponse(responseCode = "403", description = "Forbidden - Access denied"),
            @ApiResponse(responseCode = "404", description = "Room not found"),
            @ApiResponse(responseCode = "409", description = "Conflict - Room is referenced in existing reservations")
    })
    // DELETE /api/rooms/{id}: elimina una habitación.
    // ResponseEntity.noContent() devuelve HTTP 204 (sin cuerpo).
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(
            @Parameter(description = "Unique ID of the room to delete", example = "1", required = true)
            @PathVariable Long id) {
        roomService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
