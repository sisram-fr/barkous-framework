// Copyright (c) 2025-2026 sqidram. Licensed under the Apache License, Version 2.0 (see LICENSE).
package com.sqidram.barkousframework.security.authentication;

import static org.assertj.core.api.Assertions.assertThat;

import com.sqidram.barkousframework.kernel.security.UserProfile;
import java.util.List;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.security.core.context.SecurityContextHolder;

class SecurityContextCurrentUserTest {

    private final SecurityContextCurrentUser currentUser = new SecurityContextCurrentUser();

    @AfterEach
    void clearContext() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void nobodyWithoutAuthentication() {
        assertThat(currentUser.profile()).isEmpty();
        assertThat(currentUser.usernameOr("system")).isEqualTo("system");
    }

    @Test
    void nobodyForAnAnonymousRequest() {
        SecurityContextHolder.getContext()
                .setAuthentication(
                        new AnonymousAuthenticationToken(
                                "key",
                                "anonymous",
                                AuthorityUtils.createAuthorityList("ROLE_ANONYMOUS")));

        assertThat(currentUser.profile()).isEmpty();
    }

    @Test
    void theFullProfileOfABarkousUser() {
        AuthenticatedUser alice =
                AuthenticatedUser.builder()
                        .id("42")
                        .username("alice")
                        .email("alice@example.org")
                        .build();
        SecurityContextHolder.getContext()
                .setAuthentication(
                        UsernamePasswordAuthenticationToken.authenticated(alice, null, List.of()));

        assertThat(currentUser.profile())
                .get()
                .extracting(UserProfile::id, UserProfile::username, UserProfile::email)
                .containsExactly("42", "alice", "alice@example.org");
    }

    @Test
    void onlyTheNameOfAnotherAuthentication() {
        SecurityContextHolder.getContext()
                .setAuthentication(
                        UsernamePasswordAuthenticationToken.authenticated("bob", null, List.of()));

        assertThat(currentUser.usernameOr("system")).isEqualTo("bob");
    }
}
