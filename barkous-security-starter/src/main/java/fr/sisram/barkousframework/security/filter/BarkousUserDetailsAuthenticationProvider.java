package fr.sisram.barkousframework.security.filter;

import fr.sisram.barkousframework.security.exception.BarkousAuthenticationException;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.authentication.dao.AbstractUserDetailsAuthenticationProvider;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;

@Slf4j
@RequiredArgsConstructor
public class BarkousUserDetailsAuthenticationProvider
        extends AbstractUserDetailsAuthenticationProvider {

    private final UserDetailsService securityService;

    @Override
    protected UserDetails retrieveUser(
            final String username, final UsernamePasswordAuthenticationToken authentication)
            throws AuthenticationException {
        String token =
                StringUtils.replace(authentication.getCredentials().toString(), "Bearer ", "");
        log.debug("Calling Authentication Provider to load user by username");
        return Optional.of(securityService.loadUserByUsername(token))
                .orElseThrow(
                        () ->
                                new BarkousAuthenticationException(
                                        "Authentication/Authorization Failed"));
    }

    @Override
    protected void additionalAuthenticationChecks(
            final UserDetails d, final UsernamePasswordAuthenticationToken auth) {
        // Nothing to do
    }
}
