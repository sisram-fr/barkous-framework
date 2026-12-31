// Copyright (c) 2025-2026 sqidram. Licensed under the Apache License, Version 2.0 (see LICENSE).
package com.sqidram.barkousframework.batch.model.job;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.RequiredArgsConstructor;

/** One parameter given to a job execution. */
@Data
@AllArgsConstructor
@RequiredArgsConstructor
public class JobExecutionParameter {
    private String paramName;
    private Object paramValue;
}
