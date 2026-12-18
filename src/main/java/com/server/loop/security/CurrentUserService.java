package com.server.loop.security;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.AuthenticationCredentialsNotFoundException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import com.server.loop.models.User;
import com.server.loop.repositories.UserRepository;

import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;

/**
 * Single entry point for "who is calling?" checks.
 * Services must derive the acting user from here, never from request bodies.
 */
@Component
@RequiredArgsConstructor
public class CurrentUserService {

    public static final String ROLE_ADMIN = "ROLE_ADMIN";

    private final UserRepository userRepository;

    /** Authenticated principal or {@link AuthenticationCredentialsNotFoundException} (mapped to 401). */
    public CustomUserDetails current() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !(auth.getPrincipal() instanceof CustomUserDetails details)) {
            throw new AuthenticationCredentialsNotFoundException("Authentication is required.");
        }
        return details;
    }

    /** Whether a valid JWT was supplied (useful on public endpoints). */
    public boolean isAuthenticated() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        return auth != null && auth.getPrincipal() instanceof CustomUserDetails;
    }

    public Long currentUserId() {
        return current().getId();
    }

    /** Managed JPA entity of the caller. */
    public User currentUser() {
        Long id = currentUserId();
        return userRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("User not found with id: " + id));
    }

    public boolean isAdmin() {
        return isAuthenticated() && hasRole(ROLE_ADMIN);
    }

    public boolean hasRole(String role) {
        String expected = role.startsWith("ROLE_") ? role : "ROLE_" + role;
        return current().getAuthorities().stream().anyMatch(a -> expected.equals(a.getAuthority()));
    }

    /** Throws 403 unless the caller owns the resource or is ADMIN. */
    public void assertOwnerOrAdmin(Long ownerUserId) {
        if (isAdmin()) {
            return;
        }
        if (ownerUserId == null || !ownerUserId.equals(currentUserId())) {
            throw new AccessDeniedException("You do not have permission to access this resource.");
        }
    }

    /**
     * Resolves the target user for a create/update request: admins may act on behalf of
     * {@code requestedUserId}; everyone else always acts as themselves.
     */
    public Long resolveTargetUserId(Long requestedUserId) {
        if (isAdmin() && requestedUserId != null) {
            return requestedUserId;
        }
        return currentUserId();
    }
}

