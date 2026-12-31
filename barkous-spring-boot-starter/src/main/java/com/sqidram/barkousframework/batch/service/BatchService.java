// Copyright (c) 2025-2026 sqidram. Licensed under the Apache License, Version 2.0 (see LICENSE).
package com.sqidram.barkousframework.batch.service;

import com.sqidram.barkousframework.batch.model.BatchType;
import com.sqidram.barkousframework.batch.model.job.JobRequest;
import com.sqidram.barkousframework.batch.model.job.JobSummary;
import java.util.List;
import org.springframework.batch.core.job.JobExecution;

/**
 * Starts, stops and follows the jobs of an application.
 *
 * @param <J> the enum of the jobs
 */
public interface BatchService<J extends BatchType<J>> {

    JobExecution executeJob(JobRequest<J> jobRequest);

    List<String> getJobNames();

    void stopJob(JobRequest<J> jobRequest);

    List<JobSummary> getJobStatus(J job, boolean runningOnly);

    List<JobSummary> getLastJobExecutionForEachJob(J[] jobs);
}
