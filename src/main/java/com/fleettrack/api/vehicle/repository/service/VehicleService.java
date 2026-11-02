package com.fleettrack.api.vehicle.repository.service;

import com.fleettrack.api.auth.ConflictException;
import com.fleettrack.api.vehicle.dto.CreateVehicleRequest;
import com.fleettrack.api.vehicle.dto.PlateLookupResponse;
import com.fleettrack.api.vehicle.dto.VehicleResponse;
import org.jspecify.annotations.NonNull;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Set;
import java.util.UUID;

@Service
public class VehicleService {

    // Conjunto de países permitidos para las consultas de matrículas
    private static final Set<String> COUNTRIES = Set.of("ES", "PT", "DE", "FR", "GB", "IE");

    // Mapeador de filas SQL a la estructura DTO de respuesta del vehículo
    private static final RowMapper<VehicleResponse> VEHICLE_MAPPER = (rs, rowNum) -> new VehicleResponse(
            rs.getString("id"),
            rs.getString("plate"),
            rs.getString("country"),
            rs.getString("make"),
            rs.getString("model"),
            rs.getObject("displacement_cc", Integer.class),
            rs.getString("vin")
    );

    private final JdbcTemplate jdbcTemplate;

    public VehicleService(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    /**
     * Busca un vehículo por su país y matrícula, validando si pertenece a la flota de la organización.
     */
    public PlateLookupResponse lookup(String organizationId, String country, String plate) {
        if (!COUNTRIES.contains(country)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid country code");
        }

        List<VehicleResponse> matches = jdbcTemplate.query(
                "SELECT id, plate, country, make, model, displacement_cc, vin "
                        + "FROM vehicles WHERE country = ? AND plate = ?",
                VEHICLE_MAPPER,
                country,
                normalizePlate(plate));

        if (matches.isEmpty()) {
            return new PlateLookupResponse("NOT_FOUND", null);
        }

        VehicleResponse vehicle = matches.get(0);

        if (isInFleet(organizationId, vehicle.id())) {
            return new PlateLookupResponse("ALREADY_IN_FLEET", null);
        }

        return new PlateLookupResponse("FOUND", vehicle);
    }

    /**
     * Registra un nuevo vehículo y lo asocia automáticamente a la flota de la organización.
     */
    @Transactional
    public VehicleResponse create(String organizationId, @NonNull CreateVehicleRequest request) {
        String plate = normalizePlate(request.plate());
        String make = request.make().trim().toUpperCase();
        String model = request.model().trim().toUpperCase();

        if (exists("SELECT COUNT(*) FROM vehicles WHERE country = ? AND plate = ?", request.country(), plate)) {
            throw new ConflictException("VEHICLE_ALREADY_EXISTS");
        }
        if (request.vin() != null && exists("SELECT COUNT(*) FROM vehicles WHERE vin = ?", request.vin())) {
            throw new ConflictException("VIN_ALREADY_EXISTS");
        }

        String id = UUID.randomUUID().toString();

        try {
            jdbcTemplate.update(
                    "INSERT INTO vehicles (id, plate, country, make, model, displacement_cc, vin) "
                            + "VALUES (?, ?, ?, ?, ?, ?, ?)",
                    id, plate, request.country(), make, model, request.displacementCc(), request.vin());
        } catch (DuplicateKeyException e) {
            String message = e.getMessage() == null ? "" : e.getMessage();
            throw new ConflictException(
                    message.contains("uk_vehicles_vin") ? "VIN_ALREADY_EXISTS" : "VEHICLE_ALREADY_EXISTS");
        }

        jdbcTemplate.update(
                "INSERT INTO organization_vehicles (organization_id, vehicle_id) VALUES (?, ?)",
                organizationId, id);

        return new VehicleResponse(id, plate, request.country(), make, model,
                request.displacementCc(), request.vin());
    }

    /**
     * Añade un vehículo existente a la flota de la organización.
     */
    public void addToFleet(String organizationId, String vehicleId) {
        if (!exists("SELECT COUNT(*) FROM vehicles WHERE id = ?", vehicleId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Vehicle not found");
        }
        if (isInFleet(organizationId, vehicleId)) {
            throw new ConflictException("ALREADY_IN_FLEET");
        }

        try {
            jdbcTemplate.update(
                    "INSERT INTO organization_vehicles (organization_id, vehicle_id) VALUES (?, ?)",
                    organizationId, vehicleId);
        } catch (DuplicateKeyException e) {
            throw new ConflictException("ALREADY_IN_FLEET");
        }
    }

    private boolean isInFleet(String organizationId, String vehicleId) {
        return exists(
                "SELECT COUNT(*) FROM organization_vehicles WHERE organization_id = ? AND vehicle_id = ?",
                organizationId, vehicleId);
    }

    private boolean exists(String sql, Object... args) {
        Integer count = jdbcTemplate.queryForObject(sql, Integer.class, args);
        return count != null && count > 0;
    }

    private String normalizePlate(String plate) {
        return plate.toUpperCase().replaceAll("[\\s-]", "");
    }
}