// Copyright (c) 2025-2026 sqidram. Licensed under the Apache License, Version 2.0 (see LICENSE).
package com.sqidram.barkousframework.kernel.paging;

import java.util.List;
import org.jmolecules.ddd.annotation.ValueObject;
import org.jspecify.annotations.Nullable;

/**
 * The next elements a client asks for, after a cursor. Use it with a storage that cannot count the
 * results or jump to a page number, such as Cassandra.
 *
 * @param size number of elements to return
 * @param cursor opaque value returned by the previous {@link CursorPage}, or null for the first one
 * @param sort sort orders, applied in this order
 */
@ValueObject
public record CursorQuery(int size, @Nullable String cursor, List<SortOrder> sort) {

    public CursorQuery {
        if (size < 1) {
            throw new IllegalArgumentException("The page size must be at least 1");
        }
        sort = sort == null ? List.of() : List.copyOf(sort);
    }

    /** The first elements, unsorted. */
    public static CursorQuery first(int size, SortOrder... sort) {
        return new CursorQuery(size, null, List.of(sort));
    }

    /** The elements after {@code cursor}. */
    public static CursorQuery after(@Nullable String cursor, int size, SortOrder... sort) {
        return new CursorQuery(size, cursor, List.of(sort));
    }

    /** The same query with at most {@code maxSize} elements. */
    public CursorQuery withMaxSize(int maxSize) {
        return size <= maxSize ? this : new CursorQuery(maxSize, cursor, sort);
    }
}
