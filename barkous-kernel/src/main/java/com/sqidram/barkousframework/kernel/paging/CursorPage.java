// Copyright (c) 2025-2026 sqidram. Licensed under the Apache License, Version 2.0 (see LICENSE).
package com.sqidram.barkousframework.kernel.paging;

import java.util.List;
import java.util.function.Function;
import org.jmolecules.ddd.annotation.ValueObject;
import org.jspecify.annotations.Nullable;

/**
 * Some elements of a result, and the cursor to ask for the next ones. There is no total: some
 * storages cannot count the results cheaply.
 *
 * <pre>{@code
 * { "content": [ ... ], "next": "eyJwIjoxfQ" }
 * }</pre>
 *
 * @param content elements returned
 * @param next cursor of the next elements, or null when there are no more
 * @param <T> element type
 */
@ValueObject
public record CursorPage<T>(List<T> content, @Nullable String next) {

    public CursorPage {
        content = content == null ? List.of() : List.copyOf(content);
    }

    /** Whether more elements can be asked for with {@link #next()}. */
    public boolean hasNext() {
        return next != null;
    }

    /** The same elements, each one converted by {@code mapper}. */
    public <R> CursorPage<R> map(Function<? super T, ? extends R> mapper) {
        return new CursorPage<>(content.stream().<R>map(mapper).toList(), next);
    }
}
