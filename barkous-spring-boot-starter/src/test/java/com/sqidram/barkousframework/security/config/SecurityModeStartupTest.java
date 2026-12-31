// Copyright (c) 2025-2026 sqidram. Licensed under the Apache License, Version 2.0 (see LICENSE).
package com.sqidram.barkousframework.security.config;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;

import com.sqidram.barkousframework.security.idp.IdentityProviderProfile;
import java.util.Collection;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.security.autoconfigure.SecurityAutoConfiguration;
import org.springframework.boot.test.context.runner.WebApplicationContextRunner;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;

/** Which security mode starts, and when the application refuses to start. */
class SecurityModeStartupTest {

    private final WebApplicationContextRunner runner =
            new WebApplicationContextRunner()
                    .withConfiguration(
                            AutoConfigurations.of(
                                    SecurityAutoConfiguration.class,
                                    BarkousSecurityAutoConfiguration.class));

    @Test
    void securityIsEnabledByDefaultAndRequiresAnIdentityProvider() {
        runner.run(context -> {
            assertThat(context).hasFailed();
            assertThat(context.getStartupFailure())
                    .rootCause()
                    .hasMessageContaining("no identity provider is configured");
        });
    }

    @Test
    void securityIsEnabledByDefaultWithAJwtDecoder() {
        runner.withBean(JwtDecoder.class, () -> mock(JwtDecoder.class))
                .run(context -> {
                    assertThat(context).hasNotFailed();
                    assertThat(context).hasBean("barkousSecuredFilterChain");
                    assertThat(context).doesNotHaveBean("barkousUnsecuredFilterChain");
                });
    }

    @Test
    void disablingSecurityOutsideAllowedProfilesPreventsStartup() {
        runner.withPropertyValues("barkous.security.enabled=false", "spring.profiles.active=prod")
                .run(context -> {
                    assertThat(context).hasFailed();
                    assertThat(context.getStartupFailure())
                            .rootCause()
                            .hasMessageContaining("only allowed");
                });
    }

    @Test
    void disablingSecurityIsAcceptedInTheLocalProfile() {
        runner.withPropertyValues("barkous.security.enabled=false", "spring.profiles.active=local")
                .run(context -> {
                    assertThat(context).hasNotFailed();
                    assertThat(context).hasBean("barkousUnsecuredFilterChain");
                    assertThat(context).doesNotHaveBean("barkousSecuredFilterChain");
                });
    }

    @Test
    void aWildcardCorsOriginPreventsStartup() {
        runner.withBean(JwtDecoder.class, () -> mock(JwtDecoder.class))
                .withPropertyValues("barkous.security.cors.allowed-origins=*")
                .run(context -> {
                    assertThat(context).hasFailed();
                    assertThat(context.getStartupFailure())
                            .rootCause()
                            .hasMessageContaining("barkous.security.cors.allowed-origins");
                });
    }

    @Test
    void anyOriginCanBeAllowedOnPurpose() {
        runner.withBean(JwtDecoder.class, () -> mock(JwtDecoder.class))
                .withPropertyValues("barkous.security.cors.allow-any-origin=true")
                .run(context -> assertThat(context).hasNotFailed());
    }

    @Test
    void anyOriginWithCredentialsPreventsStartup() {
        runner.withBean(JwtDecoder.class, () -> mock(JwtDecoder.class))
                .withPropertyValues(
                        "barkous.security.cors.allow-any-origin=true",
                        "barkous.security.cors.allow-credentials=true")
                .run(context -> {
                    assertThat(context).hasFailed();
                    assertThat(context.getStartupFailure())
                            .rootCause()
                            .hasMessageContaining("allow-any-origin");
                });
    }

    @Test
    void listedCorsOriginsAreAcceptedAtStartup() {
        runner.withBean(JwtDecoder.class, () -> mock(JwtDecoder.class))
                .withPropertyValues(
                        "barkous.security.cors.allowed-origins=https://app.example.com,http://localhost:5173")
                .run(context -> assertThat(context).hasNotFailed());
    }

    @Test
    void applicationCanPlugItsOwnIdentityProvider() {
        IdentityProviderProfile custom =
                new IdentityProviderProfile() {
                    @Override
                    public String principalName(Jwt jwt) {
                        return jwt.getClaimAsString("login");
                    }

                    @Override
                    public Collection<String> roles(Jwt jwt) {
                        return List.of();
                    }
                };
        runner.withBean(JwtDecoder.class, () -> mock(JwtDecoder.class))
                .withBean(IdentityProviderProfile.class, () -> custom)
                .run(context ->
                        assertThat(context.getBean(IdentityProviderProfile.class))
                                .isSameAs(custom));
    }
}
