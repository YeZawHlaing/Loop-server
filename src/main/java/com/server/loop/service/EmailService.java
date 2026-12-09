package com.server.loop.service;

public interface EmailService {

    public void sendOtpEmail(String toEmail, String otpCode, int expiryMinutes);
}
