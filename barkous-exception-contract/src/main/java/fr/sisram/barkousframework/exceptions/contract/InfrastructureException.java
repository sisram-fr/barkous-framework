package fr.sisram.barkousframework.exceptions.contract;

import fr.sisram.barkousframework.exceptions.contract.errorpayload.AlertLevel;
import fr.sisram.barkousframework.exceptions.contract.errorpayload.ErrorMessage;
import java.util.ArrayList;
import java.util.List;

public class InfrastructureException extends RuntimeException implements BarkousException {
    private static final String TECHNICAL_ERROR_MESSAGE = "Infrastructure Exception";
    private final List<ErrorMessage> infrastructureErrors;

    public InfrastructureException(List<ErrorMessage> infrastructureErrors) {
        super(TECHNICAL_ERROR_MESSAGE);
        this.infrastructureErrors = infrastructureErrors;
    }

    public InfrastructureException(ErrorMessage technicalErrorMessage) {
        super(TECHNICAL_ERROR_MESSAGE);
        this.infrastructureErrors = new ArrayList<>();
        this.infrastructureErrors.add(technicalErrorMessage);
    }

    public InfrastructureException(String technicalErrorMessage, AlertLevel alertLevel) {
        super(TECHNICAL_ERROR_MESSAGE);
        this.infrastructureErrors = new ArrayList<>();
        this.infrastructureErrors.add(new ErrorMessage(technicalErrorMessage, alertLevel));
    }

    @Override
    public List<ErrorMessage> getErrorMessages() {
        return this.infrastructureErrors;
    }
}
