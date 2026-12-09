package com.server.loop.service.serviceImpl;

import com.server.loop.common.constant.OtpPurpose;
import com.server.loop.models.OtpVerification;
import com.server.loop.repositories.OtpVerificationRepository;
import com.server.loop.service.EmailService;
import com.server.loop.service.OtpService;
import java.security.SecureRandom;
import java.time.Instant;
import java.time.temporal.ChronoUnit;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class OtpServiceImpl implements OtpService {

    private static final SecureRandom RANDOM = new SecureRandom();

    private final OtpVerificationRepository otpRepository;
    private final PasswordEncoder passwordEncoder;
    private final EmailService emailService;

    @Value("${app.otp.expiration-minutes:5}")
    private int expirationMinutes;

    @Value("${app.otp.max-attempts:5}")
    private int maxAttempts;

    @Transactional
    public void issueOtp(String email, OtpPurpose purpose) {
        // Invalidate previous active OTP if present
        otpRepository.findTopByEmailAndPurposeAndUsedFalseOrderByCreatedAtDesc(email, purpose)
                .ifPresent(existing -> {
                    existing.setUsed(true);
                    otpRepository.save(existing);
                });

        String rawOtp = String.format("%06d", RANDOM.nextInt(1_000_000));
        OtpVerification record = OtpVerification.builder()
                .email(email)
                .otpHash(passwordEncoder.encode(rawOtp))
                .purpose(purpose)
                .expiresAt(Instant.now().plus(expirationMinutes, ChronoUnit.MINUTES))
                .build();

        otpRepository.save(record);
        emailService.sendOtpEmail(email, rawOtp, expirationMinutes);
    }

    @Transactional
    public void verifyOtp(String email, String rawOtp, OtpPurpose purpose) {
        OtpVerification record = otpRepository
                .findTopByEmailAndPurposeAndUsedFalseOrderByCreatedAtDesc(email, purpose)
                .orElseThrow(() -> new IllegalArgumentException("No active OTP found. Please request a new code."));

        if (record.getExpiresAt().isBefore(Instant.now())) {
            record.setUsed(true);
            otpRepository.save(record);
            throw new IllegalArgumentException("OTP has expired. Please request a new code.");
        }

        if (record.getAttempts() >= maxAttempts) {
            record.setUsed(true);
            otpRepository.save(record);
            throw new IllegalArgumentException("Too many invalid OTP attempts. Request a new code.");
        }

        if (!passwordEncoder.matches(rawOtp, record.getOtpHash())) {
            record.setAttempts(record.getAttempts() + 1);
            otpRepository.save(record);
            throw new IllegalArgumentException("Invalid OTP code.");
        }

        record.setUsed(true);
        otpRepository.save(record);
    }
}
