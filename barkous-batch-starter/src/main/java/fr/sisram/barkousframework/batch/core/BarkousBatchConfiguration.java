package fr.sisram.barkousframework.batch.core;

import fr.sisram.barkousframework.batch.core.model.ExitCode;
import fr.sisram.barkousframework.exceptions.contract.DomainException;
import fr.sisram.barkousframework.exceptions.contract.InfrastructureException;
import org.springframework.batch.core.launch.JobLauncher;
import org.springframework.batch.core.launch.support.TaskExecutorJobLauncher;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.boot.ExitCodeExceptionMapper;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.core.task.SimpleAsyncTaskExecutor;

@Configuration
public class BarkousBatchConfiguration {
    @Bean
    @Order(Ordered.HIGHEST_PRECEDENCE)
    public JobLauncher asyncJobLauncher(JobRepository jobRepository) throws Exception {
        TaskExecutorJobLauncher jobLauncher = new TaskExecutorJobLauncher();
        jobLauncher.setTaskExecutor(new SimpleAsyncTaskExecutor());
        jobLauncher.setJobRepository(jobRepository);
        jobLauncher.afterPropertiesSet();
        return jobLauncher;
    }

    @Bean
    ExitCodeExceptionMapper exitCodeExceptionMapper() {
        return exception -> {
            if (exception.getCause() instanceof InfrastructureException) {
                return ExitCode.INFRASTRUCTURE_ERROR.getCode();
            } else if (exception.getCause() instanceof DomainException) {
                return ExitCode.DOMAIN_ERROR.getCode();
            }
            return ExitCode.UNHANDLED_ERROR.getCode();
        };
    }
}
