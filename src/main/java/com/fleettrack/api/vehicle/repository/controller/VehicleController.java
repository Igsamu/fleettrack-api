package com.fleettrack.api.vehicle.repository.controller;

import com.fleettrack.api.auth.ConflictException;
import com.fleettrack.api.security.jwt.JwtService;
import com.fleettrack.api.vehicle.dto.CreateVehicleRequest;
import com.fleettrack.api.vehicle.dto.PlateLookupResponse;
import com.fleettrack.api.vehicle.dto.VehicleResponse;
import com.fleettrack.api.vehicle.repository.service.VehicleService;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/vehicles")
public class VehicleController {

    private final VehicleService vehicleService;
    private final JwtService jwtService;

    public VehicleController(VehicleService vehicleService, JwtService jwtService) {
        this.vehicleService = vehicleService;
        this.jwtService = jwtService;
    }

    @GetMapping("/lookup")
    public PlateLookupResponse lookup(
            @RequestHeader(value = "Authorization", required = false) String authorization,
            @RequestParam("country") String country,
            @RequestParam("plate") String plate) {
        return vehicleService.lookup(organizationIdFrom(authorization), country, plate);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public VehicleResponse create(
            @RequestHeader(value = "Authorization", required = false) String authorization,
            @Valid @RequestBody CreateVehicleRequest request) {
        return vehicleService.create(organizationIdFrom(authorization), request);
    }

    @PostMapping("/{id}/fleet")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void addToFleet(
            @RequestHeader(value = "Authorization", required = false) String authorization,
            @PathVariable("id") String id) {
        vehicleService.addToFleet(organizationIdFrom(authorization), id);
    }

    @ExceptionHandler(ConflictException.class)
    public ResponseEntity<ErrorBody> handleConflict(ConflictException e) {
        return ResponseEntity.status(HttpStatus.CONFLICT).body(new ErrorBody(e.getMessage()));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorBody> handleValidation() {
        return ResponseEntity.badRequest().body(new ErrorBody("VALIDATION_ERROR"));
    }

    private String organizationIdFrom(String authorization) {
        if (authorization == null || !authorization.startsWith("Bearer ")) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
        }

        Claims claims;
        try {
            claims = jwtService.parseToken(authorization.substring(7));
        } catch (JwtException | IllegalArgumentException e) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
        }

        String organizationId = claims.get("organizationId", String.class);
        if (organizationId == null) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        }
        return organizationId;
    }

    public record ErrorBody(String code) {}
}