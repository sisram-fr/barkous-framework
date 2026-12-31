// Copyright (c) 2025-2026 sqidram. Licensed under the Apache License, Version 2.0 (see LICENSE).
package com.sqidram.barkousframework.data.cassandra;

import com.sqidram.barkousframework.kernel.search.SearchLimits;
import com.sqidram.barkousframework.kernel.search.SearchSchema;
import com.sqidram.barkousframework.kernel.search.Searcher;
import java.util.function.Supplier;
import org.springframework.data.cassandra.core.CassandraOperations;

/**
 * Creates the {@link Searcher} of a read model stored in a Cassandra table. It is a bean when
 * Spring Data Cassandra is set up, with the limits of {@code barkous.search.*}.
 *
 * <pre>{@code
 * StudentSearchAdapter(CassandraSearchFactory searches) {
 *     this.search = searches.searcher(StudentView.class, StudentRow.class);
 * }
 * CursorPage<StudentView> page = search.scroll(filter, cursor).map(mapper::toView);
 * }</pre>
 *
 * <p>Read the results with {@code scroll}: Cassandra cannot count them. Create the searcher in the
 * constructor of the adapter: a column without a key or an index stops the application at startup.
 */
public class CassandraSearchFactory {

    private final CassandraOperations operations;
    private final Supplier<SearchLimits> limits;

    public CassandraSearchFactory(CassandraOperations operations, Supplier<SearchLimits> limits) {
        this.operations = operations;
        this.limits = limits;
    }

    /**
     * The searcher of a read model whose values are stored in a row.
     *
     * @param readModel class with the {@code @Queryable} fields shown to clients
     * @param rowType row where the columns of the fields are read
     * @throws IllegalStateException when the table cannot answer the read model
     */
    public <R> Searcher<R> searcher(Class<?> readModel, Class<R> rowType) {
        return searcher(SearchSchema.of(readModel), rowType, limits);
    }

    /** The searcher of a schema, with limits of its own. */
    public <R> Searcher<R> searcher(
            SearchSchema schema, Class<R> rowType, Supplier<SearchLimits> limits) {
        return new Searcher<>(schema, new CassandraSearchBackend<>(operations, rowType), limits);
    }
}
