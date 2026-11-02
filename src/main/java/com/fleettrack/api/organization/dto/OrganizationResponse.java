package com.fleettrack.api.organization.dto;

import com.fleettrack.api.organization.entity.Organization;

import java.time.LocalDateTime;

public record OrganizationResponse(
        String id,
        String name,
        String taxId,
        Organization.OrganizationType organizationType,
        String contactEmail,
        String phone,
        Organization.Plan plan,
        LocalDateTime trialExpiresAt,
        Integer maxVehicles,
        Integer storageLimitMb,
        LocalDateTime createdAt
) {
    public static OrganizationResponse from(Organization organization) {
        return new OrganizationResponse(
                organization.getId(),
                organization.getName(),
                organization.getTaxId(),
                organization.getOrganizationType(),
                organization.getContactEmail(),
                organization.getPhone(),
                organization.getPlan(),
                organization.getTrialExpiresAt(),
                organization.getMaxVehicles(),
                organization.getStorageLimitMb(),
                organization.getCreatedAt()
        );
    }
}