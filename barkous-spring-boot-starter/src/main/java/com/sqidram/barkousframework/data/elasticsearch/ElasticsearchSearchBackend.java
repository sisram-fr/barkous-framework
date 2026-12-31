// Copyright (c) 2025-2026 sqidram. Licensed under the Apache License, Version 2.0 (see LICENSE).
package com.sqidram.barkousframework.data.elasticsearch;

import co.elastic.clients.elasticsearch._types.FieldValue;
import co.elastic.clients.elasticsearch._types.SortOrder;
import co.elastic.clients.elasticsearch._types.aggregations.Aggregate;
import co.elastic.clients.elasticsearch._types.aggregations.Aggregation;
import co.elastic.clients.elasticsearch._types.query_dsl.Query;
import co.elastic.clients.json.JsonData;
import co.elastic.clients.util.NamedValue;
import com.sqidram.barkousframework.data.SpringDataPaging;
import com.sqidram.barkousframework.data.search.MappedPaths;
import com.sqidram.barkousframework.data.search.TextPatterns;
import com.sqidram.barkousframework.kernel.paging.PageQuery;
import com.sqidram.barkousframework.kernel.paging.PagedResult;
import com.sqidram.barkousframework.kernel.search.SearchBackend;
import com.sqidram.barkousframework.kernel.search.SearchCapabilities;
import com.sqidram.barkousframework.kernel.search.SearchCondition;
import com.sqidram.barkousframework.kernel.search.SearchField;
import com.sqidram.barkousframework.kernel.search.SearchQuery;
import com.sqidram.barkousframework.kernel.search.SearchSchema;
import java.time.temporal.TemporalAccessor;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.jmolecules.architecture.hexagonal.SecondaryAdapter;
import org.jspecify.annotations.Nullable;
import org.springframework.data.elasticsearch.annotations.Field;
import org.springframework.data.elasticsearch.annotations.FieldType;
import org.springframework.data.elasticsearch.client.elc.ElasticsearchAggregations;
import org.springframework.data.elasticsearch.client.elc.NativeQuery;
import org.springframework.data.elasticsearch.core.ElasticsearchOperations;
import org.springframework.data.elasticsearch.core.SearchHit;
import org.springframework.data.elasticsearch.core.SearchHits;
import org.springframework.data.elasticsearch.core.SearchHitsIterator;
import org.springframework.data.elasticsearch.core.mapping.ElasticsearchPersistentProperty;
import org.springframework.data.mapping.PersistentPropertyPath;

/**
 * Runs search queries on one Elasticsearch document type. It can run everything: every operator,
 * OR, NOT, sorting, autocomplete and pages with a total. Create it with {@link
 * ElasticsearchSearchFactory}.
 *
 * <p>A searched text must be a {@code Keyword} field: exact values, prefixes and wildcards do not
 * work on an analyzed {@code Text} field. It is checked at startup, with the paths and the types. A
 * {@code Nested} field is refused: use an {@code Object} field.
 *
 * <p>The total of the autocomplete is counted by Elasticsearch: it is exact up to 40,000 values.
 *
 * @param <D> document type
 */
@SecondaryAdapter
public class ElasticsearchSearchBackend<D> implements SearchBackend<D> {

    private static final int CARDINALITY_PRECISION = 40_000;
    private static final String VALUES = "values";
    private static final String TOTAL = "total";

    private final ElasticsearchOperations operations;
    private final Class<D> documentType;

    /** The Elasticsearch field of each search field, by public name; set by {@link #verify}. */
    private final Map<String, String> fields = new HashMap<>();

    public ElasticsearchSearchBackend(ElasticsearchOperations operations, Class<D> documentType) {
        this.operations = operations;
        this.documentType = documentType;
    }

    @Override
    public String name() {
        return "Elasticsearch";
    }

    @Override
    public SearchCapabilities capabilities() {
        return SearchCapabilities.all();
    }

    @Override
    public void verify(SearchSchema schema) {
        Map<String, PersistentPropertyPath<ElasticsearchPersistentProperty>> paths =
                MappedPaths.verify(
                        schema,
                        operations.getElasticsearchConverter().getMappingContext(),
                        documentType,
                        name(),
                        (field, property) -> {
                            if (field.isText() && fieldType(property) != FieldType.Keyword) {
                                throw new IllegalStateException(
                                        MappedPaths.describe(schema, field)
                                                + ": "
                                                + documentType.getSimpleName()
                                                + "."
                                                + field.path()
                                                + " must be a Keyword field to be searched");
                            }
                        });
        paths.forEach((name, path) -> {
            for (ElasticsearchPersistentProperty property : path) {
                if (fieldType(property) == FieldType.Nested) {
                    throw new IllegalStateException(
                            schema.type().getSimpleName()
                                    + "."
                                    + name
                                    + ": "
                                    + property.getName()
                                    + " is a Nested field; use an Object field");
                }
            }
            fields.put(name, path.toDotPath(ElasticsearchPersistentProperty::getFieldName));
        });
    }

    @Override
    public PagedResult<D> search(SearchQuery query, PageQuery page) {
        NativeQuery request =
                NativeQuery.builder()
                        .withQuery(query(query.conditions()))
                        .withPageable(SpringDataPaging.toPageable(page, query.sort()))
                        .withTrackTotalHits(true)
                        .build();
        SearchHits<D> hits = operations.search(request, documentType);
        return PagedResult.of(
                hits.getSearchHits().stream().map(SearchHit::getContent).toList(),
                page,
                hits.getTotalHits());
    }

