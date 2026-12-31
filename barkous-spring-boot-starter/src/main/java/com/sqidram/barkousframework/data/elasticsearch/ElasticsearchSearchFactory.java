// Copyright (c) 2025-2026 sqidram. Licensed under the Apache License, Version 2.0 (see LICENSE).
package com.sqidram.barkousframework.data.elasticsearch;

import com.sqidram.barkousframework.kernel.search.SearchLimits;
import com.sqidram.barkousframework.kernel.search.SearchSchema;
import com.sqidram.barkousframework.kernel.search.Searcher;
import java.util.function.Supplier;
import org.springframework.data.elasticsearch.core.ElasticsearchOperations;

/**
 * Creates the {@link Searcher} of a read model stored in Elasticsearch. It is a bean when Spring
 * Data Elasticsearch is set up, with the limits of {@code barkous.search.*}.
 *
 * <pre>{@code
 * StudentSearchAdapter(ElasticsearchSearchFactory searches) {
 *     this.search = searches.searcher(StudentView.class, StudentDocument.class);
 * }
 * }</pre>
 *
 * <p>Create the searcher in the constructor of the adapter: a {@code @Queryable} field that the
 * document cannot answer stops the application at startup.
 */
public class ElasticsearchSearchFactory {

    private final ElasticsearchOperations operations;
    private final Supplier<SearchLimits> limits;

    public ElasticsearchSearchFactory(
            ElasticsearchOperations operations, Supplier<SearchLimits> limits) {
        this.operations = operations;
        this.limits = limits;
    }

    /**
     * The searcher of a read model whose values are stored in a document.
     *
     * @param readModel class with the {@code @Queryable} fields shown to clients
     * @param documentType document where the paths of the fields are read
     * @throws IllegalStateException when the document cannot answer the read model
     */
    public <D> Searcher<D> searcher(Class<?> readModel, Class<D> documentType) {
        return searcher(SearchSchema.of(readModel), documentType, limits);
    }

    /** The searcher of a schema, with limits of its own. */
    public <D> Searcher<D> searcher(
            SearchSchema schema, Class<D> documentType, Supplier<SearchLimits> limits) {
        return new Searcher<>(
                schema, new ElasticsearchSearchBackend<>(operations, documentType), limits);
    }
}
