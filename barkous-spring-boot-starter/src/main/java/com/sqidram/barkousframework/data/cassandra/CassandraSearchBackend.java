// Copyright (c) 2025-2026 sqidram. Licensed under the Apache License, Version 2.0 (see LICENSE).
package com.sqidram.barkousframework.data.cassandra;

import com.datastax.oss.driver.api.core.CqlIdentifier;
import com.datastax.oss.driver.api.core.metadata.schema.IndexMetadata;
import com.datastax.oss.driver.api.core.metadata.schema.TableMetadata;
import com.sqidram.barkousframework.data.search.MappedPaths;
import com.sqidram.barkousframework.kernel.paging.CursorPage;
import com.sqidram.barkousframework.kernel.paging.CursorQuery;
import com.sqidram.barkousframework.kernel.paging.PageQuery;
import com.sqidram.barkousframework.kernel.paging.PagedResult;
import com.sqidram.barkousframework.kernel.search.ComparisonOperator;
import com.sqidram.barkousframework.kernel.search.InvalidSearchQueryException;
import com.sqidram.barkousframework.kernel.search.SearchBackend;
import com.sqidram.barkousframework.kernel.search.SearchCapabilities;
import com.sqidram.barkousframework.kernel.search.SearchCondition;
import com.sqidram.barkousframework.kernel.search.SearchField;
import com.sqidram.barkousframework.kernel.search.SearchQuery;
import com.sqidram.barkousframework.kernel.search.SearchSchema;
import java.nio.ByteBuffer;
import java.util.Base64;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import org.jmolecules.architecture.hexagonal.SecondaryAdapter;
import org.jspecify.annotations.Nullable;
import org.springframework.data.cassandra.core.CassandraOperations;
import org.springframework.data.cassandra.core.cql.SessionCallback;
import org.springframework.data.cassandra.core.mapping.CassandraPersistentEntity;
import org.springframework.data.cassandra.core.mapping.CassandraPersistentProperty;
import org.springframework.data.cassandra.core.query.CassandraPageRequest;
import org.springframework.data.cassandra.core.query.Criteria;
import org.springframework.data.cassandra.core.query.CriteriaDefinition;
import org.springframework.data.cassandra.core.query.Query;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Slice;

/**
 * Runs search queries on one Cassandra table. A wide-column store only finds rows by key or by
 * index, so this backend can do little:
 *
 * <ul>
 *   <li>{@code eq}, {@code gt}, {@code gte}, {@code lt} and {@code lte}, joined with AND;
 *   <li>no OR, no NOT, no sorting, no autocomplete;
 *   <li>no total: results are read with the paging state of Cassandra ({@code Searcher.scroll}).
 * </ul>
 *
 * <p>At startup, it checks that every searched column is a key or has an index (SAI): Barkous never
 * sends {@code ALLOW FILTERING}, which reads the whole table. A partition key only takes {@code
 * eq}. Create it with {@link CassandraSearchFactory}.
 *
 * @param <R> row type
 */
@SecondaryAdapter
public class CassandraSearchBackend<R> implements SearchBackend<R> {

    private static final SearchCapabilities CAPABILITIES =
            new SearchCapabilities(
                    List.of(
                            ComparisonOperator.EQUALS,
                            ComparisonOperator.GREATER_THAN,
                            ComparisonOperator.GREATER_OR_EQUAL,
                            ComparisonOperator.LESS_THAN,
                            ComparisonOperator.LESS_OR_EQUAL),
                    false,
                    false,
                    false,
                    false,
                    false);

    private final CassandraOperations operations;
    private final Class<R> rowType;

    /** The column of each search field, by public name; set by {@link #verify}. */
    private final Map<String, CqlIdentifier> columns = new HashMap<>();

    public CassandraSearchBackend(CassandraOperations operations, Class<R> rowType) {
        this.operations = operations;
        this.rowType = rowType;
    }

    @Override
    public String name() {
        return "Cassandra";
    }

    @Override
    public SearchCapabilities capabilities() {
        return CAPABILITIES;
    }

    @Override
    public void verify(SearchSchema schema) {
        CassandraPersistentEntity<?> entity =
                operations.getConverter().getMappingContext().getRequiredPersistentEntity(rowType);
        Set<String> indexed = indexedColumns(entity);
        for (SearchField field : schema.fields()) {
            if (field.path().contains(".")) {
                throw new IllegalStateException(
                        MappedPaths.describe(schema, field)
                                + ": Cassandra cannot search inside a value ("
                                + field.path()
                                + ")");
            }
        }
        MappedPaths.verify(
                        schema,
                        operations.getConverter().getMappingContext(),
                        rowType,
                        name(),
                        (field, property) -> checkColumn(schema, field, property, indexed))
                .forEach((name, path) ->
                        columns.put(name, path.getLeafProperty().getRequiredColumnName()));
    }

