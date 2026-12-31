// Copyright (c) 2025-2026 sqidram. Licensed under the Apache License, Version 2.0 (see LICENSE).
package com.sqidram.barkousframework.data.neo4j;

import com.sqidram.barkousframework.kernel.search.SearchLimits;
import com.sqidram.barkousframework.kernel.search.SearchSchema;
import com.sqidram.barkousframework.kernel.search.Searcher;
import java.util.function.Supplier;
import org.springframework.data.neo4j.core.Neo4jClient;
import org.springframework.data.neo4j.core.Neo4jOperations;
import org.springframework.data.neo4j.core.mapping.Neo4jMappingContext;

/**
 * Creates the {@link Searcher} of a read model stored in Neo4j nodes. It is a bean when Spring Data
 * Neo4j is set up, with the limits of {@code barkous.search.*}.
 *
 * <pre>{@code
 * StudentSearchAdapter(Neo4jSearchFactory searches) {
 *     this.search = searches.searcher(StudentView.class, StudentNode.class);
 * }
 * }</pre>
 *
 * <p>Create the searcher in the constructor of the adapter: a {@code @Queryable} field that the
 * node cannot answer stops the application at startup.
 */
public class Neo4jSearchFactory {

    private final Neo4jOperations operations;
    private final Neo4jClient client;
    private final Neo4jMappingContext mapping;
    private final Supplier<SearchLimits> limits;

    public Neo4jSearchFactory(
            Neo4jOperations operations,
            Neo4jClient client,
            Neo4jMappingContext mapping,
            Supplier<SearchLimits> limits) {
        this.operations = operations;
        this.client = client;
        this.mapping = mapping;
        this.limits = limits;
    }

    /**
     * The searcher of a read model whose values are stored in a node.
     *
     * @param readModel class with the {@code @Queryable} fields shown to clients
     * @param nodeType node where the properties of the fields are read
     * @throws IllegalStateException when the node cannot answer the read model
     */
    public <N> Searcher<N> searcher(Class<?> readModel, Class<N> nodeType) {
        return searcher(SearchSchema.of(readModel), nodeType, limits);
    }

    /** The searcher of a schema, with limits of its own. */
    public <N> Searcher<N> searcher(
            SearchSchema schema, Class<N> nodeType, Supplier<SearchLimits> limits) {
        return new Searcher<>(
                schema, new Neo4jSearchBackend<>(operations, client, mapping, nodeType), limits);
    }
}
