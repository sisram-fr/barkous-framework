// Copyright (c) 2025-2026 sqidram. Licensed under the Apache License, Version 2.0 (see LICENSE).
package com.sqidram.barkousframework.batch.model.job;

import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/** The state of one job execution, as shown to clients. */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class JobSummary {
    private Long id;
    private String jobName;
    private String status;
    private LocalDateTime createDate;
    private LocalDateTime lastUpdateDate;
    private LocalDateTime endDate;
}
