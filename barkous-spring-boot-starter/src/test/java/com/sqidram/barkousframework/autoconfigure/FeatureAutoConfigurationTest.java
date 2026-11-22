package com.sqidram.barkousframework.autoconfigure;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;

import com.sqidram.barkousframework.batch.BarkousBatchAutoConfiguration;
import com.sqidram.barkousframework.batch.mapper.JobSummaryMapper;
import com.sqidram.barkousframework.data.BarkousDataAutoConfiguration;
import com.sqidram.barkousframework.data.BarkousSearchProperties;
import com.sqidram.barkousframework.data.DataExceptionHandler;
import com.sqidram.barkousframework.data.EntitySearchSupport;
import com.sqidram.barkousframework.restclient.BarkousRestClientAutoConfiguration;
import com.sqidram.barkousframework.restclient.BearerTokenRelayInterceptor;
import com.sqidram.barkousframework.restclient.MachineTokenProvider;
import com.sqidram.barkousframework.security.config.BarkousSecurityGuardAutoConfiguration;
import com.sqidram.barkousframework.web.BarkousExceptionHandler;
import com.sqidram.barkousframework.web.BarkousWebAutoConfiguration;
import com.sqidram.barkousframework.web.PageQueryArgumentResolver;
import feign.RequestInterceptor;
import jakarta.persistence.EntityManagerFactory;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.batch.core.job.Job;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.test.context.FilteredClassLoader;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.boot.test.context.runner.WebApplicationContextRunner;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.web.servlet.DispatcherServlet;

/** Each feature switches itself on and off with its own classpath and beans. */
class FeatureAutoConfigurationTest {

    @Nested
    class Web {

        private final WebApplicationContextRunner runner =
                new WebApplicationContextRunner()
                        .withConfiguration(
                                AutoConfigurations.of(BarkousWebAutoConfiguration.class));

        @Test
        void activeInAServletApplication() {
            runner.run(context ->
                    assertThat(context)
                            .hasSingleBean(BarkousExceptionHandler.class)
                            .hasSingleBean(PageQueryArgumentResolver.class));
        }

        @Test
        void inactiveWithoutSpringMvc() {
            runner.withClassLoader(new FilteredClassLoader(DispatcherServlet.class))
                    .run(context ->
                            assertThat(context).doesNotHaveBean(BarkousExceptionHandler.class));
        }

        @Test
        void inactiveOutsideAWebApplication() {
            new ApplicationContextRunner()
                    .withConfiguration(AutoConfigurations.of(BarkousWebAutoConfiguration.class))
                    .run(context ->
                            assertThat(context).doesNotHaveBean(BarkousExceptionHandler.class));
        }

        @Test
        void applicationHandlerWins() {
            BarkousExceptionHandler mine = new BarkousExceptionHandler();
            runner.withBean(BarkousExceptionHandler.class, () -> mine)
                    .run(context ->
                            assertThat(context.getBean(BarkousExceptionHandler.class))
                                    .isSameAs(mine));
        }
    }

    @Nested
    class Data {

        private final WebApplicationContextRunner runner =
                new WebApplicationContextRunner()
                        .withConfiguration(
                                AutoConfigurations.of(BarkousDataAutoConfiguration.class));

        @Test
        void activeWhenJpaIsConfigured() {
            runner.withBean(EntityManagerFactory.class, () -> mock(EntityManagerFactory.class))
                    .withPropertyValues("barkous.search.max-page-size=50")
                    .run(context -> {
                        assertThat(context)
                                .hasSingleBean(EntitySearchSupport.class)
                                .hasSingleBean(DataExceptionHandler.class);
                        assertThat(context.getBean(BarkousSearchProperties.class).getMaxPageSize())
                                .isEqualTo(50);
                    });
        }

        @Test
        void inactiveWithoutAnEntityManagerFactory() {
            runner.run(context -> assertThat(context).doesNotHaveBean(EntitySearchSupport.class));
        }

