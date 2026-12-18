package com.server.loop.security;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.server.loop.models.User;
import com.server.loop.repositories.UserRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;

    /** Used by the login flow: identifier may be an email or a username (case-insensitive). */
    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String identifier) throws UsernameNotFoundException {
        User user = userRepository.findByEmailOrUsernameWithRole(identifier == null ? "" : identifier.trim())
                .orElseThrow(() -> new UsernameNotFoundException("Invalid credentials."));
        return new CustomUserDetails(user);
    }

    /** Used by the JWT filter: the token subject is the immutable user id. */
    @Transactional(readOnly = true)
    public CustomUserDetails loadUserById(Long id) throws UsernameNotFoundException {
        User user = userRepository.findByIdWithRole(id)
                .orElseThrow(() -> new UsernameNotFoundException("User not found."));
        return new CustomUserDetails(user);
    }
}
