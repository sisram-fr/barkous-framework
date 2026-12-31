// Copyright (c) 2025-2026 sqidram. Licensed under the Apache License, Version 2.0 (see LICENSE).
package com.sqidram.barkousframework.kernel.search;

import com.sqidram.barkousframework.kernel.paging.SortOrder;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.jspecify.annotations.Nullable;

/**
 * The search contract of a read model: the fields clients may search, sort and autocomplete on.
 *
 * <p>It is read from the {@link Queryable} fields of a class, inherited ones included. It checks
 * the client queries and converts their values, before any storage is involved. It does not depend
 * on a storage technology.
 *
 * <pre>{@code
 * SearchSchema schema = SearchSchema.of(StudentView.class);
 * SearchQuery query = schema.query("name:startWith:Al", List.of(), SearchLimits.defaults());
 * }</pre>
 */
public final class SearchSchema {

    private final Class<?> type;
    private final Map<String, SearchField> fields;

    private SearchSchema(Class<?> type, Map<String, SearchField> fields) {
        this.type = type;
        this.fields = fields;
    }

    /**
     * The schema of the {@link Queryable} fields of a class and its superclasses.
     *
     * @throws IllegalStateException when a field cannot be searched (see {@link SearchField})
     */
    public static SearchSchema of(Class<?> type) {
        List<Field> annotated = new ArrayList<>();
        for (Class<?> current = type;
                current != null && current != Object.class;
                current = current.getSuperclass()) {
            for (Field field : current.getDeclaredFields()) {
                if (field.isAnnotationPresent(Queryable.class)) {
                    annotated.add(field);
                }
            }
        }
        Map<String, SearchField> fields = new LinkedHashMap<>();
        annotated.forEach(field -> fields.putIfAbsent(field.getName(), SearchField.of(field)));
        return new SearchSchema(type, fields);
    }

    /** The class the schema was read from. */
    public Class<?> type() {
        return type;
    }

    /** The fields, in the order of the class (subclass first). */
    public List<SearchField> fields() {
        return List.copyOf(fields.values());
    }

    /** The fields as clients see them, with their operators. */
    public List<QueryableAttribute> attributes() {
        return fields.values().stream().map(QueryableAttribute::of).toList();
    }

    /**
     * @param operator the operator used on the field, {@code null} to only check the field
     * @return the field with this public name
     * @throws InvalidSearchQueryException when the field is not queryable, or when the operator is
     *     not allowed on it
     */
    public SearchField require(String name, @Nullable ComparisonOperator operator) {
        SearchField field = fields.get(name);
        if (field == null) {
            throw new InvalidSearchQueryException("This attribute cannot be searched", name, null);
        }
        if (operator != null && !field.allows(operator)) {
            throw new InvalidSearchQueryException(
                    "This operator is not allowed on this attribute", name, operator.getLabel());
        }
        return field;
    }

    /**
     * @return the sortable field with this public name
     * @throws InvalidSearchQueryException when the field is not queryable or not sortable
     */
    public SearchField requireSortable(String name) {
        SearchField field = fields.get(name);
        if (field == null || !field.sortable()) {
            throw new InvalidSearchQueryException("This attribute cannot be sorted", name, null);
        }
        return field;
    }

    /**
     * Reads, checks and converts a client query.
     *
     * @param filter a query such as {@code name:startWith:Al}, no filter when empty
     * @param sort the sort orders asked by the client
     * @throws InvalidSearchQueryException when the query breaks the schema or the limits
     */
    public SearchQuery query(@Nullable String filter, List<SortOrder> sort, SearchLimits limits) {
        List<SearchCriterion> criteria = SearchQueryParser.parse(filter);
        if (criteria.size() > limits.maxCriteria()) {
            throw new InvalidSearchQueryException(
                    "Too many criteria, the maximum is " + limits.maxCriteria());
        }
        criteria.forEach(criterion ->
                checkLength(criterion.field(), String.valueOf(criterion.value()), limits));
        return new SearchQuery(conditions(criteria), sort(sort));
    }

    /**
     * Checks criteria built in code and converts their values.
     *
     * @throws InvalidSearchQueryException when a criterion breaks the schema
     */
    public List<SearchCondition> conditions(List<SearchCriterion> criteria) {
        return criteria.stream()
                .map(criterion -> {
                    SearchField field = require(criterion.field(), criterion.operator());
                    return new SearchCondition(
                            field,
                            criterion.operator(),
                            field.convert(criterion.value()),
                            criterion.logic());
                })
                .toList();
    }

    /**
     * Checks sort orders.
     *
     * @throws InvalidSearchQueryException when a property is not sortable
     */
    public List<SearchSort> sort(List<SortOrder> orders) {
        return orders.stream()
                .map(order -> new SearchSort(requireSortable(order.property()), order.direction()))
                .toList();
    }

    /**
     * @throws InvalidSearchQueryException when the value is longer than the limit
     */
    public static void checkLength(String field, @Nullable String value, SearchLimits limits) {
        if (value != null && value.length() > limits.maxValueLength()) {
            throw new InvalidSearchQueryException(
                    "The searched value is too long, the maximum is "
                            + limits.maxValueLength()
                            + " characters",
                    field,
                    null);
        }
    }

    /**
     * The same schema, limited to what a backend can do. A field keeps the operators the backend
     * can run, and loses sorting when the backend cannot sort.
     *
     * @throws IllegalStateException when a field lists an operator the backend cannot run, or when
     *     no operator of a field is left
     */
    public SearchSchema restrictTo(SearchCapabilities capabilities, String backendName) {
        Map<String, SearchField> restricted = new LinkedHashMap<>();
        for (SearchField field : fields.values()) {
            List<ComparisonOperator> missing =
                    field.operators().stream()
                            .filter(operator -> !capabilities.operators().contains(operator))
                            .toList();
            String label = type.getSimpleName() + "." + field.name();
            if (field.operatorsDeclared() && !missing.isEmpty()) {
                throw new IllegalStateException(
                        label
                                + " lists operators that "
                                + backendName
                                + " cannot run: "
                                + SearchField.labels(missing));
            }
            SearchField kept = field.restrictTo(capabilities.operators(), capabilities.sort());
            if (kept.operators().isEmpty()) {
                throw new IllegalStateException(
                        label
                                + " is @Queryable but "
                                + backendName
                                + " cannot run any of its operators");
            }
            restricted.put(field.name(), kept);
        }
        return new SearchSchema(type, restricted);
    }
}
