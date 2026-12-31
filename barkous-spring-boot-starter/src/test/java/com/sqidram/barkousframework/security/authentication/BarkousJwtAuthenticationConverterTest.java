// Copyright (c) 2025-2026 sqidram. Licensed under the Apache License, Version 2.0 (see LICENSE).
package com.sqidram.barkousframework.security.authentication;

import static com.sqidram.barkousframework.security.test.Jwts.jwt;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.sqidram.barkousframework.kernel.security.ModuleAccess;
import com.sqidram.barkousframework.kernel.security.Role;
import com.sqidram.barkousframework.kernel.security.UserDirectory;
import com.sqidram.barkousframework.kernel.security.UserProfile;
import com.sqidram.barkousframework.security.idp.ClaimBasedIdentityProviderProfile;
import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.oauth2.server.resource.InvalidBearerTokenException;

class BarkousJwtAuthenticationConverterTest {

    private final ClaimBasedIdentityProviderProfile keycloakLike =
            new ClaimBasedIdentityProviderProfile(
                    List.of("preferred_username"), List.of("realm_access.roles"));

    private final Map<String, Object> aliceClaims =
            Map.of(
                    "sub", "id-1",
                    "preferred_username", "alice",
                    "email", "alice@example.com",
                    "given_name", "Alice",
                    "family_name", "Martin",
                    "realm_access", Map.of("roles", List.of("USER")));

    @Test
    void withoutDirectoryTheUserComesFromTheTokenClaims() {
        var converter = new BarkousJwtAuthenticationConverter(keycloakLike, null, "ROLE_");

        var authentication = (BarkousAuthenticationToken) converter.convert(jwt(aliceClaims));

        AuthenticatedUser user = authentication.getPrincipal();
        assertThat(user.id()).isEqualTo("id-1");
        assertThat(user.username()).isEqualTo("alice");
        assertThat(user.email()).isEqualTo("alice@example.com");
        assertThat(user.firstName()).isEqualTo("Alice");
        assertThat(user.familyName()).isEqualTo("Martin");
        assertThat(authentication.getName()).isEqualTo("alice");
        assertThat(authentication.getAuthorities())
                .extracting(GrantedAuthority::getAuthority)
                .containsExactly("ROLE_USER");
        assertThat(authentication.getToken().getTokenValue()).isEqualTo("token-value");
    }

    @Test
    void withDirectoryTheProfileAndModuleRolesAreAdded() {
        UserDirectory directory = mock(UserDirectory.class);
        when(directory.findByUsername("alice"))
                .thenReturn(
                        Optional.of(
                                UserProfile.builder()
                                        .id("dir-1")
                                        .username("alice")
                                        .email("alice@school.org")
                                        .modules(
                                                List.of(
                                                        new ModuleAccess(
                                                                "students",
                                                                List.of(
                                                                        new Role("read"),
                                                                        new Role("bulk edit")))))
                                        .build()));
        var converter = new BarkousJwtAuthenticationConverter(keycloakLike, directory, "ROLE_");

        var authentication = (BarkousAuthenticationToken) converter.convert(jwt(aliceClaims));

        assertThat(authentication.getPrincipal().id()).isEqualTo("dir-1");
        assertThat(authentication.getPrincipal().email()).isEqualTo("alice@school.org");
        assertThat(authentication.getAuthorities())
                .extracting(GrantedAuthority::getAuthority)
                .containsExactly("ROLE_USER", "STUDENTS_READ", "STUDENTS_BULK_EDIT");
    }

    @Test
    void userUnknownToTheDirectoryIsRejected() {
        UserDirectory directory = mock(UserDirectory.class);
        when(directory.findByUsername("alice")).thenReturn(Optional.empty());
        var converter = new BarkousJwtAuthenticationConverter(keycloakLike, directory, "ROLE_");

        assertThatThrownBy(() -> converter.convert(jwt(aliceClaims)))
                .isInstanceOf(UnknownUserException.class);
    }

    @Test
    void tokenWithoutPrincipalClaimIsRejected() {
        var converter = new BarkousJwtAuthenticationConverter(keycloakLike, null, "ROLE_");

        assertThatThrownBy(() -> converter.convert(jwt(Map.of("sub", "id-1"))))
                .isInstanceOf(InvalidBearerTokenException.class);
    }

    @Test
    void cachingDirectoryCallsTheDelegateOncePerKnownUser() {
        UserDirectory directory = mock(UserDirectory.class);
        UserProfile profile = UserProfile.builder().username("alice").build();
        when(directory.findByUsername("alice")).thenReturn(Optional.of(profile));
        when(directory.findByUsername("ghost")).thenReturn(Optional.empty());
        var cached = new CachingUserDirectory(directory, Duration.ofMinutes(5), 100);

        assertThat(cached.findByUsername("alice")).contains(profile);
        assertThat(cached.findByUsername("alice")).contains(profile);
        assertThat(cached.findByUsername("ghost")).isEmpty();
        assertThat(cached.findByUsername("ghost")).isEmpty();

        verify(directory, times(1)).findByUsername("alice");
        verify(directory, times(2)).findByUsername("ghost");
    }
}
