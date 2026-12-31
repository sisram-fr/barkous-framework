// Copyright (c) 2025-2026 sqidram. Licensed under the Apache License, Version 2.0 (see LICENSE).
package com.sqidram.barkousframework.security.idp;

import com.sqidram.barkousframework.security.config.BarkousSecurityProperties;
import java.util.ArrayList;
import java.util.List;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;

/**
 * Builds the {@link IdentityProviderProfile} matching {@code barkous.security.identity-provider}.
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class IdentityProviderProfiles {

    /** Builds the profile of the configured preset, with the configured overrides applied. */
    public static ClaimBasedIdentityProviderProfile from(
            BarkousSecurityProperties.IdentityProvider settings) {
        List<String> principalClaims =
                settings.getPrincipalClaims().isEmpty()
                        ? defaultPrincipalClaims(settings.getType())
                        : settings.getPrincipalClaims();
        List<String> rolesClaims =
                settings.getRolesClaims().isEmpty()
                        ? defaultRolesClaims(settings.getType(), settings.getClientId())
                        : settings.getRolesClaims();
        return new ClaimBasedIdentityProviderProfile(principalClaims, rolesClaims);
    }

    static List<String> defaultPrincipalClaims(IdentityProviderType type) {
        return switch (type) {
            case KEYCLOAK -> List.of("preferred_username", "email", "sub");
            case ENTRA_ID -> List.of("preferred_username", "upn", "email", "oid", "sub");
            case GENERIC -> List.of("email", "preferred_username", "username", "sub");
        };
    }

    static List<String> defaultRolesClaims(IdentityProviderType type, String clientId) {
        return switch (type) {
            case KEYCLOAK -> {
                List<String> claims = new ArrayList<>(List.of("realm_access.roles"));
                if (clientId != null && !clientId.isBlank()) {
                    claims.add("resource_access." + clientId + ".roles");
                }
                yield claims;
            }
            case ENTRA_ID, GENERIC -> List.of("roles");
        };
    }
}
