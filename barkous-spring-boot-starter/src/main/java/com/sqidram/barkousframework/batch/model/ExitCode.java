// Copyright (c) 2025-2026 sqidram. Licensed under the Apache License, Version 2.0 (see LICENSE).
package com.sqidram.barkousframework.batch.model;

import lombok.AllArgsConstructor;
import lombok.Getter;

/** Process exit codes of a batch, by kind of error. */
@Getter
@AllArgsConstructor
public enum ExitCode {
    NO_ERROR(10),
    INFRASTRUCTURE_ERROR(20),
    DOMAIN_ERROR(30),
    UNHANDLED_ERROR(40);
    private int code;
}
