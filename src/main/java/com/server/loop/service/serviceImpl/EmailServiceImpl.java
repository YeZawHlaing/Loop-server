package com.server.loop.service.serviceImpl;

import com.server.loop.service.EmailService;
import lombok.RequiredArgsConstructor;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class EmailServiceImpl implements EmailService {

    private final JavaMailSender mailSender;

    @Async
    public void sendOtpEmail(String toEmail, String otpCode, int expiryMinutes) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(toEmail);
        message.setSubject("Loop Verification Code: " + otpCode);
        message.setText(
                "Your Loop verification code is: " + otpCode + "\n\n"
                        + "This code expires in " + expiryMinutes + " minutes. Do not share it with anyone."
        );
        mailSender.send(message);
    }
}
