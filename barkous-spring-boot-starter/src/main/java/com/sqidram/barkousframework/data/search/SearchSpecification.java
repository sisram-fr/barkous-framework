// Copyright (c) 2025-2026 sqidram. Licensed under the Apache License, Version 2.0 (see LICENSE).
package com.sqidram.barkousframework.data.search;

import com.sqidram.barkousframework.kernel.search.SearchCondition;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.Expression;
import jakarta.persistence.criteria.From;
import jakarta.persistence.criteria.Path;
import jakarta.persistence.criteria.Predicate;
import java.util.List;
import java.util.Locale;
import org.jspecify.annotations.Nullable;
import org.springframework.data.jpa.domain.Specification;

/**
 * Translates checked search conditions to a Spring Data JPA {@link Specification}.
 *
 * <p>It follows the behaviour of {@code InMemorySearchBackend}: {@code eq} is exact; {@code
 * contains}, {@code startWith} and {@code endWith} ignore case and take {@code %} and {@code _} as
 * they are; {@code like} keeps case and its wildcards.
 */
public final class SearchSpecification {

    private static final char ESCAPE = '\\';

    private SearchSpecification() {}

    /** The specification of the conditions, combined from left to right; no filter when empty. */
    public static <E> Specification<E> of(List<SearchCondition> conditions) {
        List<SearchCondition> checked = List.copyOf(conditions);
        return (root, query, cb) -> {
            @Nullable Predicate result = null;
            for (SearchCondition condition : checked) {
                Predicate predicate =
                        toPredicate(path(root, condition.field().path()), condition, cb);
                if (condition.negated()) {
                    predicate = cb.not(predicate);
                }
                if (result == null) {
                    result = predicate;
                } else if (condition.joinedWithOr()) {
                    result = cb.or(result, predicate);
                } else {
                    result = cb.and(result, predicate);
                }
            }
            return result;
        };
    }

    /**
     * The JPA path of a dotted storage path ({@code teacher.name}). A to-one relation on the way is
     * joined implicitly.
     */
    public static Path<?> path(From<?, ?> root, String path) {
        Path<?> current = root;
        for (String segment : path.split("\\.")) {
            current = current.get(segment);
        }
        return current;
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static Predicate toPredicate(
            Path<?> field, SearchCondition condition, CriteriaBuilder cb) {
        Object value = condition.value();
        Expression<Comparable> ordered = (Expression<Comparable>) field;
        return switch (condition.operator()) {
            case EQUALS -> cb.equal(field, value);
            case CONTAINS -> lowerLike(field, cb, "%" + escapedLower(value) + "%");
            case STARTS_WITH -> lowerLike(field, cb, escapedLower(value) + "%");
            case ENDS_WITH -> lowerLike(field, cb, "%" + escapedLower(value));
            case LIKE -> cb.like((Expression<String>) field, "%" + value + "%");
            case GREATER_THAN -> cb.greaterThan(ordered, (Comparable) value);
            case GREATER_OR_EQUAL -> cb.greaterThanOrEqualTo(ordered, (Comparable) value);
            case LESS_THAN -> cb.lessThan(ordered, (Comparable) value);
            case LESS_OR_EQUAL -> cb.lessThanOrEqualTo(ordered, (Comparable) value);
        };
    }

    @SuppressWarnings("unchecked")
    private static Predicate lowerLike(Path<?> field, CriteriaBuilder cb, String pattern) {
        return cb.like(cb.lower((Expression<String>) field), pattern, ESCAPE);
    }

    private static String escapedLower(Object value) {
        return value.toString()
                .toLowerCase(Locale.ROOT)
                .replace("\\", "\\\\")
                .replace("%", "\\%")
                .replace("_", "\\_");
    }
}
