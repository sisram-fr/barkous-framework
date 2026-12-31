// Copyright (c) 2025-2026 sqidram. Licensed under the Apache License, Version 2.0 (see LICENSE).
package com.sqidram.barkousframework.security.test;

import java.time.Instant;
import java.util.Map;
import org.springframework.security.oauth2.jwt.Jwt;

/** Builds already-verified {@link Jwt} instances for tests. */
public final class Jwts {

    private Jwts() {}

    public static Jwt jwt(Map<String, Object> claims) {
        Instant now = Instant.now();
        return Jwt.withTokenValue("token-value")
                .header("alg", "RS256")
                .claims(all -> all.putAll(claims))
                .issuedAt(now)
                .expiresAt(now.plusSeconds(300))
                .build();
    }
}
