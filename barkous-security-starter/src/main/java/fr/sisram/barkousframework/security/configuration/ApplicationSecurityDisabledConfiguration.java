package fr.sisram.barkousframework.security.configuration;

import static fr.sisram.barkousframework.security.configuration.ApplicationGlobalSecurityConfiguration.*;

import fr.sisram.barkousframework.security.filter.LocalDevelopmentAnonymousAuthenticationFilter;
import fr.sisram.barkousframework.security.model.SecurityConfigurationProperties;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.BooleanUtils;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.annotation.web.configurers.HeadersConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.cors.CorsConfiguration;

@Slf4j
@Configuration
@EnableWebSecurity
@ConditionalOnProperty(
        name = "barkous.framework.security.auth-enabled",
        havingValue = "false",
        matchIfMissing = true)
public class ApplicationSecurityDisabledConfiguration {

    private final SecurityConfigurationProperties securityConfigurationProperties;

    public ApplicationSecurityDisabledConfiguration(
            SecurityConfigurationProperties securityConfigurationProperties) {
        this.securityConfigurationProperties = securityConfigurationProperties;
    }

    @Bean
    public SecurityFilterChain apiFilterChain(HttpSecurity httpSecurity) throws Exception {
        log.info("Configuring Authentication Manager");

        boolean checkAuth = securityConfigurationProperties.isAuthEnabled();
        log.info(
                "Configuring HTTP Security, Authentication Checks Enabled: {}",
                BooleanUtils.toStringOnOff(checkAuth).toUpperCase());

        httpSecurity
                .anonymous(
                        anonymousConfig ->
                                anonymousConfig.authenticationFilter(
                                        new LocalDevelopmentAnonymousAuthenticationFilter()))
                .authorizeHttpRequests(authConfig -> authConfig.anyRequest().permitAll())
                .cors(
                        cors ->
                                cors.configurationSource(
                                        request -> {
                                            CorsConfiguration configuration =
                                                    new CorsConfiguration();
                                            configuration.setAllowedOrigins(ALLOWED_HEADERS);
                                            configuration.setAllowedMethods(ALLOWED_METHODS);
                                            configuration.setAllowedHeaders(ALLOWED_ORIGINS);
                                            return configuration;
                                        }))
                .csrf(AbstractHttpConfigurer::disable)
                .headers(
                        headerConfig ->
                                headerConfig.frameOptions(
                                        HeadersConfigurer.FrameOptionsConfig::disable))
                .sessionManagement(
                        sessionConfig ->
                                sessionConfig.sessionCreationPolicy(
                                        SessionCreationPolicy.STATELESS))
                .formLogin(AbstractHttpConfigurer::disable);

        return httpSecurity.getOrBuild();
    }
}
