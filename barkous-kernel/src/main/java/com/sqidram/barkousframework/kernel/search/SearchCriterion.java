// Copyright (c) 2025-2026 sqidram. Licensed under the Apache License, Version 2.0 (see LICENSE).
package com.sqidram.barkousframework.kernel.search;

import java.util.Objects;
import org.jmolecules.ddd.annotation.ValueObject;

/**
 * One condition of a search query: {@code field:operator:value[:logic]}.
 *
 * @param field searched attribute
 * @param operator comparison applied to the attribute
 * @param value searched value, converted to the attribute type when the query is executed
 * @param logic how this condition is combined with the previous ones
 */
@ValueObject
public record SearchCriterion(
        String field, ComparisonOperator operator, Object value, LogicalOperator logic) {

    public SearchCriterion {
        Objects.requireNonNull(field, "field");
        Objects.requireNonNull(operator, "operator");
        Objects.requireNonNull(value, "value");
        logic = logic == null ? LogicalOperator.AND : logic;
    }

    public static SearchCriterion and(String field, ComparisonOperator operator, Object value) {
        return new SearchCriterion(field, operator, value, LogicalOperator.AND);
    }

    public static SearchCriterion or(String field, ComparisonOperator operator, Object value) {
        return new SearchCriterion(field, operator, value, LogicalOperator.OR);
    }
}
