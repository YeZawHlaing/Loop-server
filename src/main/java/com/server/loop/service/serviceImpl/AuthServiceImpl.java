package com.server.loop.service.serviceImpl;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.server.loop.common.constant.OtpPurpose;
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
        if (userRepository.existsByEmail(email)) {
            throw new IllegalArgumentException("Email is already registered.");
        }
        if (userRepository.existsByUsername(request.username().trim())) {
            throw new IllegalArgumentException("Username is already taken.");
        }

        String requestedRole = request.roleName() == null ? "NORMAL_USER" : request.roleName().toUpperCase();
        if ("ADMIN".equals(requestedRole)) {
            throw new IllegalArgumentException("Cannot self-register as ADMIN.");
        }

        Role role = roleRepository.findByNameIgnoreCase(requestedRole)
                .orElseThrow(() -> new IllegalArgumentException("Invalid role: " + requestedRole));

        User user = User.builder()
                .username(request.username().trim())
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
                .orElseThrow(() -> new IllegalArgumentException("User not found."));
        user.setEmailVerified(true);
        userRepository.save(user);

        return issueTokenPair(user);
    }

    @Override
    @Transactional
    public void resendRegistrationOtp(String email) {
        String normalized = email.trim().toLowerCase();
        User user = userRepository.findByEmail(normalized)
                .orElseThrow(() -> new IllegalArgumentException("User not found."));
        if (user.isEmailVerified()) {
            throw new IllegalArgumentException("Email is already verified.");
        }
        otpService.issueOtp(normalized, OtpPurpose.REGISTER);
    }

    @Override
    @Transactional
    public AuthResponse login(LoginRequest request) {
        String identifier = request.identifier().trim();
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(identifier, request.password())
        );

        User user = userRepository.findByEmailOrUsername(identifier, identifier)
                .orElseThrow(() -> new IllegalArgumentException("Invalid credentials."));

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