package com.sqidram.barkousframework.batch.model.job;

import com.sqidram.barkousframework.batch.model.BatchType;
import java.util.ArrayList;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

/**
 * Asks to start or stop a job, with its parameters.
 *
 * @param <J> the enum of the jobs
 */
@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
public class JobRequest<J extends BatchType<J>> {
    private J job;
    private List<JobExecutionParameter> jobExecutionParameters = new ArrayList<>();
}
