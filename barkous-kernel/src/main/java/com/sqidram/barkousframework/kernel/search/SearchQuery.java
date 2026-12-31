// Copyright (c) 2025-2026 sqidram. Licensed under the Apache License, Version 2.0 (see LICENSE).
package com.sqidram.barkousframework.kernel.search;

import java.util.List;
import org.jmolecules.ddd.annotation.ValueObject;

/**
 * A search query checked by a {@link SearchSchema}, ready for any {@link SearchBackend}.
 *
 * <p>It does not depend on a storage technology: each backend translates it to its own language
 * (JPA Criteria, MongoDB Criteria, Cypher...). The conditions are combined from left to right with
 * their logic: {@code a, b:or, c} means {@code (a OR b) AND c}. The logic of the first condition is
 * ignored, except {@code not}.
 *
 * @param conditions checked conditions, empty for no filter
 * @param sort checked sort orders, applied in this order
 */
@ValueObject
public record SearchQuery(List<SearchCondition> conditions, List<SearchSort> sort) {

    public SearchQuery {
        conditions = List.copyOf(conditions);
        sort = List.copyOf(sort);
    }

    /** Whether the query has at least one condition. */
    public boolean filtered() {
        return !conditions.isEmpty();
    }
}
