package com.server.loop.config;

import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.support.TransactionTemplate;

import com.server.loop.models.Role;
import com.server.loop.models.User;
import com.server.loop.repositories.RoleRepository;
import com.server.loop.repositories.UserRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * Seeds the fixed role set used by {@link SecurityConfig} and (optionally) the first admin.
 * Replaces the old "POST /roles is permitAll" workaround.
 */
@Slf4j
@Configuration
@RequiredArgsConstructor
public class AdminDataSeeder {

    public static final List<String> BASE_ROLES = List.of("USER", "SHOP_OWNER", "INFLUENCER_BLOGGER", "ADMIN");

    private final RoleRepository roleRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final TransactionTemplate transactionTemplate;

    @Value("${app.admin.enabled:false}")
    private boolean enabled;

    @Value("${app.admin.username:admin}")
    private String adminUsername;

    @Value("${app.admin.email:admin@loop.local}")
    private String adminEmail;

    @Value("${app.admin.password:}")
    private String adminPassword;

    @Bean
    CommandLineRunner seedRolesAndAdmin() {
        return args -> transactionTemplate.executeWithoutResult(status -> {
            for (String roleName : BASE_ROLES) {
                if (!roleRepository.existsByNameIgnoreCase(roleName)) {
                    roleRepository.save(Role.builder().name(roleName).build());
                    log.info("Seeded role {}", roleName);
                }
            }

            if (!enabled || adminPassword == null || adminPassword.isBlank()) {
                return;
            }

            Role adminRole = roleRepository.findByNameIgnoreCase("ADMIN").orElseThrow();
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
            log.info("Seeded admin account '{}'", normalizedUsername);
        });
    }
}
