// Copyright (c) 2025-2026 sqidram. Licensed under the Apache License, Version 2.0 (see LICENSE).
package com.sqidram.barkousframework.data.mongodb;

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
import java.util.List;
import org.bson.Document;
import org.jmolecules.architecture.hexagonal.SecondaryAdapter;
import org.jspecify.annotations.Nullable;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoOperations;
import org.springframework.data.mongodb.core.aggregation.Aggregation;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;

/**
 * Runs search queries on one MongoDB document type. It can run everything: every operator, OR, NOT,
 * sorting, autocomplete and pages with a total. Create it with {@link MongoSearchFactory}.
 *
 * <p>Text operators are regular expressions; the searched value is always taken as plain text. At
 * startup, it checks that every path exists on the document, with the type of the field.
 *
 * @param <D> document type
 */
@SecondaryAdapter
public class MongoSearchBackend<D> implements SearchBackend<D> {

    private final MongoOperations operations;
    private final Class<D> documentType;

    public MongoSearchBackend(MongoOperations operations, Class<D> documentType) {
        this.operations = operations;
        this.documentType = documentType;
    }

    @Override
    public String name() {
        return "MongoDB";
    }

    @Override
    public SearchCapabilities capabilities() {
        return SearchCapabilities.all();
    }

    @Override
    public void verify(SearchSchema schema) {
        MappedPaths.verify(
                schema,
                operations.getConverter().getMappingContext(),
                documentType,
                name(),
                (field, property) -> {});
    }

    @Override
    public PagedResult<D> search(SearchQuery query, PageQuery page) {
        long total = operations.count(new Query(criteria(query.conditions())), documentType);
        Query find =
                new Query(criteria(query.conditions()))
                        .with(SpringDataPaging.toPageable(page, query.sort()));
        return PagedResult.of(operations.find(find, documentType), page, total);
    }

    @Override
    public List<D> list(SearchQuery query) {
        Query find =
                new Query(criteria(query.conditions())).with(SpringDataPaging.toSort(query.sort()));
        return operations.find(find, documentType);
    }

    @Override
    public PagedResult<String> distinctValues(
            SearchField field, @Nullable String prefix, PageQuery page) {
        Criteria match =
                prefix == null
                        ? Criteria.where(field.path()).ne(null)
                        : Criteria.where(field.path())
                                .regex("^" + TextPatterns.literalRegex(prefix), "i");
        List<String> values =
                operations
                        .aggregate(
                                Aggregation.newAggregation(
                                        documentType,
                                        Aggregation.match(match),
                                        Aggregation.group(field.path()),
                                        Aggregation.sort(Sort.Direction.ASC, "_id"),
                                        Aggregation.skip((long) page.number() * page.size()),
                                        Aggregation.limit(page.size())),
                                Document.class)
                        .getMappedResults()
                        .stream()
                        .map(document -> String.valueOf(document.get("_id")))
                        .toList();
        Document count =
                operations
                        .aggregate(
                                Aggregation.newAggregation(
                                        documentType,
                                        Aggregation.match(match),
                                        Aggregation.group(field.path()),
                                        Aggregation.count().as("total")),
                                Document.class)
                        .getUniqueMappedResult();
        long total = count == null ? 0 : ((Number) count.get("total")).longValue();
        return PagedResult.of(values, page, total);
    }

    /** The criteria of the conditions, combined from left to right; empty when there are none. */
    static Criteria criteria(List<SearchCondition> conditions) {
        @Nullable Criteria result = null;
        for (SearchCondition condition : conditions) {
            Criteria criteria = predicate(condition);
            if (condition.negated()) {
                // A missing value never matches, even when the condition is negated
                criteria =
                        new Criteria()
                                .andOperator(
                                        Criteria.where(condition.field().path()).ne(null),
                                        new Criteria().norOperator(criteria));
            }
            if (result == null) {
                result = criteria;
            } else if (condition.joinedWithOr()) {
                result = new Criteria().orOperator(result, criteria);
            } else {
                result = new Criteria().andOperator(result, criteria);
            }
        }
        return result == null ? new Criteria() : result;
    }

    private static Criteria predicate(SearchCondition condition) {
        Criteria field = Criteria.where(condition.field().path());
        Object value = condition.value();
        String text = value.toString();
        return switch (condition.operator()) {
            case EQUALS -> field.is(value);
            case CONTAINS -> field.regex(TextPatterns.literalRegex(text), "i");
            case STARTS_WITH -> field.regex("^" + TextPatterns.literalRegex(text), "i");
            case ENDS_WITH -> field.regex(TextPatterns.literalRegex(text) + "$", "i");
            case LIKE -> field.regex(TextPatterns.likeRegex(text));
            case GREATER_THAN -> field.gt(value);
            case GREATER_OR_EQUAL -> field.gte(value);
            case LESS_THAN -> field.lt(value);
            case LESS_OR_EQUAL -> field.lte(value);
        };
    }
}
