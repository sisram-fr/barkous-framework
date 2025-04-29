package fr.sisram.barkousframework.security.filter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Profile;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.AnonymousAuthenticationFilter;

@Slf4j
@Profile("dev")
public class LocalDevelopmentAnonymousAuthenticationFilter extends AnonymousAuthenticationFilter {

    private static final String LOCAL_AUTHORIZATION_HEADER = "LocalAuthorization";

    public LocalDevelopmentAnonymousAuthenticationFilter() {
        super("LOCAL_AUTH_FILTER");
    }

    @Override
    public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain)
            throws IOException, ServletException {
        SecurityContextHolder.getContext()
                .setAuthentication(createAuthentication((HttpServletRequest) req));

        if (log.isDebugEnabled()) {
            log.debug(
                    "Populated SecurityContextHolder with authenticated user: {}",
                    SecurityContextHolder.getContext().getAuthentication());
        }

        chain.doFilter(req, res);
    }

    @Override
    protected Authentication createAuthentication(final HttpServletRequest request)
            throws AuthenticationException {
        String principal = "myLocalPrincipal";

        String localAuthorization = request.getHeader(LOCAL_AUTHORIZATION_HEADER);
        List<GrantedAuthority> authorities = new ArrayList<>();
        if (localAuthorization != null) {
            Arrays.stream(localAuthorization.split(","))
                    .forEach(r -> authorities.add(new SimpleGrantedAuthority(r)));
        } else {
            authorities.add(new SimpleGrantedAuthority("ROLE_ANONYMOUS"));
        }

        return new AnonymousAuthenticationToken("ANONYMOUS", principal, authorities);
    }
}
