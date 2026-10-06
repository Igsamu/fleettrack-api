package com.fleettrack.api.user.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "users")
@Getter
@Setter
public class User {

    @Id
    @Column(length = 36)
    private String id;

    @Column(name = "organization_id", length = 36)
    private String organizationId;

    @Column(nullable = false, length = 150)
    private String name;

    @Column(nullable = false, length = 150)
    private String email;

    @Column(name = "password_hash", nullable = false, length = 255)
    private String passwordHash;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Role role;

    @Column(name = "national_id", length = 20)
    private String nationalId;

    @Column(length = 30)
    private String phone;

    @Column(nullable = false)
    private Boolean active = true;

    @Column(name = "temporary_password", nullable = false)
    private Boolean temporaryPassword = false;

    @Enumerated(EnumType.STRING)
    @Column(name = "preferred_language")
    private PreferredLanguage preferredLanguage = PreferredLanguage.en;

    @Column(name = "driving_license_category", length = 10)
    private String drivingLicenseCategory;

    @Column(name = "driving_license_expires_at")
    private LocalDate drivingLicenseExpiresAt;

    @Column(name = "last_login_at")
    private LocalDateTime lastLoginAt;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    public enum Role { SUPER_ADMIN, ADMIN, CLIENT }
    public enum PreferredLanguage { en, es, de, fr, pt }
}