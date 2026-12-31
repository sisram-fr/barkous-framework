// Copyright (c) 2025-2026 sqidram. Licensed under the Apache License, Version 2.0 (see LICENSE).
package com.sqidram.barkousframework.batch.controller;

import com.sqidram.barkousframework.batch.model.*;
import com.sqidram.barkousframework.batch.model.job.JobRequest;
import com.sqidram.barkousframework.batch.model.job.JobSummary;
import com.sqidram.barkousframework.batch.service.BatchService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.batch.core.job.JobExecution;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestBody;

/**
 * Base class for a REST controller that starts, stops and follows the jobs of a {@link
 * BatchService}. The subclass adds the mappings and the security.
 *
 * @param <S> batch service type
 * @param <J> the enum of the jobs
 */
@Slf4j
@RequiredArgsConstructor
public abstract class JobExecutionController<S extends BatchService<J>, J extends BatchType<J>> {

    public static final String BATCH_CONTROLLER_URL = "batches";
    public static final String JOBS_CONTROLLER_URL = "jobs";

    protected final S jobService;

    public ResponseEntity<String> executeJob(@RequestBody JobRequest<J> jobRequest) {
        JobExecution jobExecution = this.jobService.executeJob(jobRequest);
        return ResponseEntity.accepted()
                .body(
                        "Job "
                                + jobExecution.getJobInstance().getJobName()
                                + " started, execution "
                                + jobExecution.getId());
    }

    public ResponseEntity<String> stopJob(@RequestBody JobRequest<J> jobRequest) {
        this.jobService.stopJob(jobRequest);
        return ResponseEntity.accepted()
                .body("Job " + jobRequest.getJob().getJobName() + " is stopping");
    }

    public List<String> getJobNames() {
        return this.jobService.getJobNames();
    }

    public List<JobSummary> getJobStatus(J job, boolean runningOnly) {
        return this.jobService.getJobStatus(job, runningOnly);
    }
}
