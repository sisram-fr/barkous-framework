// Copyright (c) 2025-2026 sqidram. Licensed under the Apache License, Version 2.0 (see LICENSE).
package com.sqidram.barkousframework.data.redis;

import com.sqidram.barkousframework.data.search.MappedPaths;
import com.sqidram.barkousframework.kernel.paging.PageQuery;
import com.sqidram.barkousframework.kernel.paging.PagedResult;
import com.sqidram.barkousframework.kernel.search.ComparisonOperator;
import com.sqidram.barkousframework.kernel.search.SearchBackend;
import com.sqidram.barkousframework.kernel.search.SearchCapabilities;
import com.sqidram.barkousframework.kernel.search.SearchCondition;
import com.sqidram.barkousframework.kernel.search.SearchField;
import com.sqidram.barkousframework.kernel.search.SearchQuery;
import com.sqidram.barkousframework.kernel.search.SearchSchema;
import java.util.ArrayList;
import java.util.List;
import org.jmolecules.architecture.hexagonal.SecondaryAdapter;
import org.jspecify.annotations.Nullable;
import org.springframework.data.keyvalue.core.query.KeyValueQuery;
import org.springframework.data.redis.core.RedisKeyValueTemplate;
import org.springframework.data.redis.core.index.Indexed;
import org.springframework.data.redis.core.mapping.RedisMappingContext;
import org.springframework.data.redis.core.mapping.RedisPersistentEntity;
import org.springframework.data.redis.repository.query.RedisOperationChain;

/**
 * Runs search queries on one Redis hash type ({@code @RedisHash}). A key-value store only finds
 * exact values in its secondary indexes, so this backend can do little:
 *
 * <ul>
 *   <li>{@code eq} only, joined with AND;
 *   <li>no OR, no NOT, no sorting, no autocomplete;
 *   <li>pages with a total.
 * </ul>
 *
 * <p>At startup, it checks that every searched path has an index: {@code @Indexed} on the property,
 * or an index in the {@code IndexConfiguration}. Create it with {@link RedisSearchFactory}.
 *
 * @param <H> hash type
 */
@SecondaryAdapter
public class RedisSearchBackend<H> implements SearchBackend<H> {

    private static final SearchCapabilities CAPABILITIES =
            new SearchCapabilities(
                    List.of(ComparisonOperator.EQUALS), false, false, false, false, true);

    private final RedisKeyValueTemplate template;
    private final Class<H> hashType;

    public RedisSearchBackend(RedisKeyValueTemplate template, Class<H> hashType) {
        this.template = template;
        this.hashType = hashType;
    }

    @Override
    public String name() {
        return "Redis";
    }

    @Override
    public SearchCapabilities capabilities() {
        return CAPABILITIES;
    }

    @Override
    public void verify(SearchSchema schema) {
        RedisMappingContext mapping = template.getMappingContext();
        RedisPersistentEntity<?> entity = mapping.getRequiredPersistentEntity(hashType);
        MappedPaths.verify(
                schema,
                mapping,
                hashType,
                name(),
                (field, property) -> {
                    boolean indexed =
                            property.isAnnotationPresent(Indexed.class)
                                    || mapping.getMappingConfiguration()
                                            .getIndexConfiguration()
                                            .hasIndexFor(entity.getKeySpace(), field.path());
                    if (!indexed) {
                        throw new IllegalStateException(
                                MappedPaths.describe(schema, field)
                                        + ": "
                                        + hashType.getSimpleName()
                                        + "."
                                        + field.path()
                                        + " has no index; add @Indexed");
                    }
                });
    }

    @Override
    public PagedResult<H> search(SearchQuery query, PageQuery page) {
        long total = template.count(new KeyValueQuery<>(chain(query)), hashType);
        KeyValueQuery<RedisOperationChain> find = new KeyValueQuery<>(chain(query));
        find.setOffset((long) page.number() * page.size());
        find.setRows(page.size());
        return PagedResult.of(toList(template.find(find, hashType)), page, total);
    }

    @Override
    public List<H> list(SearchQuery query) {
        return toList(template.find(new KeyValueQuery<>(chain(query)), hashType));
    }

    @Override
    public PagedResult<String> distinctValues(
            SearchField field, @Nullable String prefix, PageQuery page) {
        throw new UnsupportedOperationException("Redis cannot list distinct values");
    }

    /** The index lookups of the conditions: each one is a set, and the sets are intersected. */
    private static RedisOperationChain chain(SearchQuery query) {
        RedisOperationChain chain = new RedisOperationChain();
        for (SearchCondition condition : query.conditions()) {
            chain.sismember(condition.field().path(), condition.value());
        }
        return chain;
    }

    private static <T> List<T> toList(Iterable<T> values) {
        List<T> list = new ArrayList<>();
        values.forEach(list::add);
        return list;
    }
}
