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
