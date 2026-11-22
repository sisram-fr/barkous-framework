package com.sqidram.barkousframework.data.search;

import com.sqidram.barkousframework.kernel.search.ComparisonOperator;
import com.sqidram.barkousframework.kernel.search.SearchCriterion;

/** Search on an enum field: {@code eq} with the name of a constant. */
class EnumPredicateFactory implements PredicateFactory {

    @Override
    @SuppressWarnings({"unchecked", "rawtypes"})
    public FieldPredicate build(SearchCriterion criterion, Class<?> fieldType) {
        if (criterion.operator() != ComparisonOperator.EQUALS) {
            throw new UnsupportedOperationException("Unsupported operation for Enum");
        }
        Enum<?> value =
                Enum.valueOf((Class<? extends Enum>) fieldType, criterion.value().toString());
        return (field, cb) -> cb.equal(field, value);
    }
}
