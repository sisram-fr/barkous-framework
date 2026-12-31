// Copyright (c) 2025-2026 sqidram. Licensed under the Apache License, Version 2.0 (see LICENSE).
package com.sqidram.barkousframework.kernel.search;

import java.util.Objects;
import org.jmolecules.ddd.annotation.ValueObject;

/**
 * One checked condition of a {@link SearchQuery}: the field is allowed, the operator is allowed on
 * it, and the value has the field type.
 *
 * @param field searched field, with its storage path
 * @param operator comparison applied to the field
 * @param value searched value, of the field type
 * @param logic how this condition is combined with the previous ones
 */
@ValueObject
public record SearchCondition(
        SearchField field, ComparisonOperator operator, Object value, LogicalOperator logic) {

    public SearchCondition {
        Objects.requireNonNull(field, "field");
        Objects.requireNonNull(operator, "operator");
        Objects.requireNonNull(value, "value");
        Objects.requireNonNull(logic, "logic");
    }

    /** Whether the condition is negated ({@code andNot}, {@code orNot}). */
    public boolean negated() {
        return logic == LogicalOperator.AND_NOT || logic == LogicalOperator.OR_NOT;
    }

    /** Whether the condition is joined to the previous ones with OR ({@code or}, {@code orNot}). */
    public boolean joinedWithOr() {
        return logic == LogicalOperator.OR || logic == LogicalOperator.OR_NOT;
    }
}
