package fr.sisram.barkousframework.batch.core.exception;

import fr.sisram.barkousframework.exceptions.contract.InfrastructureException;
import fr.sisram.barkousframework.exceptions.contract.errorpayload.AlertLevel;

public class UnrecognizedJobException extends InfrastructureException {

    public static String NOT_SUCH_JOB_ERROR_MESSAGE = "No such job";
    public static String NOT_JOB_NAME_ERROR_MESSAGE = "No job name provided";

    public UnrecognizedJobException(String technicalErrorMessage, AlertLevel alertLevel) {
        super(technicalErrorMessage, alertLevel);
    }
}
