// Copyright (c) 2025-2026 sqidram. Licensed under the Apache License, Version 2.0 (see LICENSE).
package com.sqidram.barkousframework.security.idp;

import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.springframework.security.oauth2.jwt.Jwt;

/**
 * {@link IdentityProviderProfile} that reads the user name and the roles from configured claims.
 *
 * <p>A claim can be a dotted path, such as {@code realm_access.roles} for Keycloak. A roles claim
 * can be a list or a text separated by spaces or commas.
 */
public class ClaimBasedIdentityProviderProfile implements IdentityProviderProfile {

    private final List<String> principalClaims;
    private final List<String> rolesClaims;

    public ClaimBasedIdentityProviderProfile(
            List<String> principalClaims, List<String> rolesClaims) {
        this.principalClaims = List.copyOf(principalClaims);
        this.rolesClaims = List.copyOf(rolesClaims);
    }

    public List<String> getPrincipalClaims() {
        return principalClaims;
    }

    public List<String> getRolesClaims() {
        return rolesClaims;
    }

    @Override
    public String principalName(Jwt jwt) {
        for (String claim : principalClaims) {
            Object value = read(jwt.getClaims(), claim);
            if (value instanceof String text && !text.isBlank()) {
                return text;
            }
        }
        return null;
    }

    @Override
    public Collection<String> roles(Jwt jwt) {
        Set<String> roles = new LinkedHashSet<>();
        for (String claim : rolesClaims) {
            Object value = read(jwt.getClaims(), claim);
            if (value instanceof Collection<?> values) {
                values.stream().map(String::valueOf).filter(r -> !r.isBlank()).forEach(roles::add);
            } else if (value instanceof String text) {
                for (String role : text.split("[\\s,]+")) {
                    if (!role.isBlank()) {
                        roles.add(role);
                    }
                }
            }
        }
        return roles;
    }

    private static Object read(Map<String, Object> claims, String path) {
        Object current = claims;
        for (String segment : path.split("\\.")) {
            if (!(current instanceof Map<?, ?> map)) {
                return null;
            }
            current = map.get(segment);
        }
        return current;
    }
}
