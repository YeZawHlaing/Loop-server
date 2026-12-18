package com.server.loop.security;

import java.io.IOException;

import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/** 401 JSON for missing/invalid/expired tokens, so the client knows to refresh or sign in. */
@Component
public class RestAuthenticationEntryPoint implements AuthenticationEntryPoint {

    @Override
    public void commence(HttpServletRequest request, HttpServletResponse response,
                         AuthenticationException authException) throws IOException {
        Object reason = request.getAttribute(JwtAuthenticationFilter.AUTH_ERROR_ATTRIBUTE);
        String message = reason != null ? reason.toString() : "Authentication is required.";
        if ("Access token expired.".equals(message)) {
            response.setHeader("WWW-Authenticate", "Bearer error=\"invalid_token\", error_description=\"expired\"");
        } else {
            response.setHeader("WWW-Authenticate", "Bearer");
        }
        SecurityErrorWriter.write(request, response, HttpServletResponse.SC_UNAUTHORIZED, "Unauthorized", message);
    }
}

