package com.fleettrack.api.organization.repository.controller;

import com.fleettrack.api.organization.dto.OrganizationResponse;
import com.fleettrack.api.organization.repository.OrganizationRepository;
import com.fleettrack.api.security.jwt.JwtService;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/organizations")
public class OrganizationController {

    private final OrganizationRepository organizationRepository;
    private final JwtService jwtService;

    public OrganizationController(OrganizationRepository organizationRepository,
                                  JwtService jwtService) {
        this.organizationRepository = organizationRepository;
        this.jwtService = jwtService;
    }

    @GetMapping("/me")
    public OrganizationResponse getMyOrganization(
            @RequestHeader(value = "Authorization", required = false) String authorization) {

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
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }

        return organizationRepository.findById(organizationId)
                .map(OrganizationResponse::from)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }
}