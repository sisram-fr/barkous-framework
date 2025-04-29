package fr.sisram.barkousframework.batch.core.exception;

import fr.sisram.barkousframework.exceptions.contract.InfrastructureException;
import fr.sisram.barkousframework.exceptions.contract.errorpayload.AlertLevel;

public class AlreadyRunningJobException extends InfrastructureException {

    public static String ALREADY_RUNNING_JOB_EXCEPTION = "The job %s is already running";

    public AlreadyRunningJobException(String technicalErrorMessage, AlertLevel alertLevel) {
        super(technicalErrorMessage, alertLevel);
    }
}
