// Copyright (c) 2025-2026 sqidram. Licensed under the Apache License, Version 2.0 (see LICENSE).
package com.sqidram.barkousframework.security.authentication;

import com.sqidram.barkousframework.kernel.security.ModuleAccess;
import com.sqidram.barkousframework.kernel.security.UserDirectory;
import com.sqidram.barkousframework.kernel.security.UserProfile;
import com.sqidram.barkousframework.security.idp.IdentityProviderProfile;
import java.util.LinkedHashSet;
import java.util.Locale;
import java.util.Set;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.convert.converter.Converter;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.InvalidBearerTokenException;

/**
 * Turns a checked JWT into a {@link BarkousAuthenticationToken}.
 *
 * <ul>
 *   <li>the user name and the roles are read from the token by the {@link IdentityProviderProfile};
 *   <li>each role becomes an authority with the configured prefix ({@code ROLE_admin});
 *   <li>with a {@link UserDirectory}, the user must be known to it, and each role of each module
 *       becomes an extra authority ({@code MODULE_ROLE}).
 * </ul>
 */
@Slf4j
public class BarkousJwtAuthenticationConverter
        implements Converter<Jwt, AbstractAuthenticationToken> {

    private final IdentityProviderProfile identityProviderProfile;
    private final UserDirectory userDirectory;
    private final String authorityPrefix;

    /**
     * @param userDirectory may be {@code null}: the user is then built from the token claims only
     */
    public BarkousJwtAuthenticationConverter(
            IdentityProviderProfile identityProviderProfile,
            UserDirectory userDirectory,
            String authorityPrefix) {
        this.identityProviderProfile = identityProviderProfile;
        this.userDirectory = userDirectory;
        this.authorityPrefix = authorityPrefix == null ? "" : authorityPrefix;
    }

    @Override
    public AbstractAuthenticationToken convert(Jwt jwt) {
        String username = identityProviderProfile.principalName(jwt);
        if (username == null) {
            throw new InvalidBearerTokenException("The access token does not identify a user");
        }

        Set<GrantedAuthority> authorities = new LinkedHashSet<>();
        identityProviderProfile
                .roles(jwt)
                .forEach(role ->
                        authorities.add(new SimpleGrantedAuthority(authorityPrefix + role)));

        AuthenticatedUser user;
        if (userDirectory == null) {
            user = fromClaims(username, jwt);
        } else {
            UserProfile profile =
                    userDirectory
                            .findByUsername(username)
                            .orElseThrow(() -> {
                                log.warn("Authenticated user unknown to the directory");
                                return new UnknownUserException(
                                        "The user is not registered in this application");
                            });
            profile.modules().forEach(module -> authorities.addAll(moduleAuthorities(module)));
            user = AuthenticatedUser.of(username, profile);
        }
        return new BarkousAuthenticationToken(jwt, user, authorities);
    }

    private static AuthenticatedUser fromClaims(String username, Jwt jwt) {
        return AuthenticatedUser.builder()
                .id(jwt.getSubject())
                .username(username)
                .email(jwt.getClaimAsString("email"))
                .firstName(jwt.getClaimAsString("given_name"))
                .familyName(jwt.getClaimAsString("family_name"))
                .build();
    }

    private static Set<GrantedAuthority> moduleAuthorities(ModuleAccess module) {
        Set<GrantedAuthority> authorities = new LinkedHashSet<>();
        module.roles()
                .forEach(role ->
                        authorities.add(
                                new SimpleGrantedAuthority(
                                        String.join("_", module.name(), role.name())
                                                .replace(" ", "_")
                                                .toUpperCase(Locale.ROOT))));
        return authorities;
    }
}
