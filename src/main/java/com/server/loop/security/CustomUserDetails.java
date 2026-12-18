package com.server.loop.security;

import java.util.Collection;
import java.util.List;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import com.server.loop.models.User;

import lombok.Getter;

@Getter
public class CustomUserDetails implements UserDetails {

    private final Long id;
    private final String username;
    private final String email;
    private final String password;
    private final String roleName;
    private final boolean enabled;
    private final boolean deleted;
    private final Collection<? extends GrantedAuthority> authorities;

    public CustomUserDetails(User user) {
        this.id = user.getId();
        this.username = user.getUsername();
        this.email = user.getEmail();
        this.password = user.getPassword();
        String rawRole = user.getRole() != null && user.getRole().getName() != null
                ? user.getRole().getName().trim().toUpperCase()
                : "USER";
        this.roleName = rawRole.startsWith("ROLE_") ? rawRole : "ROLE_" + rawRole;
        this.deleted = user.isDeleted();
        this.enabled = user.isEmailVerified();
        this.authorities = List.of(new SimpleGrantedAuthority(this.roleName));
    }

    /** Role without the ROLE_ prefix, e.g. SHOP_OWNER. */
    public String getPlainRole() {
        return roleName.substring("ROLE_".length());
    }

    @Override
    public boolean isAccountNonExpired() { return true; }

    @Override
    public boolean isAccountNonLocked() { return !deleted; }

    @Override
    public boolean isCredentialsNonExpired() { return true; }
}
