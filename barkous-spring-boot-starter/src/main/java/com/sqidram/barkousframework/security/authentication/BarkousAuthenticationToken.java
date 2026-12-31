// Copyright (c) 2025-2026 sqidram. Licensed under the Apache License, Version 2.0 (see LICENSE).
package com.sqidram.barkousframework.security.authentication;

import java.util.Collection;
import java.util.Map;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.AbstractOAuth2TokenAuthenticationToken;

/**
 * Authentication of a request carrying a verified JWT. The principal is the {@link
 * AuthenticatedUser}; the raw token stays available through {@link #getToken()}, for instance to
 * relay it to downstream services.
 */
public class BarkousAuthenticationToken extends AbstractOAuth2TokenAuthenticationToken<Jwt> {

    public BarkousAuthenticationToken(
            Jwt jwt, AuthenticatedUser user, Collection<? extends GrantedAuthority> authorities) {
        super(jwt, user, jwt, authorities);
        setAuthenticated(true);
    }

    @Override
    public AuthenticatedUser getPrincipal() {
        return (AuthenticatedUser) super.getPrincipal();
    }

    @Override
    public Map<String, Object> getTokenAttributes() {
        return getToken().getClaims();
    }
}
