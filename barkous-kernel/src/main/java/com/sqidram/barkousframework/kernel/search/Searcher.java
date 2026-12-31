// Copyright (c) 2025-2026 sqidram. Licensed under the Apache License, Version 2.0 (see LICENSE).
package com.sqidram.barkousframework.kernel.search;

import com.sqidram.barkousframework.kernel.paging.CursorPage;
import com.sqidram.barkousframework.kernel.paging.CursorQuery;
import com.sqidram.barkousframework.kernel.paging.PageQuery;
import com.sqidram.barkousframework.kernel.paging.PagedResult;
import java.util.List;
import java.util.function.Supplier;
import org.jspecify.annotations.Nullable;

/**
 * Safe client search on a read model: it checks a query with a {@link SearchSchema}, then runs it
 * with a {@link SearchBackend}.
 *
 * <p>Use it in the adapters that answer queries. It is created once, at startup: a schema that the
 * backend cannot answer stops the application there, not at the first client request.
 *
 * <pre>{@code
 * Searcher<StudentEntity> search =
 *         new Searcher<>(SearchSchema.of(StudentView.class), backend, SearchLimits::defaults);
 * PagedResult<StudentView> page = search.search("name:startWith:Al", pageQuery).map(toView);
 * }</pre>
 *
 * @param <T> type of the stored objects
 */
public final class Searcher<T> {

    private final SearchSchema schema;
    private final SearchBackend<T> backend;
    private final Supplier<SearchLimits> limits;

    /**
     * @param schema the contract shown to clients
     * @param backend the storage that runs the queries
     * @param limits read at each query, so they can change after startup
     * @throws IllegalStateException when the backend cannot answer the schema
     */
    public Searcher(SearchSchema schema, SearchBackend<T> backend, Supplier<SearchLimits> limits) {
        this.schema = schema.restrictTo(backend.capabilities(), backend.name());
        this.backend = backend;
        this.limits = limits;
        backend.verify(this.schema);
    }

    /** The contract, limited to what the backend can do. */
    public SearchSchema schema() {
        return schema;
    }

    /** What the backend can run, for example to show only the allowed options in a screen. */
    public SearchCapabilities capabilities() {
        return backend.capabilities();
    }

    /** The current limits. */
    public SearchLimits limits() {
        return limits.get();
    }

    /**
     * One page of the objects matching a query, or of all of them when the query is empty.
     *
     * @throws InvalidSearchQueryException when the query or the sort is not allowed
     * @throws IllegalStateException when the backend cannot count the results: use {@link #scroll}
     *     instead
     */
    public PagedResult<T> search(@Nullable String filter, PageQuery pageQuery) {
        if (!backend.capabilities().total()) {
            throw new IllegalStateException(
                    backend.name() + " cannot count the results: read them with scroll");
        }
        SearchLimits current = limits.get();
        PageQuery page = pageQuery.withMaxSize(current.maxPageSize());
        SearchQuery query = schema.query(filter, page.sort(), current);
        backend.capabilities().check(query);
        return backend.search(query, page);
    }

    /**
     * The objects matching a query after a cursor, or all of them when the query is empty. It works
     * with every backend; there is no total.
     *
     * @throws InvalidSearchQueryException when the query, the sort or the cursor is not allowed
     */
    public CursorPage<T> scroll(@Nullable String filter, CursorQuery cursorQuery) {
        SearchLimits current = limits.get();
        CursorQuery cursor = cursorQuery.withMaxSize(current.maxPageSize());
        SearchQuery query = schema.query(filter, cursor.sort(), current);
        backend.capabilities().check(query);
        return backend.scroll(query, cursor);
    }

    /**
     * All the objects matching a query, without paging. The query must not be empty.
     *
     * @throws InvalidSearchQueryException when the query is empty or not allowed
     */
    public List<T> list(String filter) {
        SearchQuery query = schema.query(filter, List.of(), limits.get());
        if (!query.filtered()) {
            throw new InvalidSearchQueryException("The search query is empty");
        }
        backend.capabilities().check(query);
        return backend.list(query);
    }

    /**
     * The distinct values of a text attribute starting with a prefix (autocomplete).
     *
     * @throws InvalidSearchQueryException when the attribute is not queryable or not text, or when
     *     the backend cannot list distinct values
     */
    public PagedResult<String> distinctValues(
            String attribute, @Nullable String prefix, PageQuery pageQuery) {
        SearchField field = schema.require(attribute, null);
        SearchLimits current = limits.get();
        SearchSchema.checkLength(attribute, prefix, current);
        if (!field.isText()) {
            throw new InvalidSearchQueryException(
                    "Only a text attribute can be autocompleted", attribute, null);
        }
        if (!backend.capabilities().distinctValues()) {
            throw new InvalidSearchQueryException(
                    "This storage cannot list distinct values", attribute, null);
        }
        return backend.distinctValues(field, prefix, pageQuery.withMaxSize(current.maxPageSize()));
    }

    /** The attributes clients may search and sort on, with their operators. */
    public List<QueryableAttribute> attributes() {
        return schema.attributes();
    }
}
