// Copyright (c) 2025-2026 sqidram. Licensed under the Apache License, Version 2.0 (see LICENSE).
package com.sqidram.barkousframework.kernel.search;

import com.sqidram.barkousframework.kernel.paging.SortOrder;
import java.util.Objects;
import org.jmolecules.ddd.annotation.ValueObject;

/**
 * One checked sort order of a {@link SearchQuery}: the field is sortable.
 *
 * @param field sorted field, with its storage path
 * @param direction ascending or descending
 */
@ValueObject
public record SearchSort(SearchField field, SortOrder.Direction direction) {

    public SearchSort {
        Objects.requireNonNull(field, "field");
        Objects.requireNonNull(direction, "direction");
    }

    public boolean ascending() {
        return direction == SortOrder.Direction.ASC;
    }
}
