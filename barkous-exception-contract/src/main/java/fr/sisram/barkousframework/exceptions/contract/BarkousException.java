package fr.sisram.barkousframework.exceptions.contract;

import fr.sisram.barkousframework.exceptions.contract.errorpayload.ErrorMessage;
import java.util.List;

public interface BarkousException {
    List<ErrorMessage> getErrorMessages();
}
