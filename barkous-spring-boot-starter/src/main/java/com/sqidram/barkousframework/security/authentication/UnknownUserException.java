// Copyright (c) 2025-2026 sqidram. Licensed under the Apache License, Version 2.0 (see LICENSE).
package com.sqidram.barkousframework.security.authentication;

import org.springframework.security.core.AuthenticationException;

/** The token is valid but its user is unknown to the application {@code UserDirectory}. */
public class UnknownUserException extends AuthenticationException {

    public UnknownUserException(String message) {
        super(message);
    }
}
