package fr.sisram.barkousframework.security.exception;

import org.springframework.security.core.AuthenticationException;

public class BarkousAuthenticationException extends AuthenticationException {
    public BarkousAuthenticationException(String technicalMessage) {
        super(technicalMessage);
    }
}
