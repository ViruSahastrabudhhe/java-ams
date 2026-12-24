package com.dem_ams.config;

import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Component;

import java.util.Collection;
import java.util.List;
import java.util.Map;

@Component
public class JwtClaimsReader {
    public boolean hasRealmRole(Jwt jwt, String role) {
        return getRealmRoles(jwt).contains(role);
    }

    public Collection<?> getRealmRoles(Jwt jwt) {
        Map<String, Object> realmAccess = jwt.getClaimAsMap("realm_access");

        if (realmAccess == null) {
            return List.of();
        }

        Object value = realmAccess.get("roles");

        if (value instanceof Collection) {
            Collection<?> roles = (Collection<?>) value;
            return roles;
        }

        return List.of();
    }
}