    @Override
    public List<D> list(SearchQuery query) {
        NativeQuery request =
                NativeQuery.builder()
                        .withQuery(query(query.conditions()))
                        .withSort(SpringDataPaging.toSort(query.sort()))
                        .build();
        List<D> all = new ArrayList<>();
        try (SearchHitsIterator<D> hits = operations.searchForStream(request, documentType)) {
            hits.forEachRemaining(hit -> all.add(hit.getContent()));
        }
        return all;
    }

    @Override
    public PagedResult<String> distinctValues(
            SearchField field, @Nullable String prefix, PageQuery page) {
        String name = fields.get(field.name());
        Query filter =
                prefix == null
                        ? Query.of(q -> q.exists(e -> e.field(name)))
                        : Query.of(q ->
                                q.prefix(p -> p.field(name).value(prefix).caseInsensitive(true)));
        int end = (page.number() + 1) * page.size();
        NativeQuery request =
                NativeQuery.builder()
                        .withQuery(filter)
                        .withMaxResults(0)
                        .withAggregation(
                                VALUES,
                                Aggregation.of(a ->
                                        a.terms(t ->
                                                t.field(name)
                                                        .size(end)
                                                        .order(
                                                                NamedValue.of(
                                                                        "_key", SortOrder.Asc)))))
                        .withAggregation(
                                TOTAL,
                                Aggregation.of(a ->
                                        a.cardinality(c ->
                                                c.field(name)
                                                        .precisionThreshold(
                                                                CARDINALITY_PRECISION))))
                        .build();
        SearchHits<D> hits = operations.search(request, documentType);
        ElasticsearchAggregations aggregations = (ElasticsearchAggregations) hits.getAggregations();
        if (aggregations == null) {
            return PagedResult.of(List.of(), page, 0);
        }
        Aggregate values = aggregations.get(VALUES).aggregation().getAggregate();
        Aggregate total = aggregations.get(TOTAL).aggregation().getAggregate();
        List<String> content =
                values.sterms().buckets().array().stream()
                        .map(bucket -> bucket.key().stringValue())
                        .skip((long) page.number() * page.size())
                        .toList();
        return PagedResult.of(content, page, total.cardinality().value());
    }

    /** The query of the conditions, combined from left to right; all documents when empty. */
    private Query query(List<SearchCondition> conditions) {
        @Nullable Query result = null;
        for (SearchCondition condition : conditions) {
            String field = fields.get(condition.field().name());
            Query query = predicate(field, condition);
            if (condition.negated()) {
                // A missing value never matches, even when the condition is negated
                Query negated = query;
                query =
                        Query.of(q ->
                                q.bool(b ->
                                        b.filter(Query.of(e -> e.exists(x -> x.field(field))))
                                                .mustNot(negated)));
            }
            if (result == null) {
                result = query;
            } else {
                Query left = result;
                Query right = query;
                result =
                        condition.joinedWithOr()
                                ? Query.of(q ->
                                        q.bool(b -> b.should(left, right).minimumShouldMatch("1")))
                                : Query.of(q -> q.bool(b -> b.filter(left, right)));
            }
        }
        return result == null ? Query.of(q -> q.matchAll(m -> m)) : result;
    }

    private static Query predicate(String field, SearchCondition condition) {
        Object value = condition.value();
        String text = value.toString();
        return switch (condition.operator()) {
            case EQUALS -> Query.of(q -> q.term(t -> t.field(field).value(fieldValue(value))));
            case CONTAINS -> wildcard(field, "*" + TextPatterns.literalWildcard(text) + "*", true);
            case STARTS_WITH ->
                    Query.of(q -> q.prefix(p -> p.field(field).value(text).caseInsensitive(true)));
            case ENDS_WITH -> wildcard(field, "*" + TextPatterns.literalWildcard(text), true);
            case LIKE -> wildcard(field, TextPatterns.likeWildcard(text), false);
            case GREATER_THAN ->
                    Query.of(q -> q.range(r -> r.untyped(u -> u.field(field).gt(json(value)))));
            case GREATER_OR_EQUAL ->
                    Query.of(q -> q.range(r -> r.untyped(u -> u.field(field).gte(json(value)))));
            case LESS_THAN ->
                    Query.of(q -> q.range(r -> r.untyped(u -> u.field(field).lt(json(value)))));
            case LESS_OR_EQUAL ->
                    Query.of(q -> q.range(r -> r.untyped(u -> u.field(field).lte(json(value)))));
        };
    }

    private static Query wildcard(String field, String pattern, boolean ignoreCase) {
        return Query.of(
                q -> q.wildcard(w -> w.field(field).value(pattern).caseInsensitive(ignoreCase)));
    }

    private static FieldValue fieldValue(Object value) {
        return switch (value) {
            case Boolean bool -> FieldValue.of(bool);
            case Double number -> FieldValue.of(number);
            case Float number -> FieldValue.of(number.doubleValue());
            case Number number -> FieldValue.of(number.longValue());
            case Enum<?> constant -> FieldValue.of(constant.name());
            default -> FieldValue.of(value.toString());
        };
    }

    private static JsonData json(Object value) {
        return value instanceof TemporalAccessor
                ? JsonData.of(value.toString())
                : JsonData.of(value);
    }

    private static @Nullable FieldType fieldType(ElasticsearchPersistentProperty property) {
        Field annotation = property.findAnnotation(Field.class);
        return annotation == null ? null : annotation.type();
    }
}
