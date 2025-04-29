package fr.sisram.barkousframework.rest.client.core.exceptions;

import fr.sisram.barkousframework.exceptions.contract.InfrastructureException;
import fr.sisram.barkousframework.exceptions.contract.errorpayload.AlertLevel;
import fr.sisram.barkousframework.exceptions.contract.errorpayload.ErrorMessage;
import java.util.List;

public class BarkousRestClientException extends InfrastructureException {
    private final int code;

    public BarkousRestClientException(List<ErrorMessage> infrastructureErrors, int code) {
        super(infrastructureErrors);
        this.code = code;
    }

    public BarkousRestClientException(ErrorMessage technicalErrorMessage, int code) {
        super(technicalErrorMessage);
        this.code = code;
    }

    public BarkousRestClientException(
            String technicalErrorMessage, AlertLevel alertLevel, int code) {
        super(technicalErrorMessage, alertLevel);
        this.code = code;
    }
}
