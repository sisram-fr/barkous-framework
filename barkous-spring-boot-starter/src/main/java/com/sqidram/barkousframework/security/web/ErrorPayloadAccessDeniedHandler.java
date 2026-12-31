// Copyright (c) 2025-2026 sqidram. Licensed under the Apache License, Version 2.0 (see LICENSE).
package com.sqidram.barkousframework.security.web;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.oauth2.server.resource.web.access.BearerTokenAccessDeniedHandler;
import org.springframework.security.web.access.AccessDeniedHandler;

/** Answers 403 with the standard {@code WWW-Authenticate} header and an {@code ErrorPayload}. */
@Slf4j
public class ErrorPayloadAccessDeniedHandler implements AccessDeniedHandler {

    public static final String MESSAGE = "You are not allowed to access this resource.";

    private final BearerTokenAccessDeniedHandler bearerHandler =
            new BearerTokenAccessDeniedHandler();
    private final ErrorPayloadWriter writer;

    public ErrorPayloadAccessDeniedHandler(ErrorPayloadWriter writer) {
        this.writer = writer;
    }

    @Override
    public void handle(
            HttpServletRequest request,
            HttpServletResponse response,
            AccessDeniedException exception)
            throws IOException {
        log.info("Access denied on {} {}", request.getMethod(), request.getRequestURI());
        bearerHandler.handle(request, response, exception);
        writer.write(
                response,
                HttpStatus.FORBIDDEN.value(),
                MESSAGE,
                "The authenticated user lacks the required permissions.");
    }
}
