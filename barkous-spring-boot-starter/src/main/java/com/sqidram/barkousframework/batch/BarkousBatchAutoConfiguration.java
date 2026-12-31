// Copyright (c) 2025-2026 sqidram. Licensed under the Apache License, Version 2.0 (see LICENSE).
package com.sqidram.barkousframework.batch;

import com.sqidram.barkousframework.batch.mapper.JobSummaryMapper;
import com.sqidram.barkousframework.batch.model.ExitCode;
import com.sqidram.barkousframework.kernel.error.DomainException;
import com.sqidram.barkousframework.kernel.error.InfrastructureException;
import org.mapstruct.factory.Mappers;
import org.springframework.batch.core.configuration.JobRegistry;
import org.springframework.batch.core.configuration.support.MapJobRegistry;
import org.springframework.batch.core.job.Job;
import org.springframework.batch.core.launch.JobOperator;
import org.springframework.batch.core.launch.support.TaskExecutorJobOperator;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.boot.ExitCodeExceptionMapper;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.batch.autoconfigure.BatchAutoConfiguration;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.core.task.SimpleAsyncTaskExecutor;

/**
 * Batch feature: asynchronous job launching, job summaries and exit codes. Active when Spring Batch
 * is on the classpath and configured.
 */
@AutoConfiguration(after = BatchAutoConfiguration.class)
@ConditionalOnClass(Job.class)
@ConditionalOnBean(JobRepository.class)
@EnableConfigurationProperties(BarkousBatchProperties.class)
public class BarkousBatchAutoConfiguration {

    /**
     * Starts jobs without blocking the caller, for the REST job controllers. The {@code
     * jobOperator} bean of Spring Boot stays the default one.
     */
    @Bean
    @ConditionalOnMissingBean(name = "asyncJobOperator")
    public JobOperator asyncJobOperator(
            JobRepository jobRepository, ObjectProvider<JobRegistry> jobRegistry) throws Exception {
        TaskExecutorJobOperator jobOperator = new TaskExecutorJobOperator();
        jobOperator.setTaskExecutor(new SimpleAsyncTaskExecutor());
        jobOperator.setJobRepository(jobRepository);
        jobOperator.setJobRegistry(jobRegistry.getIfAvailable(MapJobRegistry::new));
        jobOperator.afterPropertiesSet();
        return jobOperator;
    }

    @Bean
    @ConditionalOnMissingBean
    public JobSummaryMapper jobSummaryMapper() {
        return Mappers.getMapper(JobSummaryMapper.class);
    }

    /** Process exit code of a failed batch, by kind of error. */
    @Bean
    @ConditionalOnMissingBean
    public ExitCodeExceptionMapper barkousExitCodeExceptionMapper() {
        return exception -> {
            if (exception.getCause() instanceof InfrastructureException) {
                return ExitCode.INFRASTRUCTURE_ERROR.getCode();
            } else if (exception.getCause() instanceof DomainException) {
                return ExitCode.DOMAIN_ERROR.getCode();
            }
            return ExitCode.UNHANDLED_ERROR.getCode();
        };
    }
}
