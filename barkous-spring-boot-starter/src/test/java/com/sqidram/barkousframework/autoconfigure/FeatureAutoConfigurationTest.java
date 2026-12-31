// Copyright (c) 2025-2026 sqidram. Licensed under the Apache License, Version 2.0 (see LICENSE).
package com.sqidram.barkousframework.autoconfigure;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;

import com.sqidram.barkousframework.batch.BarkousBatchAutoConfiguration;
import com.sqidram.barkousframework.batch.mapper.JobSummaryMapper;
import com.sqidram.barkousframework.data.BarkousDataAutoConfiguration;
import com.sqidram.barkousframework.data.BarkousSearchProperties;
import com.sqidram.barkousframework.data.DataExceptionHandler;
import com.sqidram.barkousframework.data.JpaSearchFactory;
import com.sqidram.barkousframework.data.cassandra.BarkousCassandraSearchAutoConfiguration;
import com.sqidram.barkousframework.data.cassandra.CassandraSearchFactory;
import com.sqidram.barkousframework.data.elasticsearch.BarkousElasticsearchSearchAutoConfiguration;
import com.sqidram.barkousframework.data.elasticsearch.ElasticsearchSearchFactory;
import com.sqidram.barkousframework.data.mongodb.BarkousMongoSearchAutoConfiguration;
import com.sqidram.barkousframework.data.mongodb.MongoSearchFactory;
import com.sqidram.barkousframework.data.neo4j.BarkousNeo4jSearchAutoConfiguration;
import com.sqidram.barkousframework.data.neo4j.Neo4jSearchFactory;
import com.sqidram.barkousframework.data.redis.BarkousRedisSearchAutoConfiguration;
import com.sqidram.barkousframework.data.redis.RedisSearchFactory;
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
import org.springframework.data.cassandra.core.CassandraOperations;
import org.springframework.data.elasticsearch.core.ElasticsearchOperations;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.mongodb.core.MongoOperations;
import org.springframework.data.neo4j.core.Neo4jClient;
import org.springframework.data.neo4j.core.Neo4jOperations;
import org.springframework.data.neo4j.core.mapping.Neo4jMappingContext;
import org.springframework.data.redis.core.RedisKeyValueTemplate;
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
                                .hasSingleBean(JpaSearchFactory.class)
                                .hasSingleBean(DataExceptionHandler.class);
                        assertThat(context.getBean(BarkousSearchProperties.class).getMaxPageSize())
                                .isEqualTo(50);
                    });
        }

        @Test
        void inactiveWithoutAnEntityManagerFactory() {
            runner.run(context -> assertThat(context).doesNotHaveBean(JpaSearchFactory.class));
        }

        @Test
        void inactiveWithoutSpringDataJpa() {
            runner.withBean(EntityManagerFactory.class, () -> mock(EntityManagerFactory.class))
                    .withClassLoader(new FilteredClassLoader(JpaRepository.class))
                    .run(context -> assertThat(context).doesNotHaveBean(JpaSearchFactory.class));
        }

        @Test
        void noWebErrorHandlerOutsideAWebApplication() {
            new ApplicationContextRunner()
                    .withConfiguration(AutoConfigurations.of(BarkousDataAutoConfiguration.class))
                    .withBean(EntityManagerFactory.class, () -> mock(EntityManagerFactory.class))
                    .run(context ->
                            assertThat(context)
                                    .hasSingleBean(JpaSearchFactory.class)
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

    /** Each storage gets its search factory when Spring Data has set it up. */
    @Nested
    class SearchStorages {

        private final ApplicationContextRunner runner =
                new ApplicationContextRunner()
                        .withConfiguration(
                                AutoConfigurations.of(
                                        BarkousMongoSearchAutoConfiguration.class,
                                        BarkousElasticsearchSearchAutoConfiguration.class,
                                        BarkousNeo4jSearchAutoConfiguration.class,
                                        BarkousCassandraSearchAutoConfiguration.class,
                                        BarkousRedisSearchAutoConfiguration.class));

        @Test
        void noFactoryWithoutAStorage() {
            runner.run(context ->
                    assertThat(context)
                            .doesNotHaveBean(MongoSearchFactory.class)
                            .doesNotHaveBean(ElasticsearchSearchFactory.class)
                            .doesNotHaveBean(Neo4jSearchFactory.class)
                            .doesNotHaveBean(CassandraSearchFactory.class)
                            .doesNotHaveBean(RedisSearchFactory.class));
        }

        @Test
        void eachStorageGetsItsFactory() {
            runner.withBean(MongoOperations.class, () -> mock(MongoOperations.class))
                    .withBean(
                            ElasticsearchOperations.class,
                            () -> mock(ElasticsearchOperations.class))
                    .withBean(Neo4jOperations.class, () -> mock(Neo4jOperations.class))
                    .withBean(Neo4jClient.class, () -> mock(Neo4jClient.class))
                    .withBean(Neo4jMappingContext.class, () -> mock(Neo4jMappingContext.class))
                    .withBean(CassandraOperations.class, () -> mock(CassandraOperations.class))
                    .withBean(RedisKeyValueTemplate.class, () -> mock(RedisKeyValueTemplate.class))
                    .run(context ->
                            assertThat(context)
                                    .hasSingleBean(MongoSearchFactory.class)
                                    .hasSingleBean(ElasticsearchSearchFactory.class)
                                    .hasSingleBean(Neo4jSearchFactory.class)
                                    .hasSingleBean(CassandraSearchFactory.class)
                                    .hasSingleBean(RedisSearchFactory.class)
                                    .hasSingleBean(BarkousSearchProperties.class));
        }

        @Test
        void inactiveWithoutTheSpringDataModule() {
            runner.withClassLoader(new FilteredClassLoader(MongoOperations.class))
                    .run(context -> assertThat(context).doesNotHaveBean(MongoSearchFactory.class));
        }
    }
}
