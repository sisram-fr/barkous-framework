// Copyright (c) 2025-2026 sqidram. Licensed under the Apache License, Version 2.0 (see LICENSE).
package com.sqidram.barkousframework.data.neo4j;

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
import com.sqidram.barkousframework.kernel.search.SearchSort;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import org.jmolecules.architecture.hexagonal.SecondaryAdapter;
import org.jspecify.annotations.Nullable;
import org.neo4j.cypherdsl.core.Condition;
import org.neo4j.cypherdsl.core.Cypher;
import org.neo4j.cypherdsl.core.Expression;
import org.neo4j.cypherdsl.core.Node;
import org.neo4j.cypherdsl.core.Property;
import org.neo4j.cypherdsl.core.SortItem;
import org.neo4j.cypherdsl.core.Statement;
import org.springframework.data.neo4j.core.Neo4jClient;
import org.springframework.data.neo4j.core.Neo4jOperations;
import org.springframework.data.neo4j.core.mapping.Constants;
import org.springframework.data.neo4j.core.mapping.Neo4jMappingContext;
import org.springframework.data.neo4j.core.mapping.Neo4jPersistentEntity;

/**
 * Runs search queries on the nodes of one label, with Cypher. It can run every operator, OR, NOT,
 * sorting, autocomplete and pages with a total. Create it with {@link Neo4jSearchFactory}.
 *
 * <p>Only the properties of the node itself can be searched: a path that follows a relationship
 * ({@code teacher.name}) stops the application at startup. Copy the value on the node, or answer
 * the read model with a query of its own.
 *
 * @param <N> node type
 */
@SecondaryAdapter
public class Neo4jSearchBackend<N> implements SearchBackend<N> {

    private static final String VALUE = "value";

    private final Neo4jOperations operations;
    private final Neo4jClient client;
    private final Neo4jMappingContext mapping;
    private final Class<N> nodeType;
    private final Node node;

    /** The graph property of each search field, by public name; set by {@link #verify}. */
    private final Map<String, String> properties = new HashMap<>();

    public Neo4jSearchBackend(
            Neo4jOperations operations,
            Neo4jClient client,
            Neo4jMappingContext mapping,
            Class<N> nodeType) {
        this.operations = operations;
        this.client = client;
        this.mapping = mapping;
        this.nodeType = nodeType;
        Neo4jPersistentEntity<?> entity = mapping.getRequiredPersistentEntity(nodeType);
        this.node =
                Cypher.node(entity.getPrimaryLabel())
                        .named(Constants.NAME_OF_TYPED_ROOT_NODE.apply(entity));
    }

    @Override
    public String name() {
        return "Neo4j";
    }

    @Override
    public SearchCapabilities capabilities() {
        return SearchCapabilities.all();
    }

    @Override
    public void verify(SearchSchema schema) {
        for (SearchField field : schema.fields()) {
            if (field.path().contains(".")) {
                throw new IllegalStateException(
                        MappedPaths.describe(schema, field)
                                + ": the path "
                                + field.path()
                                + " follows a relationship; Neo4j search only reads the"
                                + " properties of the node");
            }
        }
        MappedPaths.verify(
                        schema,
                        mapping,
                        nodeType,
                        name(),
                        (field, property) -> {
                            if (property.isRelationship()) {
                                throw new IllegalStateException(
                                        MappedPaths.describe(schema, field)
                                                + ": "
                                                + field.path()
                                                + " is a relationship, not a property");
                            }
                        })
                .forEach((name, path) ->
                        properties.put(name, path.getLeafProperty().getPropertyName()));
    }

    @Override
    public PagedResult<N> search(SearchQuery query, PageQuery page) {
        Condition where = condition(query.conditions());
        Statement count = Cypher.match(node).where(where).returning(Cypher.count(node)).build();
        long total = operations.count(count, count.getCatalog().getParameters());
        Statement find =
                Cypher.match(node)
                        .where(where)
                        .returning(node)
                        .orderBy(sortItems(query.sort()))
                        .skip((long) page.number() * page.size())
                        .limit(page.size())
                        .build();
        return PagedResult.of(
                operations.findAll(find, find.getCatalog().getParameters(), nodeType), page, total);
    }

