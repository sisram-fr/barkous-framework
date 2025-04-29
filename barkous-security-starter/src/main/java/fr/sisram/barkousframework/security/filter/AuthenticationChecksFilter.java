package fr.sisram.barkousframework.security.filter;

import fr.sisram.barkousframework.security.exception.BarkousAuthenticationException;
import fr.sisram.barkousframework.security.helper.TokenHelper;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.AbstractAuthenticationProcessingFilter;
import org.springframework.security.web.util.matcher.RequestMatcher;

@Slf4j
public class AuthenticationChecksFilter extends AbstractAuthenticationProcessingFilter {

    public static final String AUTHORIZATION_HEADER = "AUTHORIZATION";

    public AuthenticationChecksFilter(RequestMatcher requiresAuthenticationRequestMatcher) {
        super(requiresAuthenticationRequestMatcher);
    }

    @Override
    public Authentication attemptAuthentication(
            HttpServletRequest request, HttpServletResponse response)
            throws BarkousAuthenticationException {
        Authentication auth;
        try {
            String authorization = this.checkAuthorizationHeader(request);
            String uid = TokenHelper.retrieveUsernameId(authorization);
            log.debug("User field = {}, will be used to perform authentication", uid);
            auth = new UsernamePasswordAuthenticationToken(uid, authorization);

        } catch (Exception ex) {
            throw new BarkousAuthenticationException("You are not allowed to access this resource");
        }
        return getAuthenticationManager().authenticate(auth);
    }

    @Override
    protected void successfulAuthentication(
            final HttpServletRequest request,
            final HttpServletResponse response,
            final FilterChain chain,
            final Authentication authResult)
            throws IOException, ServletException {
        log.info(
                "User "
                        + authResult.getName()
                        + " successfully connected. Requesting URL: "
                        + request.getRequestURI());
        super.successfulAuthentication(request, response, chain, authResult);
        chain.doFilter(request, response);
    }

    private String checkAuthorizationHeader(HttpServletRequest request)
            throws BarkousAuthenticationException {
        log.debug("Checking authorization header");
        String authorization = request.getHeader(AUTHORIZATION_HEADER);
        log.debug("Authorization header = {}", authorization);
        if (StringUtils.isBlank(authorization)) {
            log.error("Authorization header is missing");
            throw new BarkousAuthenticationException("MISSING_AUTHORIZATION_TOKEN_MSG");
        }
        return authorization;
    }
}
