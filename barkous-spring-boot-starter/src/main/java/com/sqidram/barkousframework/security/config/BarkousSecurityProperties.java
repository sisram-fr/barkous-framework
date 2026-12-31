// Copyright (c) 2025-2026 sqidram. Licensed under the Apache License, Version 2.0 (see LICENSE).
package com.sqidram.barkousframework.security.config;

import com.sqidram.barkousframework.security.idp.IdentityProviderType;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Security settings ({@code barkous.security.*}).
 *
 * <p>The identity provider itself (issuer, keys, audiences) is set with the standard Spring Boot
 * properties {@code spring.security.oauth2.resourceserver.jwt.*}. These settings only say how
 * Barkous reads the user and the roles from the tokens.
 */
@Data
@ConfigurationProperties(prefix = "barkous.security")
public class BarkousSecurityProperties {

    /**
     * Whether requests must carry a valid access token. Secure by default: it can only be turned
     * off when one of {@link #disableAllowedProfiles} is active.
     */
    private boolean enabled = true;

    /** Profiles in which {@code barkous.security.enabled=false} is accepted. */
    private List<String> disableAllowedProfiles = new ArrayList<>(List.of("local", "dev", "test"));

    /** Ant-style paths reachable without a token. */
    private List<String> publicPaths =
            new ArrayList<>(List.of("/actuator/health", "/actuator/health/**", "/error"));

    private IdentityProvider identityProvider = new IdentityProvider();

    private UserDirectoryCache userDirectory = new UserDirectoryCache();

    private Cors cors = new Cors();

    private DevUser devUser = new DevUser();

    /** How the claims of the access token are read. */
    @Data
    public static class IdentityProvider {

        /** Preset of claim mappings matching a known identity provider. */
        private IdentityProviderType type = IdentityProviderType.GENERIC;

        /**
         * Claims holding the principal name, by order of priority. Empty means the preset default.
         */
        private List<String> principalClaims = new ArrayList<>();

        /**
         * Claims holding the roles, as dotted paths ({@code realm_access.roles}). Empty means the
         * preset default.
         */
        private List<String> rolesClaims = new ArrayList<>();

        /**
         * OAuth2 client id of this API. With Keycloak, its client roles ({@code
         * resource_access.<client-id>.roles}) are added to the realm roles.
         */
        private String clientId;

        /** Prefix added to the roles read from the token. */
        private String authorityPrefix = "ROLE_";
    }

    /** Cache placed in front of the application's {@code UserDirectory}. */
    @Data
    public static class UserDirectoryCache {

        /** How long a profile is kept. {@code 0} disables the cache. */
        private Duration cacheTtl = Duration.ofMinutes(5);

        /** Maximum number of cached profiles. */
        private long cacheMaxSize = 10_000;
    }

    /**
     * Cross-origin settings. No origin is allowed unless listed. A wildcard origin ({@code *}) is
     * refused at startup: use {@link #allowAnyOrigin} to open the API to every site on purpose.
     */
    @Data
    public static class Cors {

        /** Exact origins, written {@code scheme://host[:port]}. */
        private List<String> allowedOrigins = new ArrayList<>();

        /**
         * Sub-domains of one domain, written {@code scheme://*.domain.tld[:port]}. A pattern that
         * matches every site is refused.
         */
        private List<String> allowedOriginPatterns = new ArrayList<>();

        /**
         * Lets every web site call the API ({@code Access-Control-Allow-Origin: *}). Only for a
         * public API that uses Bearer tokens: it is refused with {@link #allowCredentials} and with
         * a list of origins, and a warning is logged at startup.
         */
        private boolean allowAnyOrigin = false;

        private List<String> allowedMethods =
                new ArrayList<>(List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));

        private List<String> allowedHeaders =
                new ArrayList<>(List.of("Authorization", "Content-Type"));

        private List<String> exposedHeaders = new ArrayList<>();

        private boolean allowCredentials = false;

        private Duration maxAge = Duration.ofHours(1);
    }

    /**
     * User injected in every request when security is disabled (local, dev or test profiles only).
     * It is defined here and never read from a request header.
     */
    @Data
    public static class DevUser {

        private String username = "dev-user";

        private List<String> authorities = new ArrayList<>();
    }
}
