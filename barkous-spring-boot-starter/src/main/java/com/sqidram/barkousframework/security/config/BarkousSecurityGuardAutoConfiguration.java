// Copyright (c) 2025-2026 sqidram. Licensed under the Apache License, Version 2.0 (see LICENSE).
package com.sqidram.barkousframework.security.config;

import org.springframework.beans.factory.InitializingBean;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.autoconfigure.condition.ConditionalOnWebApplication;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.util.ClassUtils;

/**
 * Security is optional in the starter, but a web application must not run unprotected because a
 * dependency was forgotten: unless {@code barkous.security.enabled=false}, the application refuses
 * to start when the security feature (OAuth2 resource server) is not on the classpath.
 */
@AutoConfiguration
@ConditionalOnWebApplication(type = ConditionalOnWebApplication.Type.SERVLET)
@ConditionalOnProperty(
        name = "barkous.security.enabled",
        havingValue = "true",
        matchIfMissing = true)
public class BarkousSecurityGuardAutoConfiguration {

    static final String MISSING_SECURITY =
            "Barkous security is enabled but the security feature is not on the classpath. Add"
                    + " org.springframework.boot:spring-boot-starter-oauth2-resource-server (or"
                    + " requireFeature(\"security\") on barkous-spring-boot-starter), or set"
                    + " barkous.security.enabled=false in a local, dev or test profile.";

    private static final String[] SECURITY_CLASSES = {
        "org.springframework.security.web.SecurityFilterChain",
        "org.springframework.security.oauth2.jwt.JwtDecoder"
    };

    @Bean
    static InitializingBean barkousSecurityGuard(ApplicationContext context) {
        return () -> {
            ClassLoader classLoader = context.getClassLoader();
            for (String className : SECURITY_CLASSES) {
                if (!ClassUtils.isPresent(className, classLoader)) {
                    throw new IllegalStateException(MISSING_SECURITY);
                }
            }
        };
    }
}
