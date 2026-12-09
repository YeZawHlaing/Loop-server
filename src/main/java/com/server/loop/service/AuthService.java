package com.server.loop.service;

import com.server.loop.dto.auth.request.LoginRequest;
import com.server.loop.dto.auth.request.RegisterRequest;
import com.server.loop.dto.auth.request.VerifyOtpRequest;
import com.server.loop.dto.auth.response.AuthResponse;

public interface AuthService {

    public void register(RegisterRequest request);
    public AuthResponse verifyRegistrationOtp(VerifyOtpRequest request);
    public void resendRegistrationOtp(String email);
    public AuthResponse login(LoginRequest request);
    public AuthResponse refresh(String rawRefreshToken);
    public void logout(String rawRefreshToken);
}
