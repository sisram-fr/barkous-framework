package fr.sisram.barkousframework.exceptions.contract;

import fr.sisram.barkousframework.exceptions.contract.errorpayload.AlertLevel;
import fr.sisram.barkousframework.exceptions.contract.errorpayload.ErrorMessage;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class DomainException extends Exception implements BarkousException, Serializable {

    private static final String BUSINESS_ERROR_MESSAGE = "Domain Error Exception";
    private final List<ErrorMessage> domainErrors;

    public DomainException(List<ErrorMessage> domainErrors) {
        super(BUSINESS_ERROR_MESSAGE);
        this.domainErrors = domainErrors;
    }

    public DomainException(ErrorMessage domainErrors) {
        super(BUSINESS_ERROR_MESSAGE);
        this.domainErrors = new ArrayList<>();
        this.domainErrors.add(domainErrors);
    }

    public DomainException(String businessErrorMessage, AlertLevel alertLevel) {
        super(BUSINESS_ERROR_MESSAGE);
        this.domainErrors = new ArrayList<>();
        this.domainErrors.add(new ErrorMessage(businessErrorMessage, alertLevel));
    }

    @Override
    public List<ErrorMessage> getErrorMessages() {
        return this.domainErrors;
    }
}
