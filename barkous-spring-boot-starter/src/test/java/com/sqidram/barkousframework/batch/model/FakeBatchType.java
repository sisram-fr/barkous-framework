// Copyright (c) 2025-2026 sqidram. Licensed under the Apache License, Version 2.0 (see LICENSE).
package com.sqidram.barkousframework.batch.model;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum FakeBatchType implements BatchType<FakeBatchType> {
    JOB_IMPORT("import"),
    JOB_EXPORT("export");

    private final String jobName;
}
