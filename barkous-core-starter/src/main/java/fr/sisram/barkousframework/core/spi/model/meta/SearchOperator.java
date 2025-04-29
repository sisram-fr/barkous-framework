package fr.sisram.barkousframework.core.spi.model.meta;

import fr.sisram.barkousframework.exceptions.contract.InfrastructureException;
import fr.sisram.barkousframework.exceptions.contract.errorpayload.AlertLevel;
import java.util.Arrays;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;

@Getter
@RequiredArgsConstructor
public enum SearchOperator {
    GREATER_EQUALS_THEN_OPERATOR("gte"),
    GREATER_THAN_OPERATOR("gt"),
    LESS_EQUALS_THEN_OPERATOR("lte"),
    LESS_THAN_OPERATOR("lt"),
    EQUALS_OPERATOR("eq"),
    LIKE_OPERATOR("like"),
    CONTAINS_OPERATOR("contains"),
    START_WITH_OPERATOR("startWith"),
    END_WITH_OPERATOR("endWith");
    private final String label;

    public static SearchOperator getOperator(String operatorLabel) {
        return Arrays.stream(values())
                .filter(value -> StringUtils.equalsIgnoreCase(value.getLabel(), operatorLabel))
                .findFirst()
                .orElseThrow(
                        () ->
                                new InfrastructureException(
                                        "Unrecognized Operator", AlertLevel.ERROR));
    }
}
