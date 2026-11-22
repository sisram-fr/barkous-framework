package com.sqidram.barkousframework.data.search;

import com.sqidram.barkousframework.kernel.search.SearchCriterion;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.Path;
import jakarta.persistence.criteria.Predicate;

/**
 * Turns one search criterion into a JPA predicate, for one kind of field type.
 *
 * <p>The operator and the value are checked at once, so a wrong query is refused before any
 * database call. The returned {@link FieldPredicate} builds the predicate later, inside the query.
 */
public interface PredicateFactory {

    /**
     * @throws UnsupportedOperationException when the operator does not apply to the type
     * @throws IllegalArgumentException when the value cannot be converted to the type
     */
    FieldPredicate build(SearchCriterion criterion, Class<?> fieldType);

    /** Builds the predicate on the path of the searched field. */
    @FunctionalInterface
    interface FieldPredicate {
        Predicate toPredicate(Path<?> field, CriteriaBuilder cb);
    }
}
