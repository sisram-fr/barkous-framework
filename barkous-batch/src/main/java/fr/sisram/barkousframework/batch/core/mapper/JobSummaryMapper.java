package fr.sisram.barkousframework.batch.core.mapper;

import fr.sisram.barkousframework.batch.core.model.job.JobSummary;
import java.util.List;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.springframework.batch.core.JobExecution;

@Mapper(componentModel = "spring")
public interface JobSummaryMapper {

    @Mapping(source = "jobExecution.id", target = "id")
    @Mapping(source = "jobExecution.jobInstance.jobName", target = "jobName")
    @Mapping(source = "jobExecution.status", target = "status")
    @Mapping(source = "jobExecution.createTime", target = "createDate")
    @Mapping(source = "jobExecution.lastUpdated", target = "lastUpdateDate")
    @Mapping(source = "jobExecution.endTime", target = "endDate")
    JobSummary toJobSummary(JobExecution jobExecution);

    List<JobSummary> toJobSummary(List<JobExecution> jobExecutions);
}
