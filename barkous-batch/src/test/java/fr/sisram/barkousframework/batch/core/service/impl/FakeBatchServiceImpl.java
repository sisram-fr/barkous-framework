package fr.sisram.barkousframework.batch.core.service.impl;

import fr.sisram.barkousframework.batch.core.configuration.BatchConfigurationProperties;
import fr.sisram.barkousframework.batch.core.mapper.JobSummaryMapper;
import fr.sisram.barkousframework.batch.core.model.FakeBatchType;
import fr.sisram.barkousframework.batch.core.service.FakeBatchService;
import org.springframework.batch.core.explore.JobExplorer;
import org.springframework.batch.core.launch.JobLauncher;
import org.springframework.batch.core.launch.JobOperator;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Service;

@Service
public class FakeBatchServiceImpl extends BaseBatchServiceImpl<FakeBatchType>
        implements FakeBatchService {
    public FakeBatchServiceImpl(
            ApplicationContext applicationContext,
            JobLauncher asyncJobLauncher,
            JobExplorer jobExplorer,
            JobOperator jobOperator,
            BatchConfigurationProperties batchConfigurationProperties,
            JobSummaryMapper jobSummaryMapper) {
        super(
                applicationContext,
                asyncJobLauncher,
                jobExplorer,
                jobOperator,
                batchConfigurationProperties,
                jobSummaryMapper);
    }
}
