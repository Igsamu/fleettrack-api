package com.fleettrack.api.organization.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "organizations")
@Getter
@Setter
public class Organization {

    @Id
    @Column(length = 36)
    private String id;

    @Column(nullable = false, length = 150)
    private String name;

    @Column(nullable = false, length = 80, unique = true)
    private String slug;

    @Enumerated(EnumType.STRING)
    @Column(name = "organization_type", nullable = false)
    private OrganizationType organizationType;

    @Column(name = "tax_id", nullable = false, unique = true, length = 20)
    private String taxId;

    @Column(name = "contact_email", nullable = false, length = 150)
    private String contactEmail;

    @Column(length = 30)
    private String phone;

    @Column(name = "terms_accepted_at")
    private LocalDateTime termsAcceptedAt;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Plan plan;

    @Enumerated(EnumType.STRING)
    @Column(name = "signup_source", nullable = false)
    private SignupSource signupSource;

    @Column(name = "trial_expires_at")
    private LocalDateTime trialExpiresAt;

    @Column(name = "max_vehicles")
    private Integer maxVehicles;

    @Column(name = "storage_limit_mb")
    private Integer storageLimitMb;

    @Column(name = "logo_url", length = 255)
    private String logoUrl;

    @Column(nullable = false)
    private Boolean active = true;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    public enum OrganizationType { FLEET_MANAGER, OWN_FLEET }
    public enum Plan { TRIAL, FREE, PRO }
    public enum SignupSource { SELF_SIGNUP, MANUAL_SUPER_ADMIN }
}