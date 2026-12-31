// Copyright (c) 2025-2026 sqidram. Licensed under the Apache License, Version 2.0 (see LICENSE).
package com.sqidram.barkousframework.security.config;

import com.sqidram.barkousframework.security.web.DevUserAuthenticationFilter;
import com.sqidram.barkousframework.security.web.ErrorPayloadAccessDeniedHandler;
import java.util.List;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.env.Environment;
import org.springframework.core.env.Profiles;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.AnonymousAuthenticationFilter;

/**
 * Development mode ({@code barkous.security.enabled=false}): no token is needed and every request
 * runs as the development user of the configuration. The application refuses to start in this mode
 * unless a profile of {@code barkous.security.disable-allowed-profiles} is active.
 */
@Slf4j
@Configuration(proxyBeanMethods = false)
@EnableWebSecurity
@ConditionalOnProperty(name = "barkous.security.enabled", havingValue = "false")
class UnsecuredWebSecurityConfiguration {

    UnsecuredWebSecurityConfiguration(
            Environment environment, BarkousSecurityProperties properties) {
        List<String> allowedProfiles = properties.getDisableAllowedProfiles();
        boolean allowed =
                !allowedProfiles.isEmpty()
                        && environment.acceptsProfiles(
                                Profiles.of(allowedProfiles.toArray(String[]::new)));
        if (!allowed) {
            throw new IllegalStateException(
                    "barkous.security.enabled=false is only allowed when one of the profiles "
                            + allowedProfiles
                            + " is active. Active profiles: "
                            + List.of(environment.getActiveProfiles()));
        }
        log.warn(
                "SECURITY IS DISABLED: every request runs as '{}' with authorities {}. Never use"
                        + " this mode outside local development and tests.",
                properties.getDevUser().getUsername(),
                properties.getDevUser().getAuthorities());
    }

    /** Backs off when the application declares its own {@link SecurityFilterChain}. */
    @Bean
    @ConditionalOnMissingBean(SecurityFilterChain.class)
    SecurityFilterChain barkousUnsecuredFilterChain(
            HttpSecurity http,
            BarkousSecurityProperties properties,
            ErrorPayloadAccessDeniedHandler accessDeniedHandler)
            throws Exception {
        BarkousSecurityProperties.DevUser devUser = properties.getDevUser();
        http.csrf(AbstractHttpConfigurer::disable)
                .cors(Customizer.withDefaults())
                .sessionManagement(
                        session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(authorize -> authorize.anyRequest().permitAll())
                .addFilterBefore(
                        new DevUserAuthenticationFilter(
                                devUser.getUsername(), devUser.getAuthorities()),
                        AnonymousAuthenticationFilter.class)
                .exceptionHandling(
                        exceptions -> exceptions.accessDeniedHandler(accessDeniedHandler))
                .formLogin(AbstractHttpConfigurer::disable)
                .httpBasic(AbstractHttpConfigurer::disable)
                .logout(AbstractHttpConfigurer::disable);
        return http.build();
    }
}
