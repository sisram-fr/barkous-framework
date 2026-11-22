package com.sqidram.barkousframework.data.search;

import com.sqidram.barkousframework.data.search.PredicateFactory.FieldPredicate;
import com.sqidram.barkousframework.kernel.search.ComparisonOperator;
import com.sqidram.barkousframework.kernel.search.InvalidSearchQueryException;
import com.sqidram.barkousframework.kernel.search.LogicalOperator;
import com.sqidram.barkousframework.kernel.search.SearchCriterion;
import jakarta.persistence.criteria.Predicate;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import org.jspecify.annotations.Nullable;
import org.springframework.data.jpa.domain.Specification;

/**
 * Combines search criteria into one Spring Data {@link Specification}, from left to right, with the
 * logic of each criterion: {@code a, b:or, c} means {@code (a OR b) AND c}.
 *
 * <pre>{@code
 * Specification<User> spec = new SearchPredicateBuilder<>(User.class)
 *         .and("age", "gte", 18)
 *         .or("status", "eq", "ADMIN")
 *         .build();
 * repository.findAll(spec, pageable);
 * }</pre>
 *
 * @param <M> entity type
 */
public class SearchPredicateBuilder<M> {

    private final Class<M> entityType;
    private final List<SearchCriterion> criteria = new ArrayList<>();

    public SearchPredicateBuilder(Class<M> entityType) {
        this.entityType = entityType;
    }

    public SearchPredicateBuilder<M> with(Collection<SearchCriterion> more) {
        criteria.addAll(more);
        return this;
    }

    public SearchPredicateBuilder<M> and(String field, String operator, Object value) {
        return add(field, operator, value, LogicalOperator.AND);
    }

    public SearchPredicateBuilder<M> or(String field, String operator, Object value) {
        return add(field, operator, value, LogicalOperator.OR);
    }

    public SearchPredicateBuilder<M> andNot(String field, String operator, Object value) {
        return add(field, operator, value, LogicalOperator.AND_NOT);
    }

    public List<SearchCriterion> getCriteria() {
        return List.copyOf(criteria);
    }

    /**
     * Checks every criterion now and returns the specification.
     *
     * @throws InvalidSearchQueryException when there is no criterion or one of them is invalid
     */
    public Specification<M> build() {
        if (criteria.isEmpty()) {
            throw new InvalidSearchQueryException("The search query is empty");
        }
        List<CheckedCriterion> checked =
                criteria.stream()
                        .map(c -> new CheckedCriterion(c, CriterionPredicate.of(c, entityType)))
                        .toList();
        return (root, query, cb) -> {
            @Nullable Predicate result = null;
            for (CheckedCriterion criterion : checked) {
                LogicalOperator logic = criterion.source().logic();
                Predicate predicate =
                        criterion.predicate().toPredicate(root.get(criterion.source().field()), cb);
                if (logic == LogicalOperator.AND_NOT || logic == LogicalOperator.OR_NOT) {
                    predicate = cb.not(predicate);
                }
                if (result == null) {
                    result = predicate;
                } else if (logic == LogicalOperator.OR || logic == LogicalOperator.OR_NOT) {
                    result = cb.or(result, predicate);
                } else {
                    result = cb.and(result, predicate);
                }
            }
            return result;
        };
    }

    private SearchPredicateBuilder<M> add(
            String field, String operator, Object value, LogicalOperator logic) {
        criteria.add(
                new SearchCriterion(field, ComparisonOperator.fromLabel(operator), value, logic));
        return this;
    }

    private record CheckedCriterion(SearchCriterion source, FieldPredicate predicate) {}
}
