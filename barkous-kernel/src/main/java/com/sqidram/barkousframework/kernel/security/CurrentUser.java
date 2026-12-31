// Copyright (c) 2025-2026 sqidram. Licensed under the Apache License, Version 2.0 (see LICENSE).
package com.sqidram.barkousframework.kernel.security;

import java.util.Optional;
import org.jmolecules.architecture.hexagonal.SecondaryPort;

/**
 * Port that tells who runs the current use case. The Barkous starter implements it with Spring
 * Security; a test can give a fixed user.
 *
 * <p>Use it in the application ring, for instance to record who did an action. The domain should
 * receive the user as a plain value instead.
 */
@SecondaryPort
public interface CurrentUser {

    /** The profile of the authenticated user, or empty when nobody is authenticated. */
    Optional<UserProfile> profile();

    /** The user name, or {@code fallback} when nobody is authenticated. */
    default String usernameOr(String fallback) {
        return profile().map(UserProfile::username).orElse(fallback);
    }
}
