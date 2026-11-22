package com.sqidram.barkousframework.security.config;

import com.sqidram.barkousframework.kernel.security.CurrentUser;
import com.sqidram.barkousframework.security.authentication.SecurityContextCurrentUser;
import com.sqidram.barkousframework.security.web.ErrorPayloadAccessDeniedHandler;
import com.sqidram.barkousframework.security.web.ErrorPayloadAuthenticationEntryPoint;
import com.sqidram.barkousframework.security.web.ErrorPayloadWriter;
import com.sqidram.barkousframework.security.web.SecurityExceptionAdvice;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnWebApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.security.autoconfigure.SecurityAutoConfiguration;
import org.springframework.boot.security.oauth2.server.resource.autoconfigure.OAuth2ResourceServerAutoConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import tools.jackson.databind.json.JsonMapper;

/**
 * Security feature. Secure by default:
 *
 * <ul>
 *   <li>every request needs a valid JWT from the identity provider ({@link
 *       SecuredWebSecurityConfiguration});
 *   <li>{@code barkous.security.enabled=false} is only accepted in the local, dev and test profiles
 *       ({@link UnsecuredWebSecurityConfiguration});
 *   <li>401 and 403 answers carry an {@code ErrorPayload}; CORS comes from the configuration;
 *       {@code @PreAuthorize} is on.
 * </ul>
 *
 * <p>It runs before the Spring Boot security auto-configurations, so their default setup steps
 * aside.
 */
@AutoConfiguration(
        before = {SecurityAutoConfiguration.class, OAuth2ResourceServerAutoConfiguration.class},
        beforeName =
                "org.springframework.boot.security.autoconfigure.actuate.web.servlet.ManagementWebSecurityAutoConfiguration")
@ConditionalOnWebApplication(type = ConditionalOnWebApplication.Type.SERVLET)
@ConditionalOnClass({SecurityFilterChain.class, JwtDecoder.class})
@EnableConfigurationProperties(BarkousSecurityProperties.class)
@Import({
    SecuredWebSecurityConfiguration.class,
    UnsecuredWebSecurityConfiguration.class,
    BarkousSecurityAutoConfiguration.MethodSecurityConfiguration.class,
    BarkousSecurityAutoConfiguration.MvcSecurityConfiguration.class
})
public class BarkousSecurityAutoConfiguration {

    /** Who runs the current use case, for the application ring. */
    @Bean
    @ConditionalOnMissingBean(CurrentUser.class)
    public SecurityContextCurrentUser barkousCurrentUser() {
        return new SecurityContextCurrentUser();
    }

    @Bean
    @ConditionalOnMissingBean
    public ErrorPayloadWriter barkousErrorPayloadWriter(ObjectProvider<JsonMapper> jsonMapper) {
        return new ErrorPayloadWriter(jsonMapper.getIfAvailable());
    }

    @Bean
    @ConditionalOnMissingBean
    public ErrorPayloadAuthenticationEntryPoint barkousAuthenticationEntryPoint(
            ErrorPayloadWriter writer) {
        return new ErrorPayloadAuthenticationEntryPoint(writer);
    }

    @Bean
    @ConditionalOnMissingBean
    public ErrorPayloadAccessDeniedHandler barkousAccessDeniedHandler(ErrorPayloadWriter writer) {
        return new ErrorPayloadAccessDeniedHandler(writer);
    }

    /**
     * CORS configuration used by the filter chains. No origin is allowed unless listed in {@code
     * barkous.security.cors.allowed-origins}. Named {@code corsConfigurationSource} so that Spring
     * Security picks it up.
     */
    @Bean
    @ConditionalOnMissingBean(name = "corsConfigurationSource")
    public CorsConfigurationSource corsConfigurationSource(BarkousSecurityProperties properties) {
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        BarkousSecurityProperties.Cors cors = properties.getCors();
        if (!cors.getAllowedOrigins().isEmpty()) {
            CorsConfiguration configuration = new CorsConfiguration();
            configuration.setAllowedOrigins(cors.getAllowedOrigins());
            configuration.setAllowedMethods(cors.getAllowedMethods());
            configuration.setAllowedHeaders(cors.getAllowedHeaders());
            configuration.setExposedHeaders(cors.getExposedHeaders());
            configuration.setAllowCredentials(cors.isAllowCredentials());
            configuration.setMaxAge(cors.getMaxAge());
            source.registerCorsConfiguration("/**", configuration);
        }
        return source;
    }

    /** Enables {@code @PreAuthorize}, {@code @Secured}... on the application beans. */
    @Configuration(proxyBeanMethods = false)
    @EnableMethodSecurity(securedEnabled = true)
    static class MethodSecurityConfiguration {}

    /** Keeps 401 / 403 for security exceptions raised inside controllers (@PreAuthorize...). */
    @Configuration(proxyBeanMethods = false)
    @ConditionalOnClass(name = "org.springframework.web.servlet.DispatcherServlet")
    static class MvcSecurityConfiguration {

        @Bean
        @ConditionalOnMissingBean
        SecurityExceptionAdvice barkousSecurityExceptionAdvice(
                ErrorPayloadAuthenticationEntryPoint authenticationEntryPoint,
                ErrorPayloadAccessDeniedHandler accessDeniedHandler) {
            return new SecurityExceptionAdvice(authenticationEntryPoint, accessDeniedHandler);
        }
    }
}
