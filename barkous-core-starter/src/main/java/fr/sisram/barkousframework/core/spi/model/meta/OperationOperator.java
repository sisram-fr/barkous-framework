package fr.sisram.barkousframework.core.spi.model.meta;

import fr.sisram.barkousframework.exceptions.contract.InfrastructureException;
import fr.sisram.barkousframework.exceptions.contract.errorpayload.AlertLevel;
import java.util.Arrays;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;

@Getter
@RequiredArgsConstructor
public enum OperationOperator {
    AND("and"),
    AND_NOT("andNot"),
    OR("or"),
    OR_NOT("orNot");

    private final String label;

    public static OperationOperator getOperator(String operatorLabel) {
        return Arrays.stream(values())
                .filter(value -> StringUtils.equalsIgnoreCase(value.getLabel(), operatorLabel))
                .findFirst()
                .orElseThrow(
                        () ->
                                new InfrastructureException(
                                        "Unrecognized Operator", AlertLevel.ERROR));
    }
}
