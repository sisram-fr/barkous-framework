// Copyright (c) 2025-2026 sqidram. Licensed under the Apache License, Version 2.0 (see LICENSE).
package com.sqidram.barkousframework.data;

import com.sqidram.barkousframework.kernel.paging.PageQuery;
import com.sqidram.barkousframework.kernel.paging.PagedResult;
import com.sqidram.barkousframework.kernel.search.SearchSort;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

/** Converts the Barkous paging types to and from Spring Data, at the edge of the persistence. */
public final class SpringDataPaging {

    private SpringDataPaging() {}

    /**
     * @param sort sort orders checked by a {@code SearchSchema}; their storage paths are used
     */
    public static Pageable toPageable(PageQuery query, List<SearchSort> sort) {
        return PageRequest.of(query.number(), query.size(), toSort(sort));
    }

    /** The Spring Data sort on the storage paths. */
    public static Sort toSort(List<SearchSort> sort) {
        return Sort.by(
                sort.stream()
                        .map(order ->
                                order.ascending()
                                        ? Sort.Order.asc(order.field().path())
                                        : Sort.Order.desc(order.field().path()))
                        .toList());
    }

    public static <T> PagedResult<T> toPagedResult(Page<T> page, PageQuery query) {
        return PagedResult.of(page.getContent(), query, page.getTotalElements());
    }
}
