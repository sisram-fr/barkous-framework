// Copyright (c) 2025-2026 sqidram. Licensed under the Apache License, Version 2.0 (see LICENSE).
package com.sqidram.barkousframework.kernel.paging;

import java.util.List;
import java.util.function.Function;
import org.jmolecules.ddd.annotation.ValueObject;

/**
 * One page of a result. It is also the JSON answer of the Barkous REST APIs:
 *
 * <pre>{@code
 * { "content": [ ... ],
 *   "page": { "number": 0, "size": 20, "totalElements": 134, "totalPages": 7 },
 *   "sort": [ { "property": "name", "direction": "ASC" } ] }
 * }</pre>
 *
 * @param content elements of the page
 * @param page where the page is in the whole result
 * @param sort sort orders applied
 * @param <T> element type
 */
@ValueObject
public record PagedResult<T>(List<T> content, PageMetadata page, List<SortOrder> sort) {

    public PagedResult {
        content = content == null ? List.of() : List.copyOf(content);
        sort = sort == null ? List.of() : List.copyOf(sort);
    }

    /** A page of {@code content} out of {@code totalElements}, for the given query. */
    public static <T> PagedResult<T> of(List<T> content, PageQuery query, long totalElements) {
        return new PagedResult<>(
                content,
                PageMetadata.of(query.number(), query.size(), totalElements),
                query.sort());
    }

    /** A single page holding the whole, unpaged, result. */
    public static <T> PagedResult<T> unpaged(List<T> content) {
        return new PagedResult<>(
                content, PageMetadata.of(0, content.size(), content.size()), List.of());
    }

    /** The same page with each element converted by {@code mapper}. */
    public <R> PagedResult<R> map(Function<? super T, ? extends R> mapper) {
        List<R> mapped = content.stream().<R>map(mapper).toList();
        return new PagedResult<>(mapped, page, sort);
    }
}
