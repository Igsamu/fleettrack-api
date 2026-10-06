package com.fleettrack.api.auth;

import com.fleettrack.api.auth.dto.AuthResponse;
import com.fleettrack.api.auth.dto.LoginRequest;
import com.fleettrack.api.auth.dto.UserResponse;
import com.fleettrack.api.security.jwt.JwtService;
import com.fleettrack.api.user.entity.User;
import com.fleettrack.api.user.repository.UserRepository;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(UserRepository userRepository,
                       PasswordEncoder passwordEncoder,
                       JwtService jwtService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    public AuthResponse login(LoginRequest request) {
        List<User> matches = userRepository.findByEmail(request.email());

        if (matches.isEmpty()) {
            throw new BadCredentialsException("Email o contraseña incorrectos");
        }

        if (matches.size() > 1) {
            throw new BadCredentialsException("Email ambiguo, contacta con soporte");
        }

        User user = matches.get(0);

        if (!user.getActive()) {
            throw new BadCredentialsException("Cuenta desactivada");
        }

        if (!passwordEncoder.matches(request.password(), user.getPasswordHash())) {
            throw new BadCredentialsException("Email o contraseña incorrectos");
        }

        user.setLastLoginAt(LocalDateTime.now());
        userRepository.save(user);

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
}