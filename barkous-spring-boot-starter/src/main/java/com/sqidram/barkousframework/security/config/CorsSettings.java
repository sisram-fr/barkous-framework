// Copyright (c) 2025-2026 sqidram. Licensed under the Apache License, Version 2.0 (see LICENSE).
package com.sqidram.barkousframework.security.config;

import java.net.URI;
import java.net.URISyntaxException;
import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;
import lombok.extern.slf4j.Slf4j;
import org.jspecify.annotations.Nullable;
import org.springframework.web.cors.CorsConfiguration;

/**
 * Checks the {@code barkous.security.cors.*} settings and turns them into a {@link
 * CorsConfiguration}. A wrong setting stops the application at startup: a CORS setting that opens
 * the API to every web site must never reach production by mistake. An API open to every site must
 * say so with {@code allow-any-origin: true}.
 */
@Slf4j
final class CorsSettings {

    private static final String PREFIX = "barkous.security.cors.";

    private static final String WILDCARD = "*";

    /**
     * An origin pattern: {@code http} or {@code https}, an optional {@code *.} before a domain with
     * at least two labels, and an optional port.
     */
    private static final Pattern ORIGIN_PATTERN =
            Pattern.compile(
                    "^https?://(\\*\\.)?[a-z0-9-]+(\\.[a-z0-9-]+)+(:\\d{1,5})?$",
                    Pattern.CASE_INSENSITIVE);

    private CorsSettings() {}

    /**
     * @return the CORS configuration, or {@code null} when no origin is allowed
     * @throws IllegalStateException when a setting is not safe
     */
    static @Nullable CorsConfiguration toConfiguration(BarkousSecurityProperties.Cors cors) {
        if (cors.isAllowAnyOrigin()) {
            checkAnyOrigin(cors);
        }
        cors.getAllowedOrigins().forEach(CorsSettings::checkOrigin);
        cors.getAllowedOriginPatterns().forEach(CorsSettings::checkOriginPattern);
        if (cors.isAllowCredentials()) {
            checkNoWildcard("allowed-headers", cors.getAllowedHeaders());
            checkNoWildcard("allowed-methods", cors.getAllowedMethods());
            checkNoWildcard("exposed-headers", cors.getExposedHeaders());
        }
        if (!cors.isAllowAnyOrigin()
                && cors.getAllowedOrigins().isEmpty()
                && cors.getAllowedOriginPatterns().isEmpty()) {
            return null;
        }
        CorsConfiguration configuration = new CorsConfiguration();
        if (cors.isAllowAnyOrigin()) {
            log.warn(
                    "CORS IS OPEN: every web site may call this API ({}allow-any-origin=true)."
                            + " Only do this for a public API that uses Bearer tokens.",
                    PREFIX);
            configuration.setAllowedOrigins(List.of(WILDCARD));
        } else {
            configuration.setAllowedOrigins(cors.getAllowedOrigins());
        }
        configuration.setAllowedOriginPatterns(cors.getAllowedOriginPatterns());
        configuration.setAllowedMethods(cors.getAllowedMethods());
        configuration.setAllowedHeaders(cors.getAllowedHeaders());
        configuration.setExposedHeaders(cors.getExposedHeaders());
        configuration.setAllowCredentials(cors.isAllowCredentials());
        configuration.setMaxAge(cors.getMaxAge());
        return configuration;
    }

    /** An origin is {@code scheme://host[:port]}: no wildcard, no path, no query. */
    static void checkOrigin(String origin) {
        String value = origin.trim();
        if (value.contains(WILDCARD)) {
            throw invalid(
                    "allowed-origins",
                    origin,
                    "a wildcard opens the API to every web site. List the origins one by one, use"
                            + " allowed-origin-patterns for the sub-domains of one domain, or set"
                            + " allow-any-origin: true for a public API");
        }
        if (value.equalsIgnoreCase("null")) {
            throw invalid(
                    "allowed-origins",
                    origin,
                    "the 'null' origin is sent by sandboxed pages and local files");
        }
        URI uri;
        try {
            uri = new URI(value);
        } catch (URISyntaxException e) {
            throw invalid("allowed-origins", origin, "it is not a valid URL");
        }
        String scheme = uri.getScheme() == null ? "" : uri.getScheme().toLowerCase(Locale.ROOT);
        boolean onlyOrigin =
                uri.getHost() != null
                        && uri.getRawUserInfo() == null
                        && (uri.getRawPath() == null || uri.getRawPath().isEmpty())
                        && uri.getRawQuery() == null
                        && uri.getRawFragment() == null;
        if (!(scheme.equals("http") || scheme.equals("https")) || !onlyOrigin) {
            throw invalid(
                    "allowed-origins",
                    origin,
                    "write it as scheme://host[:port], for example https://app.example.com,"
                            + " without a path or a trailing slash");
        }
    }

    /** A pattern may only use a wildcard for the sub-domains of one domain. */
    static void checkOriginPattern(String pattern) {
        if (!ORIGIN_PATTERN.matcher(pattern.trim()).matches()) {
            throw invalid(
                    "allowed-origin-patterns",
                    pattern,
                    "only the form scheme://*.domain.tld[:port] is accepted, for example"
                            + " https://*.example.com");
        }
    }

    /**
     * Every origin is allowed: only without credentials, and without a list that says otherwise.
     */
    private static void checkAnyOrigin(BarkousSecurityProperties.Cors cors) {
        if (cors.isAllowCredentials()) {
            throw new IllegalStateException(
                    "Invalid CORS setting "
                            + PREFIX
                            + "allow-any-origin: it cannot be used with "
                            + PREFIX
                            + "allow-credentials=true, because every web site could then act for"
                            + " the signed-in user. List the allowed origins instead.");
        }
        if (!cors.getAllowedOrigins().isEmpty() || !cors.getAllowedOriginPatterns().isEmpty()) {
            throw new IllegalStateException(
                    "Invalid CORS setting "
                            + PREFIX
                            + "allow-any-origin: remove allowed-origins and"
                            + " allowed-origin-patterns, or set allow-any-origin to false. Both"
                            + " together are unclear.");
        }
    }

    private static void checkNoWildcard(String property, List<String> values) {
        if (values.stream().anyMatch(value -> value.trim().equals(WILDCARD))) {
            throw new IllegalStateException(
                    "Invalid CORS setting "
                            + PREFIX
                            + property
                            + ": '*' is not allowed when "
                            + PREFIX
                            + "allow-credentials is true. List the values one by one.");
        }
    }

    private static IllegalStateException invalid(String property, String value, String reason) {
        return new IllegalStateException(
                "Invalid CORS setting " + PREFIX + property + " '" + value + "': " + reason + ".");
    }
}
