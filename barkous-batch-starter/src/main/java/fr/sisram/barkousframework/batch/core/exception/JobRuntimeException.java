package fr.sisram.barkousframework.batch.core.exception;

import fr.sisram.barkousframework.exceptions.contract.InfrastructureException;
import fr.sisram.barkousframework.exceptions.contract.errorpayload.AlertLevel;

public class JobRuntimeException extends InfrastructureException {
    public static String JOB_IS_NOT_RUNNING = "The job %s is not running";
    public static String JOB_CANNOT_BE_STOPPED = "The job %s cannot be stopped";

    public JobRuntimeException(String technicalErrorMessage, AlertLevel alertLevel) {
        super(technicalErrorMessage, alertLevel);
    }
}
