// Copyright (c) 2025-2026 sqidram. Licensed under the Apache License, Version 2.0 (see LICENSE).
package com.sqidram.barkousframework.batch.service;

import com.sqidram.barkousframework.batch.BarkousBatchProperties;
import com.sqidram.barkousframework.batch.mapper.JobSummaryMapper;
import com.sqidram.barkousframework.batch.model.FakeBatchType;
import org.springframework.batch.core.launch.JobOperator;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Service;

@Service
public class FakeBatchServiceImpl extends AbstractBatchService<FakeBatchType>
        implements FakeBatchService {
    public FakeBatchServiceImpl(
            ApplicationContext applicationContext,
            JobOperator asyncJobOperator,
            JobRepository jobRepository,
            BarkousBatchProperties batchProperties,
            JobSummaryMapper jobSummaryMapper) {
        super(
                applicationContext,
                asyncJobOperator,
                jobRepository,
                batchProperties,
                jobSummaryMapper);
    }
}
