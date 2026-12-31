// Copyright (c) 2025-2026 sqidram. Licensed under the Apache License, Version 2.0 (see LICENSE).
package com.sqidram.barkousframework.batch.exception;

import com.sqidram.barkousframework.kernel.error.AlertLevel;
import com.sqidram.barkousframework.kernel.error.InfrastructureException;

/** A job could not be started or stopped. */
public class JobRuntimeException extends InfrastructureException {
    public static final String JOB_IS_NOT_RUNNING = "The job {0} is not running";
    public static final String JOB_CANNOT_BE_STOPPED = "The job {0} cannot be stopped";

    public JobRuntimeException(String technicalErrorMessage, AlertLevel alertLevel) {
        super(technicalErrorMessage, alertLevel);
    }
}
