// Copyright (c) 2025-2026 sqidram. Licensed under the Apache License, Version 2.0 (see LICENSE).
package com.sqidram.barkousframework.kernel.paging;

import java.util.List;
import org.jmolecules.ddd.annotation.ValueObject;

/**
 * The page a client asks for.
 *
 * @param number zero-based page number
 * @param size number of elements per page
 * @param sort sort orders, applied in this order
 */
@ValueObject
public record PageQuery(int number, int size, List<SortOrder> sort) {

    public static final int DEFAULT_SIZE = 20;

    public PageQuery {
        if (number < 0) {
            throw new IllegalArgumentException("The page number must be positive or zero");
        }
        if (size < 1) {
            throw new IllegalArgumentException("The page size must be at least 1");
        }
        sort = sort == null ? List.of() : List.copyOf(sort);
    }

    public static PageQuery of(int number, int size, SortOrder... sort) {
        return new PageQuery(number, size, List.of(sort));
    }

    /** The first page with the default size, unsorted. */
    public static PageQuery firstPage() {
        return new PageQuery(0, DEFAULT_SIZE, List.of());
    }

    /** The same page with at most {@code maxSize} elements. */
    public PageQuery withMaxSize(int maxSize) {
        return size <= maxSize ? this : new PageQuery(number, maxSize, sort);
    }
}