    private void checkColumn(
            SearchSchema schema,
            SearchField field,
            CassandraPersistentProperty property,
            Set<String> indexed) {
        String column = property.getRequiredColumnName().asInternal();
        // A single @PrimaryKey column is the partition key
        if (property.isPartitionKeyColumn() || property.isIdProperty()) {
            if (!field.operators().equals(List.of(ComparisonOperator.EQUALS))) {
                throw new IllegalStateException(
                        MappedPaths.describe(schema, field)
                                + ": "
                                + column
                                + " is a partition key, it only takes eq; declare"
                                + " @Queryable(operators = EQUALS)");
            }
        } else if (!property.isClusterKeyColumn() && !indexed.contains(column)) {
            throw new IllegalStateException(
                    MappedPaths.describe(schema, field)
                            + ": the column "
                            + column
                            + " of "
                            + entity(property)
                            + " is not a key and has no index; add a SAI index");
        }
    }

    private static String entity(CassandraPersistentProperty property) {
        return property.getOwner().getType().getSimpleName();
    }

    /** The columns with an index, read from the schema of the table. */
    private Set<String> indexedColumns(CassandraPersistentEntity<?> entity) {
        return operations
                .getCqlOperations()
                .execute(
                        (SessionCallback<Set<String>>)
                                session -> {
                                    CqlIdentifier keyspace =
                                            entity.hasKeyspace()
                                                    ? entity.getRequiredKeyspace()
                                                    : session.getKeyspace()
                                                            .orElseThrow(() ->
                                                                    new IllegalStateException(
                                                                            "No keyspace for "
                                                                                    + rowType
                                                                                            .getSimpleName()));
                                    TableMetadata table =
                                            session.getMetadata()
                                                    .getKeyspace(keyspace)
                                                    .flatMap(metadata ->
                                                            metadata.getTable(
                                                                    entity.getTableName()))
                                                    .orElseThrow(() ->
                                                            new IllegalStateException(
                                                                    "The table "
                                                                            + entity.getTableName()
                                                                                    .asCql(true)
                                                                            + " of "
                                                                            + rowType
                                                                                    .getSimpleName()
                                                                            + " does not exist"));
                                    return table.getIndexes().values().stream()
                                            .map(IndexMetadata::getTarget)
                                            .map(target -> target.replace("\"", ""))
                                            .collect(Collectors.toSet());
                                });
    }

    @Override
    public PagedResult<R> search(SearchQuery query, PageQuery page) {
        throw new UnsupportedOperationException("Cassandra cannot count the results");
    }

    @Override
    public CursorPage<R> scroll(SearchQuery query, CursorQuery cursor) {
        CassandraPageRequest page =
                cursor.cursor() == null
                        ? CassandraPageRequest.first(cursor.size())
                        : CassandraPageRequest.of(
                                PageRequest.of(0, cursor.size()), pagingState(cursor.cursor()));
        Slice<R> slice = operations.slice(query(query).pageRequest(page), rowType);
        String next = null;
        if (slice.hasNext()) {
            ByteBuffer state = ((CassandraPageRequest) slice.nextPageable()).getPagingState();
            if (state != null) {
                byte[] bytes = new byte[state.remaining()];
                state.duplicate().get(bytes);
                next = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
            }
        }
        return new CursorPage<>(slice.getContent(), next);
    }

    @Override
    public List<R> list(SearchQuery query) {
        return operations.select(query(query), rowType);
    }

    @Override
    public PagedResult<String> distinctValues(
            SearchField field, @Nullable String prefix, PageQuery page) {
        throw new UnsupportedOperationException("Cassandra cannot list distinct values");
    }

    private Query query(SearchQuery query) {
        return Query.query(query.conditions().stream().map(this::criteria).toList());
    }

    private CriteriaDefinition criteria(SearchCondition condition) {
        Criteria column = Criteria.where(columns.get(condition.field().name()).asInternal());
        Object value = condition.value();
        return switch (condition.operator()) {
            case EQUALS -> column.is(value);
            case GREATER_THAN -> column.gt(value);
            case GREATER_OR_EQUAL -> column.gte(value);
            case LESS_THAN -> column.lt(value);
            case LESS_OR_EQUAL -> column.lte(value);
            default ->
                    throw new IllegalStateException(
                            "Cassandra cannot run " + condition.operator().getLabel());
        };
    }

    private static ByteBuffer pagingState(String cursor) {
        try {
            return ByteBuffer.wrap(Base64.getUrlDecoder().decode(cursor));
        } catch (IllegalArgumentException ex) {
            throw new InvalidSearchQueryException("This cursor is not valid");
        }
    }
}
