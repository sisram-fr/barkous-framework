package fr.sisram.barkousframework.security.configuration;

import fr.sisram.barkousframework.security.expression.ExtendedSecurityExpressionHandler;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.access.expression.method.MethodSecurityExpressionHandler;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import org.springframework.web.filter.CorsFilter;

@Slf4j
@Configuration
@EnableMethodSecurity(securedEnabled = true)
public class ApplicationGlobalSecurityConfiguration {

    public static final List<String> EXPOSED_HEADERS =
            Arrays.asList(
                    "Access-Control-Allow-Origin",
                    "Access-Control-Allow-Credentials",
                    "Authorization");
    public static final List<String> ALLOWED_HEADERS = Collections.singletonList("*");
    public static final List<String> ALLOWED_METHODS = Collections.singletonList("*");
    public static final List<String> ALLOWED_ORIGINS = Collections.singletonList("*");

    @Bean
    static MethodSecurityExpressionHandler methodSecurityExpressionHandler() {
        return new ExtendedSecurityExpressionHandler();
    }

    @Bean
    public CorsFilter corsFilter() {
        log.info("Configuring CORS");
        final UrlBasedCorsConfigurationSource urlBasedCorsConfigurationSource =
                new UrlBasedCorsConfigurationSource();

        final CorsConfiguration corsConfiguration = new CorsConfiguration();

        corsConfiguration.setAllowedOrigins(ALLOWED_ORIGINS);
        corsConfiguration.setAllowedMethods(ALLOWED_METHODS);
        corsConfiguration.setAllowedHeaders(ALLOWED_HEADERS);
        corsConfiguration.setExposedHeaders(EXPOSED_HEADERS);

        if (log.isDebugEnabled()) {
            log.debug("Cors Allowed Origins = {}", Arrays.toString(ALLOWED_ORIGINS.toArray()));
            log.debug("Cors Allowed Methods = {}", Arrays.toString(ALLOWED_METHODS.toArray()));
            log.debug("Cors Allowed Headers = {}", Arrays.toString(ALLOWED_HEADERS.toArray()));
        }

        urlBasedCorsConfigurationSource.registerCorsConfiguration("/**", corsConfiguration);
        return new CorsFilter(urlBasedCorsConfigurationSource);
    }
}
