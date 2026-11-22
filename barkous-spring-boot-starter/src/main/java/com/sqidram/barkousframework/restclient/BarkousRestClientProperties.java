package com.sqidram.barkousframework.restclient;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

/** Settings of the Barkous Feign clients ({@code barkous.rest-client.*}). */
@Data
@ConfigurationProperties(prefix = "barkous.rest-client")
public class BarkousRestClientProperties {

    private OAuth2 oauth2 = new OAuth2();

    @Data
    public static class OAuth2 {

        /**
         * Registration ({@code spring.security.oauth2.client.registration.<id>}) used to get a
         * machine-to-machine token ({@code client_credentials}) when no user token is available.
         * Empty disables machine-to-machine calls.
         */
        private String clientRegistrationId;
    }
}
