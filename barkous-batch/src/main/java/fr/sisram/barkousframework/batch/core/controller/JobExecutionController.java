package fr.sisram.barkousframework.batch.core.controller;

import fr.sisram.barkousframework.batch.core.model.*;
import fr.sisram.barkousframework.batch.core.model.job.JobRequest;
import fr.sisram.barkousframework.batch.core.model.job.JobSummary;
import fr.sisram.barkousframework.batch.core.service.BatchService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.batch.core.*;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestBody;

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
                        "Job name "
                                + jobExecution.getJobInstance().getJobName()
                                + "id "
                                + jobExecution.getJobInstance());
    }

    public ResponseEntity<String> stopJob(@RequestBody JobRequest<J> jobRequest) {
        this.jobService.stopJob(jobRequest);
        return ResponseEntity.accepted()
                .body("Job name " + jobRequest.getJob().getJobName() + "stop execution accepted");
    }

    public List<String> getJobNames() {
        return this.jobService.getJobNames();
    }

    public List<JobSummary> getJobStatus(J job, boolean runningOnly) {
        return this.jobService.getJobStatus(job, runningOnly);
    }
}
