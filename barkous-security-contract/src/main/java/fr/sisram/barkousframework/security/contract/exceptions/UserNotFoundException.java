package fr.sisram.barkousframework.security.contract.exceptions;

import fr.sisram.barkousframework.exceptions.contract.InfrastructureException;
import fr.sisram.barkousframework.exceptions.contract.errorpayload.AlertLevel;

public class UserNotFoundException extends InfrastructureException {
    public static final String TOKEN_MISSING = "Authorization token is missing";
    public static final String USER_NOT_FOUND_ERROR = "No user found for username: %s";

    public UserNotFoundException(String errorMessage, AlertLevel alertLevel) {
        super(errorMessage, alertLevel);
    }
}
