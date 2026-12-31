// Copyright (c) 2025-2026 sqidram. Licensed under the Apache License, Version 2.0 (see LICENSE).
package com.sqidram.barkousframework.batch.controller;

import static com.sqidram.barkousframework.batch.controller.JobExecutionController.BATCH_CONTROLLER_URL;

import com.sqidram.barkousframework.batch.model.FakeBatchType;
import com.sqidram.barkousframework.batch.service.FakeBatchService;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(BATCH_CONTROLLER_URL)
public class FakeJobExecutionController
        extends JobExecutionController<FakeBatchService, FakeBatchType> {

    public FakeJobExecutionController(FakeBatchService jobService) {
        super(jobService);
    }

    @Override
    @GetMapping(JOBS_CONTROLLER_URL)
    public List<String> getJobNames() {
        return super.getJobNames();
    }
}
