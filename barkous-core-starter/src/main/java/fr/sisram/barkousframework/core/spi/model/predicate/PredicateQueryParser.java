package fr.sisram.barkousframework.core.spi.model.predicate;

import fr.sisram.barkousframework.core.spi.model.domain.DomainModel;
import fr.sisram.barkousframework.core.spi.model.meta.OperationOperator;
import java.io.Serializable;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import lombok.experimental.UtilityClass;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

@Slf4j
@UtilityClass
public class PredicateQueryParser {
    private static final String FIELD = "\\w+";
    private static final String OPERATOR = "\\w+";
    private static final String VALUE = "[\\w-\\/ -]+";
    private static final String LOGIC = "\\w+";

    public static final Pattern QUERY_PATTERN =
            Pattern.compile(
                    String.format("(%s)(:)(%s)(:)(%s)((:)(%s))*,", FIELD, OPERATOR, VALUE, LOGIC));

    private static final String PREDICATE_CRITERIA_SEPARATOR = ",";

    public <M extends DomainModel<ID>, ID extends Serializable>
            AbstractEntityPredicateBuilder<M, ID> parse(
                    String query, String variableName, Class<? extends M> entityType) {
        log.debug("Parsing predicate query: {}", query);

        AbstractEntityPredicateBuilder builder =
                new AbstractEntityPredicateBuilder<>(variableName, entityType);

        if (StringUtils.isEmpty(query)) {
            return builder;
        }

        Matcher matcher =
                QUERY_PATTERN.matcher(
                        query.endsWith(PREDICATE_CRITERIA_SEPARATOR)
                                ? query
                                : query + PREDICATE_CRITERIA_SEPARATOR);
        while (matcher.find()) {
            String key = matcher.group(1);
            String operator = matcher.group(3);
            String value = matcher.group(5);
            String logic =
                    matcher.group(8) != null ? matcher.group(8) : OperationOperator.AND.getLabel();

            log.debug(
                    "Parsed criteria - key: {}, operator: {}, value: {}, logic: {}",
                    key,
                    operator,
                    value,
                    logic);
            builder.with(key, operator, value, logic);
        }

        return builder;
    }
}
