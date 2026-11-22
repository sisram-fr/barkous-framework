package com.sqidram.barkousframework.security.idp;

import java.util.Collection;
import org.springframework.security.oauth2.jwt.Jwt;

/**
 * Reads the user name and the roles from an access token, whatever the identity provider.
 *
 * <p>The starter provides one based on {@code barkous.security.identity-provider.*}. Declare your
 * own bean for a provider with special tokens.
 */
public interface IdentityProviderProfile {

    /**
     * @return the principal name of the token, or {@code null} when none of the expected claims is
     *     present
     */
    String principalName(Jwt jwt);

    /**
     * @return the roles carried by the token, without prefix
     */
    Collection<String> roles(Jwt jwt);
}
