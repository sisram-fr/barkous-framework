package com.sqidram.barkousframework.batch.exception;

import com.sqidram.barkousframework.kernel.error.AlertLevel;
import com.sqidram.barkousframework.kernel.error.InfrastructureException;

/** The job is already running and {@code barkous.batch.force} is off. */
public class AlreadyRunningJobException extends InfrastructureException {

    public static final String ALREADY_RUNNING_JOB_EXCEPTION = "The job {0} is already running";

    public AlreadyRunningJobException(String technicalErrorMessage, AlertLevel alertLevel) {
        super(technicalErrorMessage, alertLevel);
    }
}
