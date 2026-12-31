// Copyright (c) 2025-2026 sqidram. Licensed under the Apache License, Version 2.0 (see LICENSE).
package com.sqidram.barkousframework.kernel.search;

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

    static QueryableAttribute of(SearchField field) {
        return new QueryableAttribute(
                field.name(),
                field.type().getSimpleName(),
                field.operators().stream().map(ComparisonOperator::getLabel).toList(),
                field.sortable());
    }
}
