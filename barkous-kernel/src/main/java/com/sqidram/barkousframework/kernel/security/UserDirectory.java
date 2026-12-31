// Copyright (c) 2025-2026 sqidram. Licensed under the Apache License, Version 2.0 (see LICENSE).
package com.sqidram.barkousframework.kernel.security;

import java.util.Optional;
import org.jmolecules.architecture.hexagonal.SecondaryPort;

/**
 * Port that gives the profile and the rights of a user.
 *
 * <p>Implement it when your users and rights live in your own system (a database, an internal
 * API...) and declare it as a Spring bean. Each authenticated request then gets this profile.
 * Without it, the user comes from the access token only.
 */
@SecondaryPort
public interface UserDirectory {

    /**
     * Finds the profile of a user.
     *
     * @param username the principal name extracted from the access token
     * @return the profile, or empty when the user is unknown to the directory
     */
    Optional<UserProfile> findByUsername(String username);
}
