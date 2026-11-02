package com.fleettrack.api.catalog;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/vehicle-catalog")
public class VehicleCatalogController {

    private final JdbcTemplate jdbcTemplate;

    public VehicleCatalogController(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    /**
     * Devuelve todas las marcas del catálogo, ordenadas alfabéticamente.
     */
    @GetMapping("/makes")
    public List<String> makes() {
        return jdbcTemplate.queryForList(
                "SELECT DISTINCT make FROM vehicle_catalog ORDER BY make",
                String.class);
    }

    /**
     * Devuelve los modelos del catálogo para una marca concreta.
     */
    @GetMapping("/models")
    public List<String> models(@RequestParam("make") String make) {
        return jdbcTemplate.queryForList(
                "SELECT DISTINCT model FROM vehicle_catalog WHERE make = ? ORDER BY model",
                String.class,
                make.trim().toUpperCase());
    }
}
