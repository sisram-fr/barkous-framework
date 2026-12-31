// Copyright (c) 2025-2026 sqidram. Licensed under the Apache License, Version 2.0 (see LICENSE).
package com.sqidram.barkousframework.batch.runner;

import static com.sqidram.barkousframework.batch.exception.UnrecognizedJobException.NOT_JOB_NAME_ERROR_MESSAGE;
import static com.sqidram.barkousframework.batch.exception.UnrecognizedJobException.NOT_SUCH_JOB_ERROR_MESSAGE;

import com.sqidram.barkousframework.batch.BarkousBatchProperties;
import com.sqidram.barkousframework.batch.exception.UnrecognizedJobException;
import com.sqidram.barkousframework.batch.handler.ExitHandler;
import com.sqidram.barkousframework.batch.model.BatchCommandLineArguments;
import com.sqidram.barkousframework.batch.model.BatchType;
import com.sqidram.barkousframework.batch.model.job.JobRequest;
import com.sqidram.barkousframework.batch.service.BatchService;
import com.sqidram.barkousframework.kernel.error.AlertLevel;
import java.util.ArrayList;
import java.util.Arrays;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.env.SimpleCommandLinePropertySource;

/**
 * Runs one job from the command line, then exits the process:
 *
 * <pre>{@code java -jar my-batch.jar --job.name=import-students --force=true}</pre>
 *
 * <p>{@code --force=true} stops the running executions of the job before starting it again.
 *
 * @param <J> the enum of the jobs of the application
 */
@Slf4j
public class BatchCommandLineRunner<J extends Enum<J> & BatchType<J>> implements CommandLineRunner {

    private final BatchService<J> batchService;
    private final ExitHandler exitHandler;
    private final BarkousBatchProperties batchProperties;
    private final Class<J> jobType;

    public BatchCommandLineRunner(
            BatchService<J> batchService,
            ExitHandler exitHandler,
            BarkousBatchProperties batchProperties,
            Class<J> jobType) {
        this.batchService = batchService;
        this.exitHandler = exitHandler;
        this.batchProperties = batchProperties;
        this.jobType = jobType;
    }

    @Override
    public void run(String... args) {
        SimpleCommandLinePropertySource arguments = new SimpleCommandLinePropertySource(args);
        String jobName =
                arguments.getProperty(BatchCommandLineArguments.JOB_NAME.getArgumentName());
        if (jobName == null || jobName.isBlank()) {
            log.error("No job name provided");
            throw new UnrecognizedJobException(NOT_JOB_NAME_ERROR_MESSAGE, AlertLevel.CRITICAL);
        }
        batchProperties.setForce(
                Boolean.parseBoolean(
                        arguments.getProperty(BatchCommandLineArguments.FORCE.getArgumentName())));

        J job = findJob(jobName);
        batchService.executeJob(
                JobRequest.<J>builder().job(job).jobExecutionParameters(new ArrayList<>()).build());
        exitHandler.exit();
    }

    private J findJob(String jobName) {
        return Arrays.stream(jobType.getEnumConstants())
                .filter(job -> job.getJobName().equalsIgnoreCase(jobName))
                .findFirst()
                .orElseThrow(() ->
                        new UnrecognizedJobException(
                                NOT_SUCH_JOB_ERROR_MESSAGE + ": " + jobName, AlertLevel.CRITICAL));
    }
}
