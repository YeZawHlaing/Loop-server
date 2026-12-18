package com.server.loop.service.serviceImpl;

import java.util.Set;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.server.loop.common.constant.OtpPurpose;
import com.server.loop.common.exception.ResourceNotFoundException;
import com.server.loop.config.JwtProperties;
import com.server.loop.dto.auth.request.LoginRequest;
import com.server.loop.dto.auth.request.RegisterRequest;
import com.server.loop.dto.auth.request.VerifyOtpRequest;
import com.server.loop.dto.auth.response.AuthResponse;
import com.server.loop.models.RefreshToken;
import com.server.loop.models.Role;
import com.server.loop.models.User;
import com.server.loop.repositories.RoleRepository;
import com.server.loop.repositories.UserRepository;
import com.server.loop.security.CustomUserDetails;
import com.server.loop.security.JwtService;
import com.server.loop.service.AuthService;
import com.server.loop.service.OtpService;
import com.server.loop.service.RefreshTokenService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private static final Set<String> ALLOWED_SELF_SIGNUP_ROLES = Set.of(
            "USER", "NORMAL_USER", "SHOP_OWNER", "INFLUENCER_BLOGGER"
    );

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final OtpService otpService;
    private final JwtService jwtService;
    private final RefreshTokenService refreshTokenService;
    private final AuthenticationManager authenticationManager;
    private final JwtProperties jwtProperties;

    @Override
    @Transactional
    public void register(RegisterRequest request) {
        String email = request.email().trim().toLowerCase();
        String username = request.username().trim();

        if (userRepository.existsByEmail(email)) {
            throw new IllegalArgumentException("Email is already registered.");
        }
        if (userRepository.existsByUsername(username)) {
            throw new IllegalArgumentException("Username is already taken.");
        }

        Role role = resolveRegistrationRole(request.roleName());

        User user = User.builder()
                .username(username)
                .email(email)
                .password(passwordEncoder.encode(request.password()))
                .role(role)
                .emailVerified(false)
                .build();

        userRepository.save(user);
        otpService.issueOtp(email, OtpPurpose.REGISTER);
    }

    @Override
    @Transactional
    public AuthResponse verifyRegistrationOtp(VerifyOtpRequest request) {
        String email = request.email().trim().toLowerCase();
        otpService.verifyOtp(email, request.otp(), OtpPurpose.REGISTER);

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found for email: " + email));

        if (!user.isEmailVerified()) {
            user.setEmailVerified(true);
            userRepository.save(user);
        }

        return issueTokenPair(user);
    }

    @Override
    @Transactional
    public void resendRegistrationOtp(String email) {
        String normalized = email.trim().toLowerCase();
        User user = userRepository.findByEmail(normalized)
                .orElseThrow(() -> new ResourceNotFoundException("User not found for email: " + normalized));

        if (user.isEmailVerified()) {
            throw new IllegalArgumentException("Email is already verified.");
        }
        otpService.issueOtp(normalized, OtpPurpose.REGISTER);
    }

    @Override
    @Transactional
    public AuthResponse login(LoginRequest request) {
        String rawIdentifier = request.identifier().trim();
        String normalizedEmail = rawIdentifier.toLowerCase();

        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(rawIdentifier, request.password())
        );

        User user = userRepository.findByEmailOrUsername(normalizedEmail, rawIdentifier)
                .orElseThrow(() -> new IllegalArgumentException("Invalid credentials."));

        if (!user.isEmailVerified()) {
            throw new IllegalStateException("Please verify your email address before logging in.");
        }

        return issueTokenPair(user);
    }

    @Override
    @Transactional
    public AuthResponse refresh(String rawRefreshToken) {
        RefreshToken rotated = refreshTokenService.validateAndRotate(rawRefreshToken);
        return issueTokenPair(rotated.getUser());
    }

    @Override
    @Transactional
    public void logout(String rawRefreshToken) {
        refreshTokenService.revokeToken(rawRefreshToken);
    }

    private Role resolveRegistrationRole(String requestedRole) {
        String candidate = (requestedRole == null || requestedRole.isBlank())
                ? "USER"
                : requestedRole.trim().toUpperCase().replaceFirst("^ROLE_", "");

        if (!ALLOWED_SELF_SIGNUP_ROLES.contains(candidate)) {
            throw new IllegalArgumentException("Invalid or disallowed registration role: " + requestedRole);
        }

        String canonical = "NORMAL_USER".equals(candidate) ? "USER" : candidate;
        return roleRepository.findByNameIgnoreCase(canonical)
                .orElseThrow(() -> new ResourceNotFoundException("Role not found: " + canonical));
    }

    private AuthResponse issueTokenPair(User user) {
        CustomUserDetails details = new CustomUserDetails(user);
        String accessToken = jwtService.generateAccessToken(details);
        String refreshToken = refreshTokenService.createRefreshToken(user);

        return new AuthResponse(
                accessToken,
                refreshToken,
                "Bearer",
                jwtProperties.getAccessTokenExpirationMs() / 1000,
                user.getId(),
                user.getUsername(),
                user.getEmail(),
                user.getRole().getName()
        );
    }
}