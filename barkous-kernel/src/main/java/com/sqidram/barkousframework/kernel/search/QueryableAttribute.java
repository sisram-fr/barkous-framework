package com.sqidram.barkousframework.kernel.search;

import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.List;
import org.jmolecules.ddd.annotation.ValueObject;

/**
 * An attribute clients may use in search queries, as listed by the {@code queryable-attributes}
 * endpoint.
 *
 * @param name attribute name
 * @param type simple name of the attribute type
 * @param operators labels of the allowed operators
 * @param sortable whether clients may sort on it
 */
@ValueObject
public record QueryableAttribute(
        String name, String type, List<String> operators, boolean sortable) {

    public QueryableAttribute {
        operators = List.copyOf(operators);
    }

    static QueryableAttribute of(Field field) {
        Queryable queryable = field.getAnnotation(Queryable.class);
        ComparisonOperator[] allowed =
                queryable.operators().length > 0
                        ? queryable.operators()
                        : supportedOperators(field.getType());
        return new QueryableAttribute(
                field.getName(),
                field.getType().getSimpleName(),
                Arrays.stream(allowed).map(ComparisonOperator::getLabel).toList(),
                queryable.sortable());
    }

    private static ComparisonOperator[] supportedOperators(Class<?> type) {
        if (String.class.equals(type)) {
            return new ComparisonOperator[] {
                ComparisonOperator.EQUALS,
                ComparisonOperator.LIKE,
                ComparisonOperator.CONTAINS,
                ComparisonOperator.STARTS_WITH,
                ComparisonOperator.ENDS_WITH
            };
        }
        if (Number.class.isAssignableFrom(type) || (type.isPrimitive() && type != boolean.class)) {
            return new ComparisonOperator[] {
                ComparisonOperator.EQUALS,
                ComparisonOperator.GREATER_THAN,
                ComparisonOperator.GREATER_OR_EQUAL,
                ComparisonOperator.LESS_THAN,
                ComparisonOperator.LESS_OR_EQUAL
            };
        }
        return new ComparisonOperator[] {ComparisonOperator.EQUALS};
    }
}
