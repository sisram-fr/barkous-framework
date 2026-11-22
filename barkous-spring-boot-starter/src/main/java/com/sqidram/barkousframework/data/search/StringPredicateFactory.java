package com.sqidram.barkousframework.data.search;

import com.sqidram.barkousframework.kernel.search.SearchCriterion;
import jakarta.persistence.criteria.Expression;
import java.util.Locale;

/**
 * Search on a text field: {@code eq}, {@code like}, {@code contains}, {@code startWith} and {@code
 * endWith}.
 *
 * <p>{@code contains}, {@code startWith} and {@code endWith} ignore case and take the value as it
 * is: {@code %} and {@code _} are not wildcards there. {@code eq} is exact. {@code like} is case
 * sensitive and keeps the wildcards of the value.
 */
class StringPredicateFactory implements PredicateFactory {

    private static final char ESCAPE = '\\';

    @Override
    @SuppressWarnings("unchecked")
    public FieldPredicate build(SearchCriterion criterion, Class<?> fieldType) {
        String value = criterion.value().toString();
        String lower = escape(value.toLowerCase(Locale.ROOT));
        return switch (criterion.operator()) {
            case CONTAINS ->
                    (field, cb) ->
                            cb.like(
                                    cb.lower((Expression<String>) field),
                                    "%" + lower + "%",
                                    ESCAPE);
            case STARTS_WITH ->
                    (field, cb) ->
                            cb.like(cb.lower((Expression<String>) field), lower + "%", ESCAPE);
            case ENDS_WITH ->
                    (field, cb) ->
                            cb.like(cb.lower((Expression<String>) field), "%" + lower, ESCAPE);
            case LIKE -> (field, cb) -> cb.like((Expression<String>) field, "%" + value + "%");
            case EQUALS -> (field, cb) -> cb.equal(field, value);
            default -> throw new UnsupportedOperationException("Unsupported operation for String");
        };
    }

    private static String escape(String value) {
        return value.replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_");
    }
}
