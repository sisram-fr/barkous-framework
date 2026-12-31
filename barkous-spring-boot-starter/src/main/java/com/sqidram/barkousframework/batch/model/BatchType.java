// Copyright (c) 2025-2026 sqidram. Licensed under the Apache License, Version 2.0 (see LICENSE).
package com.sqidram.barkousframework.batch.model;

import java.util.Arrays;

/**
 * The jobs of an application. Implement it with an enum, one constant per job; the job name is the
 * name of the Spring Batch {@code Job} bean.
 *
 * @param <T> the enum itself
 */
public interface BatchType<T extends BatchType> {
    String getJobName();

    static BatchType getByJobName(Class<? extends BatchType> enumType, String jobName) {
        return Arrays.stream(enumType.getEnumConstants())
                .filter(e -> e.getJobName().equalsIgnoreCase(jobName))
                .findFirst()
                .orElseThrow();
    }
}
