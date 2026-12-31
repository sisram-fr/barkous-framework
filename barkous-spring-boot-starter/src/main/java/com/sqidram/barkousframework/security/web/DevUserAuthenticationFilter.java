// Copyright (c) 2025-2026 sqidram. Licensed under the Apache License, Version 2.0 (see LICENSE).
package com.sqidram.barkousframework.security.web;

import com.sqidram.barkousframework.security.authentication.AuthenticatedUser;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.context.SecurityContextHolderStrategy;
import org.springframework.web.filter.OncePerRequestFilter;

/**
 * Signs in every request as the development user of the configuration. Only used when security is
 * off, which is only allowed in the local, dev and test profiles. Nothing in the request can change
 * the user.
 */
public class DevUserAuthenticationFilter extends OncePerRequestFilter {

    private final SecurityContextHolderStrategy contextHolder =
            SecurityContextHolder.getContextHolderStrategy();
    private final AuthenticatedUser user;
    private final List<String> authorities;

    public DevUserAuthenticationFilter(String username, List<String> authorities) {
        this.user = AuthenticatedUser.builder().id(username).username(username).build();
        this.authorities = List.copyOf(authorities);
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        if (contextHolder.getContext().getAuthentication() == null) {
            SecurityContext context = contextHolder.createEmptyContext();
            context.setAuthentication(
                    UsernamePasswordAuthenticationToken.authenticated(
                            user,
                            null,
                            AuthorityUtils.createAuthorityList(
                                    authorities.toArray(String[]::new))));
            contextHolder.setContext(context);
        }
        chain.doFilter(request, response);
    }
}
