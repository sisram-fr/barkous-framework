// Copyright (c) 2025-2026 sqidram. Licensed under the Apache License, Version 2.0 (see LICENSE).
package com.sqidram.barkousframework.security.test;

import com.sqidram.barkousframework.security.authentication.AuthenticatedUser;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/** Minimal web application used by the security tests. */
@SpringBootApplication
public class SecurityTestApplication {

    @RestController
    static class TestController {

        @GetMapping("/public/ping")
        String ping() {
            return "pong";
        }

        @GetMapping("/protected/me")
        String me(@AuthenticationPrincipal AuthenticatedUser user) {
            return user.username();
        }

        @PreAuthorize("hasRole('ADMIN')")
        @GetMapping("/protected/admin")
        String admin() {
            return "admin";
        }
    }
}
