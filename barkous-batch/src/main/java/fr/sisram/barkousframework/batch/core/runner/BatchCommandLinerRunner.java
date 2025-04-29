package fr.sisram.barkousframework.batch.core.runner;

import static fr.sisram.barkousframework.batch.core.exception.UnrecognizedJobException.NOT_JOB_NAME_ERROR_MESSAGE;

import fr.sisram.barkousframework.batch.core.configuration.BatchConfigurationProperties;
import fr.sisram.barkousframework.batch.core.exception.UnrecognizedJobException;
import fr.sisram.barkousframework.batch.core.handler.ExitHandler;
import fr.sisram.barkousframework.batch.core.model.BatchCommandLineArguments;
import fr.sisram.barkousframework.batch.core.model.BatchType;
import fr.sisram.barkousframework.batch.core.service.BatchService;
import fr.sisram.barkousframework.exceptions.contract.errorpayload.AlertLevel;
import java.lang.reflect.ParameterizedType;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.env.SimpleCommandLinePropertySource;

@Slf4j
@RequiredArgsConstructor
public class BatchCommandLinerRunner<J extends BatchType<J>> implements CommandLineRunner {
    private final BatchService<J> batchService;
    private final ExitHandler exitHandler;
    private final BatchConfigurationProperties batchConfigurationProperties;

    @Override
    public void run(String... args) {
        this.execute(args);
    }

    private void execute(String[] args) {
        SimpleCommandLinePropertySource simpleCommandLinePropertySource =
                new SimpleCommandLinePropertySource(args);
        String jobName =
                simpleCommandLinePropertySource.getProperty(
                        BatchCommandLineArguments.JOB_NAME.getArgumentName());
        boolean force =
                Boolean.parseBoolean(
                        simpleCommandLinePropertySource.getProperty(
                                BatchCommandLineArguments.FORCE.getArgumentName()));
        this.batchConfigurationProperties.setForce(force);
        this.checkJobNameArgs(jobName);
        //  JobRequest<J> jobRequest =
        //        (JobRequest)
        //              JobRequest.builder()
        //                      .job(BatchType.getByJobName(getJobTypeClass(), jobName))
        //                      .build();

        // this.batchService.executeJob(jobRequest);
        exitHandler.exit();
    }

    private void checkJobNameArgs(String jobName) {
        if (StringUtils.isEmpty(jobName)) {
            log.error("No job name provided");
            throw new UnrecognizedJobException(NOT_JOB_NAME_ERROR_MESSAGE, AlertLevel.CRITICAL);
        }
    }

    private Class getJobTypeClass() {
        return ((Class)
                ((ParameterizedType) getClass().getGenericSuperclass())
                        .getActualTypeArguments()[1]);
    }
}
