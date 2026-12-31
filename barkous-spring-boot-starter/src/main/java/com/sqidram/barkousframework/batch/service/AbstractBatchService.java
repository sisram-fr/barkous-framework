// Copyright (c) 2025-2026 sqidram. Licensed under the Apache License, Version 2.0 (see LICENSE).
package com.sqidram.barkousframework.batch.service;

import static com.sqidram.barkousframework.batch.exception.AlreadyRunningJobException.ALREADY_RUNNING_JOB_EXCEPTION;
import static com.sqidram.barkousframework.batch.exception.JobRuntimeException.JOB_CANNOT_BE_STOPPED;
import static com.sqidram.barkousframework.batch.exception.UnrecognizedJobException.NOT_SUCH_JOB_ERROR_MESSAGE;
import static com.sqidram.barkousframework.batch.model.BatchConstants.JOB_RUN_ID;

import com.sqidram.barkousframework.batch.BarkousBatchProperties;
import com.sqidram.barkousframework.batch.exception.AlreadyRunningJobException;
import com.sqidram.barkousframework.batch.exception.JobRuntimeException;
import com.sqidram.barkousframework.batch.exception.UnrecognizedJobException;
import com.sqidram.barkousframework.batch.mapper.JobSummaryMapper;
import com.sqidram.barkousframework.batch.model.*;
import com.sqidram.barkousframework.batch.model.job.JobExecutionParameter;
import com.sqidram.barkousframework.batch.model.job.JobRequest;
import com.sqidram.barkousframework.batch.model.job.JobSummary;
import com.sqidram.barkousframework.kernel.error.AlertLevel;
import com.sqidram.barkousframework.kernel.error.InfrastructureException;
import java.lang.reflect.ParameterizedType;
import java.text.MessageFormat;
import java.util.*;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.batch.core.BatchStatus;
import org.springframework.batch.core.job.Job;
import org.springframework.batch.core.job.JobExecution;
import org.springframework.batch.core.job.parameters.JobParametersBuilder;
import org.springframework.batch.core.launch.JobExecutionAlreadyRunningException;
import org.springframework.batch.core.launch.JobExecutionNotRunningException;
import org.springframework.batch.core.launch.JobOperator;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.beans.factory.NoSuchBeanDefinitionException;
import org.springframework.context.ApplicationContext;
import org.springframework.util.CollectionUtils;

/**
 * Ready-made {@link BatchService}: starts the jobs without blocking, refuses to start a job twice
 * unless {@code barkous.batch.force} is on, and lists the executions.
 *
 * @param <J> the enum of the jobs
 */
@Slf4j
@RequiredArgsConstructor
public abstract class AbstractBatchService<J extends BatchType<J>> implements BatchService<J> {

    private final ApplicationContext applicationContext;
    private final JobOperator asyncJobOperator;
    private final JobRepository jobRepository;
    private final BarkousBatchProperties batchProperties;
    private final JobSummaryMapper jobSummaryMapper;

    @Override
    public JobExecution executeJob(JobRequest<J> jobRequest) {
        log.info("Starting job {}", jobRequest.getJob().getJobName());
        Job job = this.checkJobExists(jobRequest);
        this.checkAndStopRunningJobs(jobRequest);
        return this.executeJob(job, jobRequest.getJobExecutionParameters());
    }

    @Override
    public List<String> getJobNames() {
        try {
            J[] enumConstants = getJobTypeClass().getEnumConstants();
            return Arrays.stream(enumConstants)
                    .map(BatchType::getJobName)
                    .collect(Collectors.toList());
        } catch (Exception e) {
            throw new InfrastructureException("Cannot get job names", AlertLevel.CRITICAL);
        }
    }

    @Override
    public void stopJob(JobRequest<J> jobRequest) {
        this.checkJobExists(jobRequest);
        this.checkAndStopRunningJobs(jobRequest);
    }

