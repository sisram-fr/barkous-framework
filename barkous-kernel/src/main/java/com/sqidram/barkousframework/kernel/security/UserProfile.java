// Copyright (c) 2025-2026 sqidram. Licensed under the Apache License, Version 2.0 (see LICENSE).
package com.sqidram.barkousframework.kernel.security;

import java.util.List;
import lombok.Builder;

/** Profile and access rights of a user, from a {@code UserDirectory} or the access token. */
@Builder
public record UserProfile(
        String id,
        String username,
        String email,
        String firstName,
        String familyName,
        List<Role> technicalRoles,
        List<ModuleAccess> modules,
        List<Group> groups) {

    public UserProfile {
        technicalRoles = technicalRoles == null ? List.of() : List.copyOf(technicalRoles);
        modules = modules == null ? List.of() : List.copyOf(modules);
        groups = groups == null ? List.of() : List.copyOf(groups);
    }
}
