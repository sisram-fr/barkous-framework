package com.sqidram.barkousframework.batch.exception;

import com.sqidram.barkousframework.kernel.error.AlertLevel;
import com.sqidram.barkousframework.kernel.error.InfrastructureException;

/** No job has this name, or no name was given. */
public class UnrecognizedJobException extends InfrastructureException {

    public static final String NOT_SUCH_JOB_ERROR_MESSAGE = "No such job";
    public static final String NOT_JOB_NAME_ERROR_MESSAGE = "No job name provided";

    public UnrecognizedJobException(String technicalErrorMessage, AlertLevel alertLevel) {
        super(technicalErrorMessage, alertLevel);
    }
}
