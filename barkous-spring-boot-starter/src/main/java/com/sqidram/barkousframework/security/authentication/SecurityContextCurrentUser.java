// Copyright (c) 2025-2026 sqidram. Licensed under the Apache License, Version 2.0 (see LICENSE).
package com.sqidram.barkousframework.security.authentication;

import com.sqidram.barkousframework.kernel.security.CurrentUser;
import com.sqidram.barkousframework.kernel.security.UserProfile;
import java.util.Optional;
import org.jmolecules.architecture.hexagonal.SecondaryAdapter;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

/**
 * {@link CurrentUser} read from the Spring Security context of the current thread. The full profile
 * comes from {@link AuthenticatedUser}; another authentication only gives the user name.
 */
@SecondaryAdapter
public class SecurityContextCurrentUser implements CurrentUser {

    @Override
    public Optional<UserProfile> profile() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null
                || !authentication.isAuthenticated()
                || authentication instanceof AnonymousAuthenticationToken) {
            return Optional.empty();
        }
        if (authentication.getPrincipal() instanceof AuthenticatedUser user) {
            return Optional.of(user.toProfile());
        }
        return Optional.of(UserProfile.builder().username(authentication.getName()).build());
    }
}
