// Copyright (c) 2025-2026 sqidram. Licensed under the Apache License, Version 2.0 (see LICENSE).
package com.sqidram.barkousframework.data.search;

import com.sqidram.barkousframework.kernel.search.ComparisonOperator;
import com.sqidram.barkousframework.kernel.search.InvalidSearchQueryException;
import com.sqidram.barkousframework.kernel.search.LogicalOperator;
import com.sqidram.barkousframework.kernel.search.SearchCriterion;
import com.sqidram.barkousframework.kernel.search.SearchSchema;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import org.springframework.data.jpa.domain.Specification;

/**
 * Builds a Spring Data {@link Specification} in code, from criteria on the {@code @Queryable}
 * fields of a class. The criteria are combined from left to right, with the logic of each one:
 * {@code a, b:or, c} means {@code (a OR b) AND c}.
 *
 * <pre>{@code
 * Specification<User> spec = new SearchPredicateBuilder<>(User.class)
 *         .and("age", "gte", 18)
 *         .or("status", "eq", "ADMIN")
 *         .build();
 * repository.findAll(spec, pageable);
 * }</pre>
 *
 * @param <M> type whose {@code @Queryable} fields are searched; their paths are read on the entity
 */
public class SearchPredicateBuilder<M> {

    private final SearchSchema schema;
    private final List<SearchCriterion> criteria = new ArrayList<>();

    public SearchPredicateBuilder(Class<M> type) {
        this.schema = SearchSchema.of(type);
    }

    public SearchPredicateBuilder<M> with(Collection<SearchCriterion> more) {
        criteria.addAll(more);
        return this;
    }

    public SearchPredicateBuilder<M> and(String field, String operator, Object value) {
        return add(field, operator, value, LogicalOperator.AND);
    }

    public SearchPredicateBuilder<M> or(String field, String operator, Object value) {
        return add(field, operator, value, LogicalOperator.OR);
    }

    public SearchPredicateBuilder<M> andNot(String field, String operator, Object value) {
        return add(field, operator, value, LogicalOperator.AND_NOT);
    }

    public List<SearchCriterion> getCriteria() {
        return List.copyOf(criteria);
    }

    /**
     * Checks every criterion now and returns the specification.
     *
     * @throws InvalidSearchQueryException when there is no criterion or one of them is invalid
     */
    public Specification<M> build() {
        if (criteria.isEmpty()) {
            throw new InvalidSearchQueryException("The search query is empty");
        }
        return SearchSpecification.of(schema.conditions(criteria));
    }

    private SearchPredicateBuilder<M> add(
            String field, String operator, Object value, LogicalOperator logic) {
        criteria.add(
                new SearchCriterion(field, ComparisonOperator.fromLabel(operator), value, logic));
        return this;
    }
}
