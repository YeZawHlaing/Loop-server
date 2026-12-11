package com.server.loop.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.server.loop.models.Role;
import com.server.loop.models.User;
import com.server.loop.repositories.RoleRepository;
import com.server.loop.repositories.UserRepository;

import lombok.RequiredArgsConstructor;

@Configuration
@RequiredArgsConstructor
public class AdminDataSeeder {

    private final RoleRepository roleRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.admin.enabled:false}")
    private boolean enabled;

    @Value("${app.admin.username:admin}")
    private String adminUsername;

    @Value("${app.admin.email:admin@loop.local}")
    private String adminEmail;

    @Value("${app.admin.password:}")
    private String adminPassword;

    @Bean
    CommandLineRunner seedAdminAccount() {
        return args -> {
            if (!enabled || adminPassword == null || adminPassword.isBlank()) {
                return;
            }

            Role adminRole = roleRepository.findByNameIgnoreCase("ADMIN")
                    .orElseGet(() -> roleRepository.save(
                            Role.builder().name("ADMIN").build()
                    ));

            String normalizedEmail = adminEmail.trim().toLowerCase();
            String normalizedUsername = adminUsername.trim();

            if (userRepository.existsByEmail(normalizedEmail) || userRepository.existsByUsername(normalizedUsername)) {
                return;
            }

            User admin = User.builder()
                    .username(normalizedUsername)
                    .email(normalizedEmail)
                    .password(passwordEncoder.encode(adminPassword))
                    .role(adminRole)
                    .emailVerified(true)
                    .build();

            userRepository.save(admin);
        };
    }
}