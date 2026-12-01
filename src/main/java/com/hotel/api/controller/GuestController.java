package com.hotel.api.controller;

import com.hotel.api.dto.GuestRequest;
import com.hotel.api.dto.GuestResponse;
import com.hotel.api.service.GuestService;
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
 * Controlador REST de huéspedes (CRUD).
 * Todos los endpoints requieren token JWT (@SecurityRequirement).
 * Delega la lógica de negocio en GuestService.
 */
@RestController
@RequestMapping("/api/guests")
@Tag(name = "Guests", description = "CRUD operations for hotel guests catalog")
@SecurityRequirement(name = "bearerAuth")
public class GuestController {

    // Servicio con la lógica de negocio (inyectado por constructor).
    private final GuestService guestService;

    public GuestController(GuestService guestService) {
        this.guestService = guestService;
    }

    @Operation(summary = "List all guests", description = "Returns all registered hotel guests")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Guests retrieved successfully"),
            @ApiResponse(responseCode = "401", description = "Unauthorized - Missing or invalid JWT token"),
            @ApiResponse(responseCode = "403", description = "Forbidden - Access denied")
    })
    // GET /api/guests: lista todos los huéspedes.
    @GetMapping
    public ResponseEntity<List<GuestResponse>> getAll() {
        return ResponseEntity.ok(guestService.findAll());
    }

    @Operation(summary = "Get guest by ID", description = "Retrieves a single guest by its unique identifier")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Guest found"),
            @ApiResponse(responseCode = "401", description = "Unauthorized - Missing or invalid JWT token"),
            @ApiResponse(responseCode = "403", description = "Forbidden - Access denied"),
            @ApiResponse(responseCode = "404", description = "Guest not found")
    })
    // GET /api/guests/{id}: obtiene un huésped por su id.
    @GetMapping("/{id}")
    public ResponseEntity<GuestResponse> getById(
            @Parameter(description = "Unique ID of the guest", example = "1", required = true)
            @PathVariable Long id) {
        return ResponseEntity.ok(guestService.findById(id));
    }

    @Operation(summary = "Create a new guest", description = "Registers a new guest in the hotel database")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Guest created successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid guest data or email already registered"),
            @ApiResponse(responseCode = "401", description = "Unauthorized - Missing or invalid JWT token"),
            @ApiResponse(responseCode = "403", description = "Forbidden - Access denied")
    })
    // POST /api/guests: registra un huésped nuevo (HTTP 201).
    @PostMapping
    public ResponseEntity<GuestResponse> create(
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "Guest information to register",
                    required = true,
                    content = @Content(
                            mediaType = "application/json",
                            examples = @ExampleObject(
                                    name = "New Guest",
                                    value = """
                                            {
                                              "firstName": "Mauricio",
                                              "lastName": "Martinez",
                                              "email": "mauricio05@gmail.com",
                                              "phone": "9993386267"
                                            }
                                            """
                            )
                    )
            )
            @Valid @RequestBody GuestRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(guestService.create(request));
    }

    @Operation(summary = "Update an existing guest", description = "Updates details of a registered guest")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Guest updated successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid guest data or duplicate email"),
            @ApiResponse(responseCode = "401", description = "Unauthorized - Missing or invalid JWT token"),
            @ApiResponse(responseCode = "403", description = "Forbidden - Access denied"),
            @ApiResponse(responseCode = "404", description = "Guest not found")
    })
    // PUT /api/guests/{id}: actualiza un huésped existente.
    @PutMapping("/{id}")
    public ResponseEntity<GuestResponse> update(
            @Parameter(description = "Unique ID of the guest to update", example = "1", required = true)
            @PathVariable Long id,
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "Updated guest payload",
                    required = true,
                    content = @Content(
                            mediaType = "application/json",
                            examples = @ExampleObject(
                                    name = "Update Guest",
                                    value = """
                                            {
                                              "firstName": "Mauricio Julian",
                                              "lastName": "Martinez Rodriguez",
                                              "email": "mauricio05@gmail.com",
                                              "phone": "9993386267"
                                            }
                                            """
                            )
                    )
            )
            @Valid @RequestBody GuestRequest request) {
        return ResponseEntity.ok(guestService.update(id, request));
    }

    @Operation(summary = "Delete a guest", description = "Deletes a guest by ID if they have no active reservations")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Guest deleted successfully"),
            @ApiResponse(responseCode = "401", description = "Unauthorized - Missing or invalid JWT token"),
            @ApiResponse(responseCode = "403", description = "Forbidden - Access denied"),
            @ApiResponse(responseCode = "404", description = "Guest not found"),
            @ApiResponse(responseCode = "409", description = "Conflict - Guest has associated reservations")
    })
    // DELETE /api/guests/{id}: elimina un huésped (HTTP 204).
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(
            @Parameter(description = "Unique ID of the guest to delete", example = "1", required = true)
            @PathVariable Long id) {
        guestService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