    @Override
    public List<N> list(SearchQuery query) {
        Statement find =
                Cypher.match(node)
                        .where(condition(query.conditions()))
                        .returning(node)
                        .orderBy(sortItems(query.sort()))
                        .build();
        return operations.findAll(find, find.getCatalog().getParameters(), nodeType);
    }

    @Override
    public PagedResult<String> distinctValues(
            SearchField field, @Nullable String prefix, PageQuery page) {
        Property property = property(field);
        Condition where = property.isNotNull();
        if (prefix != null) {
            where =
                    where.and(
                            Cypher.toLower(property)
                                    .startsWith(
                                            Cypher.anonParameter(prefix.toLowerCase(Locale.ROOT))));
        }
        Statement values =
                Cypher.match(node)
                        .where(where)
                        .returningDistinct(property.as(VALUE))
                        .orderBy(Cypher.name(VALUE).ascending())
                        .skip((long) page.number() * page.size())
                        .limit(page.size())
                        .build();
        Statement count =
                Cypher.match(node).where(where).returning(Cypher.countDistinct(property)).build();
        List<String> content =
                List.copyOf(
                        client.query(values.getCypher())
                                .bindAll(values.getCatalog().getParameters())
                                .fetchAs(String.class)
                                .all());
        long total =
                client.query(count.getCypher())
                        .bindAll(count.getCatalog().getParameters())
                        .fetchAs(Long.class)
                        .one()
                        .orElse(0L);
        return PagedResult.of(content, page, total);
    }

    /** The condition of the conditions, combined from left to right; none when empty. */
    private Condition condition(List<SearchCondition> conditions) {
        Condition result = Cypher.noCondition();
        boolean first = true;
        for (SearchCondition condition : conditions) {
            Property property = property(condition.field());
            Condition predicate = predicate(property, condition);
            if (condition.negated()) {
                // A missing value never matches, even when the condition is negated
                predicate = property.isNotNull().and(predicate.not());
            }
            if (first) {
                result = predicate;
                first = false;
            } else if (condition.joinedWithOr()) {
                result = result.or(predicate);
            } else {
                result = result.and(predicate);
            }
        }
        return result;
    }

    private static Condition predicate(Property property, SearchCondition condition) {
        Object value = parameterValue(condition.value());
        String lower = condition.value().toString().toLowerCase(Locale.ROOT);
        Expression parameter = Cypher.anonParameter(value);
        return switch (condition.operator()) {
            case EQUALS -> property.isEqualTo(parameter);
            case CONTAINS -> Cypher.toLower(property).contains(Cypher.anonParameter(lower));
            case STARTS_WITH -> Cypher.toLower(property).startsWith(Cypher.anonParameter(lower));
            case ENDS_WITH -> Cypher.toLower(property).endsWith(Cypher.anonParameter(lower));
            case LIKE ->
                    property.matches(
                            Cypher.anonParameter(
                                    ".*" + TextPatterns.likeRegex(value.toString()) + ".*"));
            case GREATER_THAN -> property.gt(parameter);
            case GREATER_OR_EQUAL -> property.gte(parameter);
            case LESS_THAN -> property.lt(parameter);
            case LESS_OR_EQUAL -> property.lte(parameter);
        };
    }

    /** Enums and UUIDs are stored as text by Spring Data Neo4j. */
    private static Object parameterValue(Object value) {
        return switch (value) {
            case Enum<?> constant -> constant.name();
            case UUID uuid -> uuid.toString();
            default -> value;
        };
    }

    private SortItem[] sortItems(List<SearchSort> sort) {
        return sort.stream()
                .map(order -> {
                    Property property = property(order.field());
                    return order.ascending() ? property.ascending() : property.descending();
                })
                .toArray(SortItem[]::new);
    }

    private Property property(SearchField field) {
        return node.property(properties.get(field.name()));
    }
}
