// Copyright (c) 2025-2026 sqidram. Licensed under the Apache License, Version 2.0 (see LICENSE).
package com.sqidram.barkousframework.security.config;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalStateException;
import static org.assertj.core.api.Assertions.assertThatNoException;

import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.web.cors.CorsConfiguration;

/** The CORS settings that are accepted, and the ones that stop the application. */
class CorsSettingsTest {

    @Test
    void noOriginMeansNoCorsConfiguration() {
        assertThat(CorsSettings.toConfiguration(new BarkousSecurityProperties.Cors())).isNull();
    }

    @Test
    void listedOriginsAreTheOnlyOnesAllowed() {
        BarkousSecurityProperties.Cors cors = new BarkousSecurityProperties.Cors();
        cors.setAllowedOrigins(List.of("https://app.example.com", "http://localhost:5173"));

        CorsConfiguration configuration = CorsSettings.toConfiguration(cors);

        assertThat(configuration).isNotNull();
        assertThat(configuration.checkOrigin("https://app.example.com"))
                .isEqualTo("https://app.example.com");
        assertThat(configuration.checkOrigin("http://localhost:5173"))
                .isEqualTo("http://localhost:5173");
        assertThat(configuration.checkOrigin("https://evil.example.org")).isNull();
    }

    @Test
    void originPatternsAllowTheSubDomainsOfOneDomain() {
        BarkousSecurityProperties.Cors cors = new BarkousSecurityProperties.Cors();
        cors.setAllowedOriginPatterns(List.of("https://*.example.com"));
        cors.setAllowCredentials(true);

        CorsConfiguration configuration = CorsSettings.toConfiguration(cors);

        assertThat(configuration).isNotNull();
        assertThat(configuration.checkOrigin("https://app.example.com"))
                .isEqualTo("https://app.example.com");
        assertThat(configuration.checkOrigin("https://example.org")).isNull();
        assertThat(configuration.getAllowCredentials()).isTrue();
    }

    @ParameterizedTest
    @ValueSource(
            strings = {
                "*",
                "https://*",
                "null",
                "NULL",
                "https://app.example.com/",
                "https://app.example.com/path",
                "https://app.example.com?x=1",
                "https://user@app.example.com",
                "ftp://app.example.com",
                "app.example.com",
                "https://app example.com"
            })
    void unsafeOriginsAreRefused(String origin) {
        assertThatIllegalStateException()
                .isThrownBy(() -> CorsSettings.checkOrigin(origin))
                .withMessageContaining("barkous.security.cors.allowed-origins");
    }

    @ParameterizedTest
    @ValueSource(
            strings = {
                "https://app.example.com",
                "http://localhost:3000",
                "http://127.0.0.1:8080",
                "HTTPS://App.Example.com"
            })
    void validOriginsAreAccepted(String origin) {
        assertThatNoException().isThrownBy(() -> CorsSettings.checkOrigin(origin));
    }

    @ParameterizedTest
    @ValueSource(
            strings = {
                "*",
                "https://*",
                "*://*.example.com",
                "https://*.com",
                "https://app.*.com",
                "https://*.example.com/",
                "https://*.example.com:[*]"
            })
    void unsafeOriginPatternsAreRefused(String pattern) {
        assertThatIllegalStateException()
                .isThrownBy(() -> CorsSettings.checkOriginPattern(pattern))
                .withMessageContaining("barkous.security.cors.allowed-origin-patterns");
    }

    @ParameterizedTest
    @ValueSource(
            strings = {
                "https://*.example.com",
                "https://*.example.com:8443",
                "https://app.example.com"
            })
    void validOriginPatternsAreAccepted(String pattern) {
        assertThatNoException().isThrownBy(() -> CorsSettings.checkOriginPattern(pattern));
    }

