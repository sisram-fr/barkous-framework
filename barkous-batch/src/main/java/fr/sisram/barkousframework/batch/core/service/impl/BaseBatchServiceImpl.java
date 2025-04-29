package fr.sisram.barkousframework.batch.core.service.impl;

import static fr.sisram.barkousframework.batch.core.exception.AlreadyRunningJobException.ALREADY_RUNNING_JOB_EXCEPTION;
import static fr.sisram.barkousframework.batch.core.exception.JobRuntimeException.JOB_CANNOT_BE_STOPPED;
import static fr.sisram.barkousframework.batch.core.exception.UnrecognizedJobException.NOT_SUCH_JOB_ERROR_MESSAGE;
import static fr.sisram.barkousframework.batch.core.model.BatchConstants.JOB_RUN_ID;

import fr.sisram.barkousframework.batch.core.configuration.BatchConfigurationProperties;
import fr.sisram.barkousframework.batch.core.exception.AlreadyRunningJobException;
import fr.sisram.barkousframework.batch.core.exception.JobRuntimeException;
import fr.sisram.barkousframework.batch.core.exception.UnrecognizedJobException;
import fr.sisram.barkousframework.batch.core.mapper.JobSummaryMapper;
import fr.sisram.barkousframework.batch.core.model.*;
import fr.sisram.barkousframework.batch.core.model.job.JobExecutionParameter;
import fr.sisram.barkousframework.batch.core.model.job.JobRequest;
import fr.sisram.barkousframework.batch.core.model.job.JobSummary;
import fr.sisram.barkousframework.batch.core.service.BatchService;
import fr.sisram.barkousframework.exceptions.contract.InfrastructureException;
import fr.sisram.barkousframework.exceptions.contract.errorpayload.AlertLevel;

import java.lang.reflect.ParameterizedType;
import java.text.MessageFormat;
import java.util.*;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.batch.core.*;
import org.springframework.batch.core.explore.JobExplorer;
import org.springframework.batch.core.launch.JobExecutionNotRunningException;
import org.springframework.batch.core.launch.JobLauncher;
import org.springframework.batch.core.launch.JobOperator;
import org.springframework.batch.core.launch.NoSuchJobExecutionException;
import org.springframework.batch.core.repository.JobExecutionAlreadyRunningException;
import org.springframework.context.ApplicationContext;
import org.springframework.util.CollectionUtils;

@Slf4j
@RequiredArgsConstructor
public abstract class BaseBatchServiceImpl<J extends BatchType<J>> implements BatchService<J> {

    private final ApplicationContext applicationContext;
    private final JobLauncher asyncJobLauncher;
    private final JobExplorer jobExplorer;
    private final JobOperator jobOperator;
    private final BatchConfigurationProperties batchConfigurationProperties;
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
                    jobExplorer.findRunningJobExecutions(job.getJobName()).stream().toList());
        }
        return this.jobExplorer.getJobInstances(job.getJobName(), 0, 50).stream()
                .map(this.jobExplorer::getJobExecutions)
                .map(jobSummaryMapper::toJobSummary)
                .flatMap(List::stream)
                .toList();
    }

    @Override
    public List<JobSummary> getLastJobExecutionForEachJob(J[] jobs) {
        List<J> jobTypes = Arrays.asList(jobs);
        return jobTypes.stream()
                .map(jobType -> this.jobExplorer.getLastJobInstance(jobType.getJobName()))
                .filter(Objects::nonNull)
                .map(
                        instance ->
                                this.jobSummaryMapper.toJobSummary(
                                        this.jobExplorer.getLastJobExecution(instance)))
                .toList();
    }

    private JobExecution executeJob(Job job, List<JobExecutionParameter> jobExecutionParameters) {
        try {
            JobParametersBuilder jobParametersBuilder = new JobParametersBuilder();
            jobExecutionParameters.add(
                    new JobExecutionParameter(JOB_RUN_ID, System.currentTimeMillis()));
            jobExecutionParameters.stream()
                    .forEach(
                            jb ->
                                    jobParametersBuilder.addJobParameter(
                                            jb.getParamName(),
                                            jb.getParamValue(),
                                            (Class) jb.getParamValue().getClass()));
            return asyncJobLauncher.run(job, jobParametersBuilder.toJobParameters());
        } catch (Exception e) {
            throw new JobRuntimeException(e.getMessage(), AlertLevel.CRITICAL);
        }
    }

    private void checkAndStopRunningJobs(JobRequest<J> jobRequest) {
        Set<JobExecution> jobExecutions =
                this.jobExplorer.findRunningJobExecutions(jobRequest.getJob().getJobName());

        if (!CollectionUtils.isEmpty(jobExecutions)) {
            boolean forceExecution = batchConfigurationProperties.isForce();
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
                this.jobOperator.stop(jobExecution.getId());
            }
            this.jobOperator.abandon(jobExecution.getId());
        } catch (NoSuchJobExecutionException noSuchJobExecutionException) {
            throw new UnrecognizedJobException(NOT_SUCH_JOB_ERROR_MESSAGE, AlertLevel.CRITICAL);
        } catch (JobExecutionNotRunningException jobExecutionNotRunningException) {
            throw new JobRuntimeException(
                    MessageFormat.format(
                            JOB_CANNOT_BE_STOPPED, jobExecution.getJobInstance().getJobName()),
                    AlertLevel.CRITICAL);
        } catch (JobExecutionAlreadyRunningException e) {
            throw new RuntimeException(e);
        }
    }

    private Job checkJobExists(JobRequest<J> jobRequest) {
        Job job = applicationContext.getBean(jobRequest.getJob().getJobName(), Job.class);
        if (Objects.isNull(job)) {
            throw new UnrecognizedJobException(NOT_SUCH_JOB_ERROR_MESSAGE, AlertLevel.CRITICAL);
        }
        return job;
    }

    private Class<J> getJobTypeClass() {
        return ((Class<J>)
                ((ParameterizedType) getClass().getGenericSuperclass())
                        .getActualTypeArguments()[0]);
    }
}
