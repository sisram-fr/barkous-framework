package com.sqidram.barkousframework.kernel.security;

import java.util.List;

/** The roles a user holds inside one functional module of the application. */
public record ModuleAccess(String name, List<Role> roles) {

    public ModuleAccess {
        roles = roles == null ? List.of() : List.copyOf(roles);
    }
}