    @Test
    void wildcardHeadersAreRefusedWithCredentials() {
        BarkousSecurityProperties.Cors cors = new BarkousSecurityProperties.Cors();
        cors.setAllowedOrigins(List.of("https://app.example.com"));
        cors.setAllowCredentials(true);
        cors.setAllowedHeaders(List.of("*"));

        assertThatIllegalStateException()
                .isThrownBy(() -> CorsSettings.toConfiguration(cors))
                .withMessageContaining("allowed-headers");
    }

    @Test
    void wildcardMethodsAreRefusedWithCredentials() {
        BarkousSecurityProperties.Cors cors = new BarkousSecurityProperties.Cors();
        cors.setAllowedOrigins(List.of("https://app.example.com"));
        cors.setAllowCredentials(true);
        cors.setAllowedMethods(List.of("*"));

        assertThatIllegalStateException()
                .isThrownBy(() -> CorsSettings.toConfiguration(cors))
                .withMessageContaining("allowed-methods");
    }

    @Test
    void wildcardExposedHeadersAreRefusedWithCredentials() {
        BarkousSecurityProperties.Cors cors = new BarkousSecurityProperties.Cors();
        cors.setAllowedOrigins(List.of("https://app.example.com"));
        cors.setAllowCredentials(true);
        cors.setExposedHeaders(List.of("*"));

        assertThatIllegalStateException()
                .isThrownBy(() -> CorsSettings.toConfiguration(cors))
                .withMessageContaining("exposed-headers");
    }

    @Test
    void allowAnyOriginOpensTheApiToEverySite() {
        BarkousSecurityProperties.Cors cors = new BarkousSecurityProperties.Cors();
        cors.setAllowAnyOrigin(true);

        CorsConfiguration configuration = CorsSettings.toConfiguration(cors);

        assertThat(configuration).isNotNull();
        assertThat(configuration.getAllowedOrigins()).containsExactly("*");
        assertThat(configuration.checkOrigin("https://any.example.org")).isEqualTo("*");
        assertThat(configuration.getAllowCredentials()).isFalse();
    }

    @Test
    void allowAnyOriginIsRefusedWithCredentials() {
        BarkousSecurityProperties.Cors cors = new BarkousSecurityProperties.Cors();
        cors.setAllowAnyOrigin(true);
        cors.setAllowCredentials(true);

        assertThatIllegalStateException()
                .isThrownBy(() -> CorsSettings.toConfiguration(cors))
                .withMessageContaining("allow-any-origin")
                .withMessageContaining("allow-credentials");
    }

    @Test
    void allowAnyOriginIsRefusedWithAListOfOrigins() {
        BarkousSecurityProperties.Cors cors = new BarkousSecurityProperties.Cors();
        cors.setAllowAnyOrigin(true);
        cors.setAllowedOrigins(List.of("https://app.example.com"));

        assertThatIllegalStateException()
                .isThrownBy(() -> CorsSettings.toConfiguration(cors))
                .withMessageContaining("allow-any-origin");
    }

    @Test
    void allowAnyOriginIsRefusedWithOriginPatterns() {
        BarkousSecurityProperties.Cors cors = new BarkousSecurityProperties.Cors();
        cors.setAllowAnyOrigin(true);
        cors.setAllowedOriginPatterns(List.of("https://*.example.com"));

        assertThatIllegalStateException()
                .isThrownBy(() -> CorsSettings.toConfiguration(cors))
                .withMessageContaining("allow-any-origin");
    }

    @Test
    void theWildcardErrorPointsToAllowAnyOrigin() {
        assertThatIllegalStateException()
                .isThrownBy(() -> CorsSettings.checkOrigin("*"))
                .withMessageContaining("allow-any-origin: true");
    }

    @Test
    void wildcardHeadersAreAcceptedWithoutCredentials() {
        BarkousSecurityProperties.Cors cors = new BarkousSecurityProperties.Cors();
        cors.setAllowedOrigins(List.of("https://app.example.com"));
        cors.setAllowedHeaders(List.of("*"));

        assertThat(CorsSettings.toConfiguration(cors)).isNotNull();
    }
}
