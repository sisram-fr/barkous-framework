// Copyright (c) 2025-2026 sqidram. Licensed under the Apache License, Version 2.0 (see LICENSE).
package com.sqidram.barkousframework.restclient;

import feign.RequestInterceptor;
import java.util.Optional;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.oauth2.client.AuthorizedClientServiceOAuth2AuthorizedClientManager;
import org.springframework.security.oauth2.client.OAuth2AuthorizeRequest;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClient;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClientManager;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClientProviderBuilder;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClientService;
import org.springframework.security.oauth2.client.registration.ClientRegistrationRepository;

/**
 * Rest client feature: relays access tokens on every Feign call (see {@link
 * BearerTokenRelayInterceptor}). Active when OpenFeign is on the classpath; machine-to-machine
 * tokens also need the oauth2Client feature.
 */
@AutoConfiguration(
        afterName =
                "org.springframework.boot.autoconfigure.security.oauth2.client.OAuth2ClientAutoConfiguration")
@ConditionalOnClass(RequestInterceptor.class)
@EnableConfigurationProperties(BarkousRestClientProperties.class)
public class BarkousRestClientAutoConfiguration {

    static final String MACHINE_PRINCIPAL = "barkous-rest-client";

    @Bean
    @ConditionalOnMissingBean
    public BearerTokenRelayInterceptor bearerTokenRelayInterceptor(
            ObjectProvider<MachineTokenProvider> machineTokenProvider) {
        return new BearerTokenRelayInterceptor(machineTokenProvider.getIfAvailable());
    }

    /**
     * Gets and refreshes {@code client_credentials} tokens outside of any HTTP request, so it also
     * works in batches.
     */
    @Configuration(proxyBeanMethods = false)
    @ConditionalOnClass(
            name = "org.springframework.security.oauth2.client.OAuth2AuthorizedClientManager")
    @ConditionalOnProperty(prefix = "barkous.rest-client.oauth2", name = "client-registration-id")
    static class MachineTokenConfiguration {

        @Bean
        @ConditionalOnMissingBean
        @ConditionalOnBean({
            ClientRegistrationRepository.class,
            OAuth2AuthorizedClientService.class
        })
        OAuth2AuthorizedClientManager barkousAuthorizedClientManager(
                ClientRegistrationRepository clientRegistrations,
                OAuth2AuthorizedClientService authorizedClients) {
            AuthorizedClientServiceOAuth2AuthorizedClientManager manager =
                    new AuthorizedClientServiceOAuth2AuthorizedClientManager(
                            clientRegistrations, authorizedClients);
            manager.setAuthorizedClientProvider(
                    OAuth2AuthorizedClientProviderBuilder.builder().clientCredentials().build());
            return manager;
        }

        @Bean
        @ConditionalOnMissingBean
        MachineTokenProvider barkousMachineTokenProvider(
                ObjectProvider<OAuth2AuthorizedClientManager> authorizedClientManagers,
                BarkousRestClientProperties properties) {
            String registrationId = properties.getOauth2().getClientRegistrationId();
            return () -> {
                OAuth2AuthorizedClientManager authorizedClientManager =
                        authorizedClientManagers.getIfAvailable();
                if (authorizedClientManager == null) {
                    return Optional.empty();
                }
                OAuth2AuthorizedClient client =
                        authorizedClientManager.authorize(
                                OAuth2AuthorizeRequest.withClientRegistrationId(registrationId)
                                        .principal(MACHINE_PRINCIPAL)
                                        .build());
                return Optional.ofNullable(client)
                        .map(authorized -> authorized.getAccessToken().getTokenValue());
            };
        }
    }
}
