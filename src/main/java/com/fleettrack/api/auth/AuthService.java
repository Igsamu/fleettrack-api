package com.fleettrack.api.auth;

import com.fleettrack.api.auth.dto.AuthResponse;
import com.fleettrack.api.auth.dto.LoginRequest;
import com.fleettrack.api.auth.dto.RegisterOrganizationRequest;
import com.fleettrack.api.auth.dto.UserResponse;
import com.fleettrack.api.organization.entity.Organization;
import com.fleettrack.api.organization.repository.OrganizationRepository;
import com.fleettrack.api.security.jwt.JwtService;
import com.fleettrack.api.user.entity.User;
import com.fleettrack.api.user.repository.UserRepository;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.text.Normalizer;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class AuthService {

    private static final int TRIAL_DAYS = 30;

    private final UserRepository userRepository;
    private final OrganizationRepository organizationRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(UserRepository userRepository,
                       OrganizationRepository organizationRepository,
                       PasswordEncoder passwordEncoder,
                       JwtService jwtService) {
        this.userRepository = userRepository;
        this.organizationRepository = organizationRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    public AuthResponse login(LoginRequest request) {
        List<User> matches = userRepository.findByEmail(normalizeEmail(request.email()));

        if (matches.size() != 1) {
            throw new BadCredentialsException("INVALID_CREDENTIALS");
        }

        User user = matches.get(0);

        if (!passwordEncoder.matches(request.password(), user.getPasswordHash())) {
            throw new BadCredentialsException("INVALID_CREDENTIALS");
        }

        if (!user.getActive()) {
            throw new BadCredentialsException("ACCOUNT_DISABLED");
        }

        user.setLastLoginAt(LocalDateTime.now());
        userRepository.save(user);

        return buildAuthResponse(user);
    }

    @Transactional
    public AuthResponse registerOrganization(RegisterOrganizationRequest request) {
        String email = normalizeEmail(request.contactEmail());
        String taxId = request.taxId().trim().toUpperCase();
        String name = request.organizationName().trim();
        String phone = (request.phone() == null || request.phone().isBlank())
                ? null
                : request.phone().trim();

        if (!userRepository.findByEmail(email).isEmpty()) {
            throw new ConflictException("EMAIL_ALREADY_EXISTS");
        }

        if (organizationRepository.existsByTaxId(taxId)) {
            throw new ConflictException("TAX_ID_ALREADY_EXISTS");
        }

        LocalDateTime now = LocalDateTime.now();

        Organization organization = new Organization();
        organization.setId(UUID.randomUUID().toString());
        organization.setName(name);
        organization.setSlug(generateUniqueSlug(name));
        organization.setOrganizationType(request.organizationType());
        organization.setTaxId(taxId);
        organization.setContactEmail(email);
        organization.setPhone(phone);
        organization.setTermsAcceptedAt(now);
        organization.setPlan(Organization.Plan.TRIAL);
        organization.setSignupSource(Organization.SignupSource.SELF_SIGNUP);
        organization.setTrialExpiresAt(now.plusDays(TRIAL_DAYS));
        organization.setCreatedAt(now);
        organizationRepository.save(organization);

        User admin = new User();
        admin.setId(UUID.randomUUID().toString());
        admin.setOrganizationId(organization.getId());
        admin.setName(name);
        admin.setEmail(email);
        admin.setPasswordHash(passwordEncoder.encode(request.password()));
        admin.setRole(User.Role.ADMIN);
        admin.setCreatedAt(now);
        if (request.preferredLanguage() != null) {
            admin.setPreferredLanguage(request.preferredLanguage());
        }
        userRepository.save(admin);

        return buildAuthResponse(admin);
    }

    private AuthResponse buildAuthResponse(User user) {
        String token = jwtService.generateToken(
                user.getId(),
                user.getOrganizationId(),
                user.getRole().name()
        );

        UserResponse userResponse = new UserResponse(
                user.getId(),
                user.getEmail(),
                user.getOrganizationId(),
                user.getRole().name()
        );

        return new AuthResponse(token, userResponse);
    }

    private String normalizeEmail(String email) {
        return email.trim().toLowerCase();
    }

    private String generateUniqueSlug(String name) {
        String base = Normalizer.normalize(name, Normalizer.Form.NFD)
                .replaceAll("[^\\p{ASCII}]", "")
                .toLowerCase()
                .replaceAll("[^a-z0-9]+", "-")
                .replaceAll("^-|-$", "");

        String slug = base;
        int suffix = 1;
        while (organizationRepository.existsBySlug(slug)) {
            suffix++;
            slug = base + "-" + suffix;
        }
        return slug;
    }
}