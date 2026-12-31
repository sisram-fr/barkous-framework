// Copyright (c) 2025-2026 sqidram. Licensed under the Apache License, Version 2.0 (see LICENSE).
package com.sqidram.barkousframework.security.config;

import com.sqidram.barkousframework.kernel.security.UserDirectory;
import com.sqidram.barkousframework.security.authentication.BarkousJwtAuthenticationConverter;
import com.sqidram.barkousframework.security.authentication.CachingUserDirectory;
import com.sqidram.barkousframework.security.idp.ClaimBasedIdentityProviderProfile;
import com.sqidram.barkousframework.security.idp.IdentityProviderProfile;
import com.sqidram.barkousframework.security.idp.IdentityProviderProfiles;
import com.sqidram.barkousframework.security.web.ErrorPayloadAccessDeniedHandler;
import com.sqidram.barkousframework.security.web.ErrorPayloadAuthenticationEntryPoint;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.servlet.util.matcher.PathPatternRequestMatcher;
import org.springframework.security.web.util.matcher.RequestMatcher;

/**
 * Default mode: the application is an OAuth2 resource server. Every request outside {@code
 * barkous.security.public-paths} needs a JWT. Its signature, expiry, issuer and audience are
 * checked by the {@link JwtDecoder} that Spring Boot builds from {@code
 * spring.security.oauth2.resourceserver.jwt.*}.
 */
@Slf4j
@Configuration(proxyBeanMethods = false)
@EnableWebSecurity
@ConditionalOnProperty(
        name = "barkous.security.enabled",
        havingValue = "true",
        matchIfMissing = true)
class SecuredWebSecurityConfiguration {

    static final String MISSING_IDENTITY_PROVIDER =
            "Barkous security is enabled but no identity provider is configured. Set"
                    + " spring.security.oauth2.resourceserver.jwt.issuer-uri (or jwk-set-uri) or"
                    + " declare a JwtDecoder bean. To run without security, set"
                    + " barkous.security.enabled=false in a local, dev or test profile.";

    @Bean
    @ConditionalOnMissingBean
    IdentityProviderProfile identityProviderProfile(BarkousSecurityProperties properties) {
        ClaimBasedIdentityProviderProfile profile =
                IdentityProviderProfiles.from(properties.getIdentityProvider());
        log.info(
                "Identity provider: {}, principal claims {}, roles claims {}",
                properties.getIdentityProvider().getType(),
                profile.getPrincipalClaims(),
                profile.getRolesClaims());
        return profile;
    }

    @Bean
    @ConditionalOnMissingBean
    BarkousJwtAuthenticationConverter barkousJwtAuthenticationConverter(
            IdentityProviderProfile identityProviderProfile,
            ObjectProvider<UserDirectory> userDirectoryProvider,
            BarkousSecurityProperties properties) {
        UserDirectory userDirectory = userDirectoryProvider.getIfUnique();
        if (userDirectory == null) {
            log.info("No UserDirectory bean: users are built from the token claims only");
        } else {
            BarkousSecurityProperties.UserDirectoryCache cache = properties.getUserDirectory();
            if (!cache.getCacheTtl().isZero()) {
                userDirectory =
                        new CachingUserDirectory(
                                userDirectory, cache.getCacheTtl(), cache.getCacheMaxSize());
            }
        }
        return new BarkousJwtAuthenticationConverter(
                identityProviderProfile,
                userDirectory,
                properties.getIdentityProvider().getAuthorityPrefix());
    }

    /** Backs off when the application declares its own {@link SecurityFilterChain}. */
    @Bean
    @ConditionalOnMissingBean(SecurityFilterChain.class)
    SecurityFilterChain barkousSecuredFilterChain(
            HttpSecurity http,
            BarkousSecurityProperties properties,
            ObjectProvider<JwtDecoder> jwtDecoder,
            BarkousJwtAuthenticationConverter authenticationConverter,
            ErrorPayloadAuthenticationEntryPoint authenticationEntryPoint,
            ErrorPayloadAccessDeniedHandler accessDeniedHandler)
            throws Exception {
        if (jwtDecoder.getIfAvailable() == null) {
            throw new IllegalStateException(MISSING_IDENTITY_PROVIDER);
        }
        RequestMatcher[] publicPaths =
                properties.getPublicPaths().stream()
                        .map(PathPatternRequestMatcher.withDefaults()::matcher)
                        .toArray(RequestMatcher[]::new);

        http.csrf(AbstractHttpConfigurer::disable)
                .cors(Customizer.withDefaults())
                .sessionManagement(
                        session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(authorize ->
                        authorize
                                .requestMatchers(publicPaths)
                                .permitAll()
                                .anyRequest()
                                .authenticated())
                .oauth2ResourceServer(resourceServer ->
                        resourceServer
                                .jwt(jwt -> jwt.jwtAuthenticationConverter(authenticationConverter))
                                .authenticationEntryPoint(authenticationEntryPoint)
                                .accessDeniedHandler(accessDeniedHandler))
                .exceptionHandling(exceptions ->
                        exceptions
                                .authenticationEntryPoint(authenticationEntryPoint)
                                .accessDeniedHandler(accessDeniedHandler))
                .formLogin(AbstractHttpConfigurer::disable)
                .httpBasic(AbstractHttpConfigurer::disable)
                .logout(AbstractHttpConfigurer::disable);
        return http.build();
    }
}
