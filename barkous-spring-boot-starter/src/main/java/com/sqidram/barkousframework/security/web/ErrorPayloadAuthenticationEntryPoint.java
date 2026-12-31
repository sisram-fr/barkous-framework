// Copyright (c) 2025-2026 sqidram. Licensed under the Apache License, Version 2.0 (see LICENSE).
package com.sqidram.barkousframework.security.web;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.oauth2.server.resource.web.BearerTokenAuthenticationEntryPoint;
import org.springframework.security.web.AuthenticationEntryPoint;

/**
 * Answers 401 with the standard {@code WWW-Authenticate: Bearer} header and an {@code ErrorPayload}
 * body. The reason is logged, never returned to the caller.
 */
@Slf4j
public class ErrorPayloadAuthenticationEntryPoint implements AuthenticationEntryPoint {

    public static final String MESSAGE = "Authentication is required to access this resource.";

    private final BearerTokenAuthenticationEntryPoint bearerEntryPoint =
            new BearerTokenAuthenticationEntryPoint();
    private final ErrorPayloadWriter writer;

    public ErrorPayloadAuthenticationEntryPoint(ErrorPayloadWriter writer) {
        this.writer = writer;
    }

    @Override
    public void commence(
            HttpServletRequest request,
            HttpServletResponse response,
            AuthenticationException exception)
            throws IOException {
        log.info(
                "Authentication failed on {} {}: {}",
                request.getMethod(),
                request.getRequestURI(),
                exception.getMessage());
        bearerEntryPoint.commence(request, response, exception);
        writer.write(
                response,
                HttpStatus.UNAUTHORIZED.value(),
                MESSAGE,
                "Missing, invalid or expired access token.");
    }
}
