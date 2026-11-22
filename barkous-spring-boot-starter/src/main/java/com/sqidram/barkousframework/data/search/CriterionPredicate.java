package com.sqidram.barkousframework.data.search;

import com.sqidram.barkousframework.data.search.PredicateFactory.FieldPredicate;
import com.sqidram.barkousframework.kernel.search.InvalidSearchQueryException;
import com.sqidram.barkousframework.kernel.search.QueryableFields;
import com.sqidram.barkousframework.kernel.search.SearchCriterion;
import java.lang.reflect.Field;

/** One criterion, checked against the {@code @Queryable} whitelist and the field type. */
final class CriterionPredicate {

    private CriterionPredicate() {}

    /**
     * @throws InvalidSearchQueryException when the field is not {@code @Queryable}, when the
     *     operator is not allowed or not supported for its type, or when the value cannot be
     *     converted to the field type
     */
    static FieldPredicate of(SearchCriterion criterion, Class<?> entityType) {
        Field field = QueryableFields.require(entityType, criterion.field(), criterion.operator());
        try {
            return PredicateFactories.forType(field.getType()).build(criterion, field.getType());
        } catch (UnsupportedOperationException ex) {
            throw new InvalidSearchQueryException(
                    "This operator is not supported for this attribute",
                    criterion.field(),
                    criterion.operator().getLabel());
        } catch (IllegalArgumentException ex) {
            // also NumberFormatException and unknown enum constants
            throw new InvalidSearchQueryException(
                    "The value does not match the attribute type",
                    criterion.field(),
                    String.valueOf(criterion.value()));
        }
    }
}
