// Copyright (c) 2025-2026 sqidram. Licensed under the Apache License, Version 2.0 (see LICENSE).
package com.sqidram.barkousframework.kernel.search;

import java.util.Arrays;
import java.util.List;
import org.jmolecules.ddd.annotation.ValueObject;

/**
 * What a {@link SearchBackend} can run. Storage technologies do not all have the same power: a
 * key-value store may only find exact values, a wide-column store may not combine conditions with
 * OR.
 *
 * <p>A {@link Searcher} uses it twice. At startup, an operator listed on a {@code @Queryable} field
 * that the backend cannot run stops the application. At query time, a query that needs something
 * the backend cannot do is refused with a 400.
 *
 * @param operators comparison operators the backend can run
 * @param or whether conditions can be joined with OR
 * @param not whether conditions can be negated
 * @param sort whether results can be sorted
 * @param distinctValues whether the backend can list distinct values (autocomplete)
 * @param total whether the backend can count the results and jump to a page number; when it cannot,
 *     results are read with a cursor ({@link Searcher#scroll})
 */
@ValueObject
public record SearchCapabilities(
        List<ComparisonOperator> operators,
        boolean or,
        boolean not,
        boolean sort,
        boolean distinctValues,
        boolean total) {

    public SearchCapabilities {
        operators = List.copyOf(operators);
    }

    /** Everything: every operator, OR, NOT, sorting, autocomplete and pages with a total. */
    public static SearchCapabilities all() {
        return new SearchCapabilities(
                Arrays.asList(ComparisonOperator.values()), true, true, true, true, true);
    }

    /**
     * @throws InvalidSearchQueryException when the query needs something the backend cannot do
     */
    void check(SearchQuery query) {
        for (SearchCondition condition : query.conditions()) {
            if (!operators.contains(condition.operator())) {
                throw new InvalidSearchQueryException(
                        "This operator is not allowed on this attribute",
                        condition.field().name(),
                        condition.operator().getLabel());
            }
            if (condition.negated() && !not) {
                throw new InvalidSearchQueryException(
                        "This storage cannot negate a condition",
                        condition.field().name(),
                        condition.logic().getLabel());
            }
        }
        boolean usesOr =
                query.conditions().stream().skip(1).anyMatch(SearchCondition::joinedWithOr);
        if (usesOr && !or) {
            throw new InvalidSearchQueryException("This storage cannot join conditions with or");
        }
        if (!query.sort().isEmpty() && !sort) {
            throw new InvalidSearchQueryException("This storage cannot sort the results");
        }
    }
}