    @Override
    public List<JobSummary> getJobStatus(J job, boolean runningOnly) {
        if (runningOnly) {
            return jobSummaryMapper.toJobSummary(
                    jobRepository.findRunningJobExecutions(job.getJobName()).stream().toList());
        }
        return this.jobRepository.getJobInstances(job.getJobName(), 0, 50).stream()
                .map(this.jobRepository::getJobExecutions)
                .map(jobSummaryMapper::toJobSummary)
                .flatMap(List::stream)
                .toList();
    }

    @Override
    public List<JobSummary> getLastJobExecutionForEachJob(J[] jobs) {
        List<J> jobTypes = Arrays.asList(jobs);
        return jobTypes.stream()
                .map(jobType -> this.jobRepository.getLastJobInstance(jobType.getJobName()))
                .filter(Objects::nonNull)
                .map(instance ->
                        this.jobSummaryMapper.toJobSummary(
                                this.jobRepository.getLastJobExecution(instance)))
                .toList();
    }

    private JobExecution executeJob(Job job, List<JobExecutionParameter> jobExecutionParameters) {
        try {
            JobParametersBuilder jobParametersBuilder = new JobParametersBuilder();
            jobExecutionParameters.add(
                    new JobExecutionParameter(JOB_RUN_ID, System.currentTimeMillis()));
            jobExecutionParameters.stream()
                    .forEach(jb ->
                            jobParametersBuilder.addJobParameter(
                                    jb.getParamName(),
                                    jb.getParamValue(),
                                    (Class) jb.getParamValue().getClass()));
            return asyncJobOperator.start(job, jobParametersBuilder.toJobParameters());
        } catch (Exception e) {
            throw new JobRuntimeException(e.getMessage(), AlertLevel.CRITICAL);
        }
    }

    private void checkAndStopRunningJobs(JobRequest<J> jobRequest) {
        Set<JobExecution> jobExecutions =
                this.jobRepository.findRunningJobExecutions(jobRequest.getJob().getJobName());

        if (!CollectionUtils.isEmpty(jobExecutions)) {
            boolean forceExecution = batchProperties.isForce();
            if (!forceExecution) {
                throw new AlreadyRunningJobException(
                        MessageFormat.format(
                                ALREADY_RUNNING_JOB_EXCEPTION, jobRequest.getJob().getJobName()),
                        AlertLevel.CRITICAL);
            }
            this.forceStopRunningJobs(jobExecutions);
        }
    }

    private void forceStopRunningJobs(Set<JobExecution> jobExecutions) {
        jobExecutions.forEach(this::forceStopRunningJob);
    }

    private void forceStopRunningJob(JobExecution jobExecution) {
        try {
            if (jobExecution.getStatus().equals(BatchStatus.STARTING)
                    || jobExecution.getStatus().equals(BatchStatus.STARTED)) {
                this.asyncJobOperator.stop(jobExecution);
            }
            this.asyncJobOperator.abandon(jobExecution);
        } catch (JobExecutionNotRunningException jobExecutionNotRunningException) {
            throw new JobRuntimeException(
                    MessageFormat.format(
                            JOB_CANNOT_BE_STOPPED, jobExecution.getJobInstance().getJobName()),
                    AlertLevel.CRITICAL);
        } catch (JobExecutionAlreadyRunningException e) {
            throw new JobRuntimeException(
                    MessageFormat.format(
                            JOB_CANNOT_BE_STOPPED, jobExecution.getJobInstance().getJobName()),
                    AlertLevel.CRITICAL);
        }
    }

    private Job checkJobExists(JobRequest<J> jobRequest) {
        try {
            return applicationContext.getBean(jobRequest.getJob().getJobName(), Job.class);
        } catch (NoSuchBeanDefinitionException exception) {
            throw new UnrecognizedJobException(
                    NOT_SUCH_JOB_ERROR_MESSAGE + ": " + jobRequest.getJob().getJobName(),
                    AlertLevel.CRITICAL);
        }
    }

    private Class<J> getJobTypeClass() {
        return ((Class<J>)
                ((ParameterizedType) getClass().getGenericSuperclass())
                        .getActualTypeArguments()[0]);
    }
}
