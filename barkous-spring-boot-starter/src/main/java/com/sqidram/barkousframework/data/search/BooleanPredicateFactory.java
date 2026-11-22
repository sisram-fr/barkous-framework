package com.sqidram.barkousframework.data.search;

import com.sqidram.barkousframework.kernel.search.ComparisonOperator;
import com.sqidram.barkousframework.kernel.search.SearchCriterion;

/** Search on a boolean field: {@code eq} with {@code true} or {@code false}. */
class BooleanPredicateFactory implements PredicateFactory {

    @Override
    public FieldPredicate build(SearchCriterion criterion, Class<?> fieldType) {
        if (criterion.operator() != ComparisonOperator.EQUALS) {
            throw new UnsupportedOperationException("Unsupported operation for Boolean");
        }
        String text = criterion.value().toString();
        if (!text.equalsIgnoreCase("true") && !text.equalsIgnoreCase("false")) {
            throw new IllegalArgumentException("Not a boolean: " + text);
        }
        Boolean value = Boolean.valueOf(text);
        return (field, cb) -> cb.equal(field, value);
    }
}