        @Test
        void inactiveWithoutSpringDataJpa() {
            runner.withBean(EntityManagerFactory.class, () -> mock(EntityManagerFactory.class))
                    .withClassLoader(new FilteredClassLoader(JpaRepository.class))
                    .run(context -> assertThat(context).doesNotHaveBean(EntitySearchSupport.class));
        }

        @Test
        void noWebErrorHandlerOutsideAWebApplication() {
            new ApplicationContextRunner()
                    .withConfiguration(AutoConfigurations.of(BarkousDataAutoConfiguration.class))
                    .withBean(EntityManagerFactory.class, () -> mock(EntityManagerFactory.class))
                    .run(context ->
                            assertThat(context)
                                    .hasSingleBean(EntitySearchSupport.class)
                                    .doesNotHaveBean(DataExceptionHandler.class));
        }
    }

    @Nested
    class SecurityGuard {

        private final WebApplicationContextRunner runner =
                new WebApplicationContextRunner()
                        .withConfiguration(
                                AutoConfigurations.of(BarkousSecurityGuardAutoConfiguration.class));

        @Test
        void startsWhenSecurityIsOnTheClasspath() {
            runner.run(context -> assertThat(context).hasNotFailed());
        }

        @Test
        void refusesToStartUnprotected() {
            runner.withClassLoader(new FilteredClassLoader(JwtDecoder.class))
                    .run(context ->
                            assertThat(context)
                                    .hasFailed()
                                    .getFailure()
                                    .rootCause()
                                    .hasMessageContaining(
                                            "spring-boot-starter-oauth2-resource-server"));
        }

        @Test
        void startsUnprotectedWhenExplicitlyDisabled() {
            runner.withClassLoader(new FilteredClassLoader(JwtDecoder.class))
                    .withPropertyValues("barkous.security.enabled=false")
                    .run(context -> assertThat(context).hasNotFailed());
        }
    }

    @Nested
    class RestClient {

        private final ApplicationContextRunner runner =
                new ApplicationContextRunner()
                        .withConfiguration(
                                AutoConfigurations.of(BarkousRestClientAutoConfiguration.class));

        @Test
        void relaysTokensWhenFeignIsPresent() {
            runner.run(context ->
                    assertThat(context)
                            .hasSingleBean(BearerTokenRelayInterceptor.class)
                            .doesNotHaveBean(MachineTokenProvider.class));
        }

        @Test
        void inactiveWithoutFeign() {
            runner.withClassLoader(new FilteredClassLoader(RequestInterceptor.class))
                    .run(context ->
                            assertThat(context).doesNotHaveBean(BearerTokenRelayInterceptor.class));
        }

        @Test
        void machineTokensWhenAClientRegistrationIsConfigured() {
            runner.withPropertyValues("barkous.rest-client.oauth2.client-registration-id=barkous")
                    .run(context -> assertThat(context).hasSingleBean(MachineTokenProvider.class));
        }
    }

    @Nested
    class Batch {

        private final ApplicationContextRunner runner =
                new ApplicationContextRunner()
                        .withConfiguration(
                                AutoConfigurations.of(BarkousBatchAutoConfiguration.class));

        @Test
        void activeWhenSpringBatchIsConfigured() {
            runner.withBean(JobRepository.class, () -> mock(JobRepository.class))
                    .run(context ->
                            assertThat(context)
                                    .hasSingleBean(JobSummaryMapper.class)
                                    .hasBean("asyncJobOperator"));
        }

        @Test
        void inactiveWithoutAJobRepository() {
            runner.run(context -> assertThat(context).doesNotHaveBean(JobSummaryMapper.class));
        }

        @Test
        void inactiveWithoutSpringBatch() {
            runner.withBean(JobRepository.class, () -> mock(JobRepository.class))
                    .withClassLoader(new FilteredClassLoader(Job.class))
                    .run(context -> assertThat(context).doesNotHaveBean(JobSummaryMapper.class));
        }
    }
}
