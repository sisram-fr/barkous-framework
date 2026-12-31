// Copyright (c) 2025-2026 sqidram. Licensed under the Apache License, Version 2.0 (see LICENSE).
package com.sqidram.barkousframework.security.idp;

import static com.sqidram.barkousframework.security.test.Jwts.jwt;
import static org.assertj.core.api.Assertions.assertThat;

import com.sqidram.barkousframework.security.config.BarkousSecurityProperties;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

class IdentityProviderProfilesTest {

    private static BarkousSecurityProperties.IdentityProvider settings(IdentityProviderType type) {
        BarkousSecurityProperties.IdentityProvider settings =
                new BarkousSecurityProperties.IdentityProvider();
        settings.setType(type);
        return settings;
    }

    @Test
    void keycloakReadsPreferredUsernameRealmRolesAndClientRoles() {
        BarkousSecurityProperties.IdentityProvider settings =
                settings(IdentityProviderType.KEYCLOAK);
        settings.setClientId("student-api");
        IdentityProviderProfile profile = IdentityProviderProfiles.from(settings);

        var token =
                jwt(
                        Map.of(
                                "sub",
                                "1234",
                                "preferred_username",
                                "alice",
                                "realm_access",
                                Map.of("roles", List.of("USER")),
                                "resource_access",
                                Map.of(
                                        "student-api", Map.of("roles", List.of("ADMIN")),
                                        "other-api", Map.of("roles", List.of("IGNORED")))));

        assertThat(profile.principalName(token)).isEqualTo("alice");
        assertThat(profile.roles(token)).containsExactly("USER", "ADMIN");
    }

    @Test
    void entraIdFallsBackToUpnAndReadsRolesClaim() {
        IdentityProviderProfile profile =
                IdentityProviderProfiles.from(settings(IdentityProviderType.ENTRA_ID));

        var token = jwt(Map.of("sub", "x", "upn", "bob@contoso.com", "roles", List.of("Reader")));

        assertThat(profile.principalName(token)).isEqualTo("bob@contoso.com");
        assertThat(profile.roles(token)).containsExactly("Reader");
    }

    @Test
    void genericPrefersEmailAndSplitsSpaceOrCommaSeparatedRoles() {
        IdentityProviderProfile profile =
                IdentityProviderProfiles.from(settings(IdentityProviderType.GENERIC));

        var token =
                jwt(
                        Map.of(
                                "sub", "x",
                                "email", "carol@example.com",
                                "preferred_username", "carol",
                                "roles", "read write,admin"));

        assertThat(profile.principalName(token)).isEqualTo("carol@example.com");
        assertThat(profile.roles(token)).containsExactly("read", "write", "admin");
    }

    @Test
    void configuredClaimsOverrideThePreset() {
        BarkousSecurityProperties.IdentityProvider settings =
                settings(IdentityProviderType.KEYCLOAK);
        settings.setPrincipalClaims(List.of("custom.login"));
        settings.setRolesClaims(List.of("groups"));
        IdentityProviderProfile profile = IdentityProviderProfiles.from(settings);

        var token =
                jwt(
                        Map.of(
                                "sub",
                                "x",
                                "preferred_username",
                                "ignored",
                                "custom",
                                Map.of("login", "dave"),
                                "groups",
                                List.of("teachers")));

        assertThat(profile.principalName(token)).isEqualTo("dave");
        assertThat(profile.roles(token)).containsExactly("teachers");
    }

    @Test
    void principalIsNullWhenNoExpectedClaimIsPresent() {
        BarkousSecurityProperties.IdentityProvider settings =
                settings(IdentityProviderType.GENERIC);
        settings.setPrincipalClaims(List.of("email"));
        IdentityProviderProfile profile = IdentityProviderProfiles.from(settings);

        assertThat(profile.principalName(jwt(Map.of("sub", "x")))).isNull();
    }
}
