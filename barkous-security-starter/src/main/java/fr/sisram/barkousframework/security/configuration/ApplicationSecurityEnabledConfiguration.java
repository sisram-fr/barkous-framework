package fr.sisram.barkousframework.security.configuration;

import fr.sisram.barkousframework.security.contract.spi.UamUserService;
import fr.sisram.barkousframework.security.exception.BarkousAuthenticationFailureHandler;
import fr.sisram.barkousframework.security.filter.AuthenticationChecksFilter;
import fr.sisram.barkousframework.security.filter.BarkousUserDetailsAuthenticationProvider;
import fr.sisram.barkousframework.security.filter.NoRedirectStrategy;
import fr.sisram.barkousframework.security.model.SecurityConfigurationProperties;
import fr.sisram.barkousframework.security.service.BarkousUserService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.BooleanUtils;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.authentication.builders.AuthenticationManagerBuilder;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.annotation.web.configurers.HeadersConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.access.ExceptionTranslationFilter;
import org.springframework.security.web.authentication.AuthenticationFailureHandler;
import org.springframework.security.web.authentication.SimpleUrlAuthenticationSuccessHandler;
import org.springframework.security.web.util.matcher.AndRequestMatcher;
import org.springframework.security.web.util.matcher.NegatedRequestMatcher;
import org.springframework.security.web.util.matcher.RegexRequestMatcher;
import org.springframework.security.web.util.matcher.RequestMatcher;

@Slf4j
@Configuration
@EnableWebSecurity
@ConditionalOnProperty(name = "barkous.framework.security.auth-enabled", havingValue = "true")
public class ApplicationSecurityEnabledConfiguration {
    private static final RequestMatcher PROTECTED_URLS =
            new AndRequestMatcher(
                    new RegexRequestMatcher("^((?!/*/error).)*$", null),
                    new RegexRequestMatcher("^((?!/*/actuator).)*$", null),
                    new RegexRequestMatcher("^((?!/*/api-docs).)*$", null),
                    new RegexRequestMatcher("^((?!/*/users).)*$", null));

    private static final RequestMatcher PUBLIC_URLS = new NegatedRequestMatcher(PROTECTED_URLS);

    private final SecurityConfigurationProperties securityConfigurationProperties;

    private final UserDetailsService securityService;

    public ApplicationSecurityEnabledConfiguration(
            SecurityConfigurationProperties securityConfigurationProperties,
            UserDetailsService securityService) {
        this.securityConfigurationProperties = securityConfigurationProperties;
        this.securityService = securityService;
    }

    public AuthenticationChecksFilter restAuthenticationFilter(
            AuthenticationFailureHandler authenticationFailureHandler,
            SimpleUrlAuthenticationSuccessHandler successHandler,
            AuthenticationManager authenticationManager) {
        log.info("Registering Authentication Filter");
        final AuthenticationChecksFilter filter = new AuthenticationChecksFilter(PROTECTED_URLS);
        filter.setAuthenticationManager(authenticationManager);
        filter.setAuthenticationSuccessHandler(successHandler);
        filter.setAuthenticationFailureHandler(authenticationFailureHandler);
        return filter;
    }

    @Bean
    public BarkousUserService barkousUserService(UamUserService uamUserService) {
        return new BarkousUserService(uamUserService);
    }

    @Bean
    public BarkousUserDetailsAuthenticationProvider uamAuthenticationProvider() {
        log.info("Initializing Authentication Provider");
        return new BarkousUserDetailsAuthenticationProvider(securityService);
    }

    @Bean
    public SimpleUrlAuthenticationSuccessHandler authenticationSuccessHandler() {
        log.info("Registering AuthenticationSuccessHandler");
        final SimpleUrlAuthenticationSuccessHandler successHandler =
                new SimpleUrlAuthenticationSuccessHandler();
        successHandler.setRedirectStrategy(new NoRedirectStrategy());
        return successHandler;
    }

    @Bean
    public AuthenticationFailureHandler authenticationFailureHandler() {
        log.info("Registering AuthenticationFailureHandler");
        BarkousAuthenticationFailureHandler failureHandler =
                new BarkousAuthenticationFailureHandler();
        failureHandler.setRedirectStrategy(new NoRedirectStrategy());
        return failureHandler;
    }

    @Bean
    public SecurityFilterChain apiFilterChain(
            HttpSecurity httpSecurity,
            SimpleUrlAuthenticationSuccessHandler authenticationSuccessHandler,
            AuthenticationFailureHandler authenticationFailureHandler,
            BarkousUserDetailsAuthenticationProvider barkousUserDetailsAuthenticationProvider)
            throws Exception {
        log.info("Configuring Authentication Manager");

        boolean checkAuth = securityConfigurationProperties.isAuthEnabled();
        log.info(
                "Configuring HTTP Security, MobileSSO Checks Enabled: {}",
                BooleanUtils.toStringOnOff(checkAuth).toUpperCase());

        log.debug("Security protected urls pattern = {}", PROTECTED_URLS);
        log.debug("Security public urls pattern = {}", PUBLIC_URLS);

        AuthenticationManagerBuilder authenticationManagerBuilder =
                httpSecurity.getSharedObject(AuthenticationManagerBuilder.class);
        authenticationManagerBuilder.authenticationProvider(
                barkousUserDetailsAuthenticationProvider);
        AuthenticationManager authenticationManager = authenticationManagerBuilder.build();

        httpSecurity
                .authorizeHttpRequests(
                        request ->
                                request.requestMatchers(PROTECTED_URLS)
                                        .authenticated()
                                        .requestMatchers(PUBLIC_URLS)
                                        .anonymous()
                                        .anyRequest()
                                        .authenticated())
                .cors(Customizer.withDefaults())
                .csrf(AbstractHttpConfigurer::disable)
                .headers(
                        headerConfig ->
                                headerConfig.frameOptions(
                                        HeadersConfigurer.FrameOptionsConfig::disable))
                .sessionManagement(
                        sessionConfig ->
                                sessionConfig.sessionCreationPolicy(
                                        SessionCreationPolicy.STATELESS))
                .authenticationManager(authenticationManager)
                .authenticationProvider(barkousUserDetailsAuthenticationProvider)
                .addFilterBefore(
                        restAuthenticationFilter(
                                authenticationFailureHandler,
                                authenticationSuccessHandler,
                                authenticationManager),
                        ExceptionTranslationFilter.class)
                .formLogin(AbstractHttpConfigurer::disable);

        return httpSecurity.getOrBuild();
    }
}
