package fr.sisram.barkousframework.security.service;

import static fr.sisram.barkousframework.security.contract.exceptions.UserNotFoundException.TOKEN_MISSING;
import static fr.sisram.barkousframework.security.contract.exceptions.UserNotFoundException.USER_NOT_FOUND_ERROR;

import fr.sisram.barkousframework.security.contract.exceptions.UserNotFoundException;
import fr.sisram.barkousframework.security.contract.model.GenericUser;
import fr.sisram.barkousframework.security.contract.spi.UamUserService;
import fr.sisram.barkousframework.security.helper.TokenHelper;
import fr.sisram.barkousframework.security.model.user.AuthenticatedUserDetails;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

@Slf4j
@RequiredArgsConstructor
public class BarkousUserService implements UserDetailsService {

    private final UamUserService uamUserService;

    @Override
    public UserDetails loadUserByUsername(String token) throws UsernameNotFoundException {
        if (StringUtils.equalsAnyIgnoreCase(token, "missing_token")) {
            throw new UsernameNotFoundException(TOKEN_MISSING);
        }
        String userName = TokenHelper.getSuitableUserField(token);
        try {
            GenericUser user = this.uamUserService.getUserByUsername(userName);
            return new AuthenticatedUserDetails(user);
        } catch (UserNotFoundException e) {
            throw new UsernameNotFoundException(USER_NOT_FOUND_ERROR);
        }
    }
}
