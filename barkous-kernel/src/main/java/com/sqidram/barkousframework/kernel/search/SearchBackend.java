// Copyright (c) 2025-2026 sqidram. Licensed under the Apache License, Version 2.0 (see LICENSE).
package com.sqidram.barkousframework.kernel.search;

import com.sqidram.barkousframework.kernel.paging.CursorPage;
import com.sqidram.barkousframework.kernel.paging.CursorQuery;
import com.sqidram.barkousframework.kernel.paging.PageQuery;
import com.sqidram.barkousframework.kernel.paging.PagedResult;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.List;
import org.jmolecules.architecture.hexagonal.SecondaryPort;
import org.jspecify.annotations.Nullable;

/**
 * Runs checked search queries on one storage technology (JPA, MongoDB, Elasticsearch...).
 *
 * <p>The queries it receives are already checked by a {@link SearchSchema} and its {@link
 * #capabilities()}: it only translates them. Use it through a {@link Searcher}.
 *
 * @param <T> type of the stored objects
 */
@SecondaryPort
public interface SearchBackend<T> {

    /** A short name for error messages, such as {@code JPA}. */
    String name();

    /** What this backend can run. */
    SearchCapabilities capabilities();

    /**
     * Checks at startup that the storage can answer the schema, for example that every path exists
     * with the right type. Does nothing by default.
     *
     * @throws IllegalStateException when the schema does not match the storage
     */
    default void verify(SearchSchema schema) {}

    /**
     * One page of the objects matching the query, sorted by {@link SearchQuery#sort()}. Only called
     * when the backend can count the results ({@link SearchCapabilities#total()}).
     */
    PagedResult<T> search(SearchQuery query, PageQuery page);

    /**
     * The objects matching the query after a cursor, sorted by {@link SearchQuery#sort()}.
     *
     * <p>By default, the cursor is a page number read with {@link #search}. A backend that cannot
     * count the results overrides it with the cursor of its storage.
     *
     * @throws InvalidSearchQueryException when the cursor was not made by this backend
     */
    default CursorPage<T> scroll(SearchQuery query, CursorQuery cursor) {
        int number = 0;
        if (cursor.cursor() != null) {
            try {
                number =
                        Integer.parseInt(
                                new String(
                                        Base64.getUrlDecoder().decode(cursor.cursor()),
                                        StandardCharsets.UTF_8));
            } catch (IllegalArgumentException ex) {
                throw new InvalidSearchQueryException("This cursor is not valid");
            }
            if (number < 1) {
                throw new InvalidSearchQueryException("This cursor is not valid");
            }
        }
        PagedResult<T> page = search(query, new PageQuery(number, cursor.size(), cursor.sort()));
        String next =
                page.page().hasNext()
                        ? Base64.getUrlEncoder()
                                .withoutPadding()
                                .encodeToString(
                                        String.valueOf(number + 1).getBytes(StandardCharsets.UTF_8))
                        : null;
        return new CursorPage<>(page.content(), next);
    }

    /** All the objects matching the query, without paging. */
    List<T> list(SearchQuery query);

    /** The distinct values of a text field starting with a prefix (case ignored), sorted. */
    PagedResult<String> distinctValues(SearchField field, @Nullable String prefix, PageQuery page);
}
