package com.peerlearn.analytics.security;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.context.annotation.RequestScope;

/**
 * Header-based CurrentUserProvider. Reads X-User-Id and X-User-Role from
 * the HTTP request (set by the Gateway). This is the default implementation
 * (analytics.security.mode=header). Replace with a JWT/Keycloak implementation
 * when integrating with the group infrastructure.
 */
@RequestScope
public class HeaderCurrentUserProvider implements CurrentUserProvider {

    private final Long userId;
    private final String role;

    public HeaderCurrentUserProvider(HttpServletRequest request) {
        String rawId = request.getHeader("X-User-Id");
        this.userId = (rawId != null && !rawId.isBlank()) ? parseLong(rawId) : null;
        String rawRole = request.getHeader("X-User-Role");
        this.role = (rawRole != null && !rawRole.isBlank()) ? rawRole.toUpperCase() : null;
    }

    private Long parseLong(String s) {
        try { return Long.parseLong(s.trim()); } catch (NumberFormatException e) { return null; }
    }

    @Override
    public Long getUserId() { return userId; }

    @Override
    public String getRole() { return role; }
}
