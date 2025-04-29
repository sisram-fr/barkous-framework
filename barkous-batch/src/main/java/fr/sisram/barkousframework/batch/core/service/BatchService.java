package fr.sisram.barkousframework.batch.core.service;

import fr.sisram.barkousframework.batch.core.model.BatchType;
import fr.sisram.barkousframework.batch.core.model.job.JobRequest;
import fr.sisram.barkousframework.batch.core.model.job.JobSummary;
import java.util.List;
import org.springframework.batch.core.JobExecution;

public interface BatchService<J extends BatchType<J>> {

    JobExecution executeJob(JobRequest<J> jobRequest);

    List<String> getJobNames();

    void stopJob(JobRequest<J> jobRequest);

    List<JobSummary> getJobStatus(J job, boolean runningOnly);

    List<JobSummary> getLastJobExecutionForEachJob(J[] jobs);
}
