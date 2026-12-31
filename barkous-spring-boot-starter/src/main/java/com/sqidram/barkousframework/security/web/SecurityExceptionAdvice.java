// Copyright (c) 2025-2026 sqidram. Licensed under the Apache License, Version 2.0 (see LICENSE).
package com.sqidram.barkousframework.security.web;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * Security exceptions raised inside a controller ({@code @PreAuthorize}, {@code @Secured}...) are
 * answered like the ones of the filter chain, with a 401 or a 403, instead of reaching the
 * catch-all handler of the web feature.
 */
@RestControllerAdvice
@Order(Ordered.HIGHEST_PRECEDENCE)
public class SecurityExceptionAdvice {

    private final ErrorPayloadAuthenticationEntryPoint authenticationEntryPoint;
    private final ErrorPayloadAccessDeniedHandler accessDeniedHandler;

    public SecurityExceptionAdvice(
            ErrorPayloadAuthenticationEntryPoint authenticationEntryPoint,
            ErrorPayloadAccessDeniedHandler accessDeniedHandler) {
        this.authenticationEntryPoint = authenticationEntryPoint;
        this.accessDeniedHandler = accessDeniedHandler;
    }

    @ExceptionHandler(AccessDeniedException.class)
    public void handleAccessDenied(
            HttpServletRequest request,
            HttpServletResponse response,
            AccessDeniedException exception)
            throws IOException, ServletException {
        accessDeniedHandler.handle(request, response, exception);
    }

    @ExceptionHandler(AuthenticationException.class)
    public void handleAuthentication(
            HttpServletRequest request,
            HttpServletResponse response,
            AuthenticationException exception)
            throws IOException, ServletException {
        authenticationEntryPoint.commence(request, response, exception);
    }
}
