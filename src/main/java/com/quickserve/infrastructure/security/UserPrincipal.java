package com.quickserve.infrastructure.security;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.Collections;
import java.util.UUID;

/**
 * Immutable principal stored in the {@link org.springframework.security.core.context.SecurityContextHolder}
 * after a successful JWT authentication.
 *
 * We implement {@link UserDetails} so Spring Security can treat it as a
 * first-class authentication principal, but we carry only the userId —
 * no username/password concepts needed for OTP-based auth.
 */
public record UserPrincipal(UUID userId) implements UserDetails {

    // UserDetails — Spring Security requires these; we provide safe defaults.

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return Collections.emptyList();   // Role-based auth can be added here later
    }

    @Override
    public String getPassword() {
        return null;    // No password in OTP-based auth
    }

    @Override
    public String getUsername() {
        return userId.toString();
    }

    @Override public boolean isAccountNonExpired()  { return true; }
    @Override public boolean isAccountNonLocked()   { return true; }
    @Override public boolean isCredentialsNonExpired() { return true; }
    @Override public boolean isEnabled()            { return true; }
}