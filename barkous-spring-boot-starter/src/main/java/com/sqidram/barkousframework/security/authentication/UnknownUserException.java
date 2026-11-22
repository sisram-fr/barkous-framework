package com.sqidram.barkousframework.security.authentication;

import org.springframework.security.core.AuthenticationException;

/** The token is valid but its user is unknown to the application {@code UserDirectory}. */
public class UnknownUserException extends AuthenticationException {

    public UnknownUserException(String message) {
        super(message);
    }
}
