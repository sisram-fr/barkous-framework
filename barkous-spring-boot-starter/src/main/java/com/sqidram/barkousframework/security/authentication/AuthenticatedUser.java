// Copyright (c) 2025-2026 sqidram. Licensed under the Apache License, Version 2.0 (see LICENSE).
package com.sqidram.barkousframework.security.authentication;

import com.sqidram.barkousframework.kernel.security.Group;
import com.sqidram.barkousframework.kernel.security.ModuleAccess;
import com.sqidram.barkousframework.kernel.security.Role;
import com.sqidram.barkousframework.kernel.security.UserProfile;
import java.io.Serializable;
import java.security.Principal;
import java.util.List;
import lombok.Builder;

/**
 * The user behind the current request, available as the principal of the {@code Authentication}
 * (for instance with {@code @AuthenticationPrincipal AuthenticatedUser user}).
 */
@Builder
public record AuthenticatedUser(
        String id,
        String username,
        String email,
        String firstName,
        String familyName,
        List<Role> technicalRoles,
        List<ModuleAccess> modules,
        List<Group> groups)
        implements Principal, Serializable {

    public AuthenticatedUser {
        technicalRoles = technicalRoles == null ? List.of() : List.copyOf(technicalRoles);
        modules = modules == null ? List.of() : List.copyOf(modules);
        groups = groups == null ? List.of() : List.copyOf(groups);
    }

    /** Builds the user from the profile returned by the application {@code UserDirectory}. */
    public static AuthenticatedUser of(String username, UserProfile profile) {
        return new AuthenticatedUser(
                profile.id(),
                username,
                profile.email(),
                profile.firstName(),
                profile.familyName(),
                profile.technicalRoles(),
                profile.modules(),
                profile.groups());
    }

    /** The same user as a kernel {@link UserProfile}, for the application ring. */
    public UserProfile toProfile() {
        return new UserProfile(
                id, username, email, firstName, familyName, technicalRoles, modules, groups);
    }

    @Override
    public String getName() {
        return username;
    }
}
