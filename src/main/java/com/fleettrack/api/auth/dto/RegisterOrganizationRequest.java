package com.fleettrack.api.auth.dto;

import com.fleettrack.api.organization.entity.Organization;
import com.fleettrack.api.user.entity.User;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record RegisterOrganizationRequest(
        @NotBlank @Size(max = 150) String organizationName,

        @NotBlank
        @Pattern(regexp = "^[A-Za-z0-9]{9}$", message = "CIF/NIF inválido")
        String taxId,

        @NotNull Organization.OrganizationType organizationType,

        @NotBlank @Email @Size(max = 150) String contactEmail,

        @Size(max = 30) String phone,

        @NotBlank @Size(min = 8, message = "La contraseña debe tener al menos 8 caracteres")
        String password,

        User.PreferredLanguage preferredLanguage,

        @AssertTrue(message = "Debes aceptar los términos y la política de privacidad")
        boolean termsAccepted
) {
}