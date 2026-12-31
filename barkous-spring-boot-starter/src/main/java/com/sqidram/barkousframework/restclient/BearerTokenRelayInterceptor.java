// Copyright (c) 2025-2026 sqidram. Licensed under the Apache License, Version 2.0 (see LICENSE).
package com.sqidram.barkousframework.restclient;

import feign.RequestInterceptor;
import feign.RequestTemplate;
import java.util.Optional;
import lombok.extern.slf4j.Slf4j;
import org.jspecify.annotations.Nullable;
import org.springframework.http.HttpHeaders;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.server.resource.authentication.AbstractOAuth2TokenAuthenticationToken;
import org.springframework.util.ClassUtils;

/**
 * Adds an {@code Authorization: Bearer} header to the Feign calls:
 *
 * <ol>
 *   <li>the token of the current user, while serving a request signed in with a JWT;
 *   <li>otherwise a token of the application itself, when a {@link MachineTokenProvider} is
 *       available.
 * </ol>
 *
 * <p>A header already set is kept.
 */
@Slf4j
public class BearerTokenRelayInterceptor implements RequestInterceptor {

    private static final boolean RESOURCE_SERVER_PRESENT =
            ClassUtils.isPresent(
                    "org.springframework.security.oauth2.server.resource.authentication"
                            + ".AbstractOAuth2TokenAuthenticationToken",
                    BearerTokenRelayInterceptor.class.getClassLoader());

    private final @Nullable MachineTokenProvider machineTokenProvider;

    /**
     * @param machineTokenProvider machine-to-machine tokens, {@code null} when not configured
     */
    public BearerTokenRelayInterceptor(@Nullable MachineTokenProvider machineTokenProvider) {
        this.machineTokenProvider = machineTokenProvider;
    }

    @Override
    public void apply(RequestTemplate template) {
        if (template.headers().containsKey(HttpHeaders.AUTHORIZATION)) {
            return;
        }
        currentUserToken()
                .or(this::machineToken)
                .ifPresentOrElse(
                        token -> template.header(HttpHeaders.AUTHORIZATION, "Bearer " + token),
                        () -> log.debug("No access token to relay to {}", template.url()));
    }

    private Optional<String> machineToken() {
        return machineTokenProvider == null ? Optional.empty() : machineTokenProvider.getToken();
    }

    private static Optional<String> currentUserToken() {
        return RESOURCE_SERVER_PRESENT ? UserToken.current() : Optional.empty();
    }

    /** Only loaded when Spring Security's resource server is on the classpath. */
    private static final class UserToken {

        static Optional<String> current() {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            if (authentication instanceof AbstractOAuth2TokenAuthenticationToken<?> token) {
                return Optional.of(token.getToken().getTokenValue());
            }
            return Optional.empty();
        }
    }
}
