// Copyright (c) 2025-2026 sqidram. Licensed under the Apache License, Version 2.0 (see LICENSE).
package com.sqidram.barkousframework.data.redis;

import com.sqidram.barkousframework.kernel.search.SearchLimits;
import com.sqidram.barkousframework.kernel.search.SearchSchema;
import com.sqidram.barkousframework.kernel.search.Searcher;
import java.util.function.Supplier;
import org.springframework.data.redis.core.RedisKeyValueTemplate;

/**
 * Creates the {@link Searcher} of a read model stored in Redis hashes. It is a bean when Spring
 * Data Redis repositories are set up, with the limits of {@code barkous.search.*}.
 *
 * <pre>{@code
 * StudentSearchAdapter(RedisSearchFactory searches) {
 *     this.search = searches.searcher(StudentView.class, StudentHash.class);
 * }
 * }</pre>
 *
 * <p>Redis only finds exact values of {@code @Indexed} properties. Create the searcher in the
 * constructor of the adapter: a property without an index stops the application at startup.
 */
public class RedisSearchFactory {

    private final RedisKeyValueTemplate template;
    private final Supplier<SearchLimits> limits;

    public RedisSearchFactory(RedisKeyValueTemplate template, Supplier<SearchLimits> limits) {
        this.template = template;
        this.limits = limits;
    }

    /**
     * The searcher of a read model whose values are stored in a hash.
     *
     * @param readModel class with the {@code @Queryable} fields shown to clients
     * @param hashType hash where the paths of the fields are read
     * @throws IllegalStateException when the hash cannot answer the read model
     */
    public <H> Searcher<H> searcher(Class<?> readModel, Class<H> hashType) {
        return searcher(SearchSchema.of(readModel), hashType, limits);
    }

    /** The searcher of a schema, with limits of its own. */
    public <H> Searcher<H> searcher(
            SearchSchema schema, Class<H> hashType, Supplier<SearchLimits> limits) {
        return new Searcher<>(schema, new RedisSearchBackend<>(template, hashType), limits);
    }
}
