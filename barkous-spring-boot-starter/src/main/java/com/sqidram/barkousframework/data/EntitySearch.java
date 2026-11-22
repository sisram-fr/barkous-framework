package com.sqidram.barkousframework.data;

import com.sqidram.barkousframework.data.search.SearchPredicateBuilder;
import com.sqidram.barkousframework.kernel.paging.PageQuery;
import com.sqidram.barkousframework.kernel.paging.PagedResult;
import com.sqidram.barkousframework.kernel.search.InvalidSearchQueryException;
import com.sqidram.barkousframework.kernel.search.QueryableAttribute;
import com.sqidram.barkousframework.kernel.search.QueryableFields;
import com.sqidram.barkousframework.kernel.search.SearchCriterion;
import com.sqidram.barkousframework.kernel.search.SearchQueryParser;
import java.util.List;
import java.util.function.Supplier;
import org.jspecify.annotations.Nullable;
import org.springframework.data.jpa.domain.Specification;

/**
 * Read side search on one JPA entity: paging, sorting, search queries and autocomplete.
 *
 * <p>Use it in the adapters that answer queries. Only the {@code @Queryable} fields of the entity
 * can be searched and sorted, and the limits of {@link BarkousSearchProperties} apply. Create it
 * with {@link EntitySearchSupport#searchFor}.
 *
 * <pre>{@code
 * PagedResult<StudentView> page =
 *         search.search("name:startWith:Al", pageQuery).map(StudentView::from);
 * }</pre>
 *
 * @param <E> JPA entity type
 */
public class EntitySearch<E> {

    private final BarkousRepository<E, ?> repository;
    private final Class<E> entityType;
    private final EntitySearchSupport support;
    private final Supplier<BarkousSearchProperties> limits;

    EntitySearch(
            BarkousRepository<E, ?> repository,
            Class<E> entityType,
            EntitySearchSupport support,
            Supplier<BarkousSearchProperties> limits) {
        this.repository = repository;
        this.entityType = entityType;
        this.support = support;
        this.limits = limits;
    }

    /** One page of all the entities. */
    public PagedResult<E> findAll(PageQuery pageQuery) {
        PageQuery query = limit(pageQuery);
        return SpringDataPaging.toPagedResult(
                repository.findAll(SpringDataPaging.toPageable(query, entityType)), query);
    }

    /**
     * One page of the entities matching a search query, or of all of them when the query is empty.
     *
     * @throws InvalidSearchQueryException when the query or the sort is not allowed
     */
    public PagedResult<E> search(@Nullable String query, PageQuery pageQuery) {
        if (query == null || query.isBlank()) {
            return findAll(pageQuery);
        }
        PageQuery page = limit(pageQuery);
        return SpringDataPaging.toPagedResult(
                repository.findAll(
                        toSpecification(query), SpringDataPaging.toPageable(page, entityType)),
                page);
    }

    /** All the entities matching a search query, without paging. */
    public List<E> search(String query) {
        return repository.findAll(toSpecification(query));
    }

    /** The distinct values of a {@code @Queryable} attribute starting with a prefix. */
    public PagedResult<String> distinctValues(
            String attribute, @Nullable String prefix, PageQuery pageQuery) {
        QueryableFields.require(entityType, attribute, null);
        checkValueLength(attribute, prefix);
        return support.findDistinctValues(entityType, attribute, prefix, limit(pageQuery));
    }

    /** The attributes clients may search and sort on, with their operators. */
    public List<QueryableAttribute> queryableAttributes() {
        return support.getQueryableAttributes(entityType);
    }

    private Specification<E> toSpecification(String query) {
        BarkousSearchProperties properties = limits.get();
        List<SearchCriterion> criteria = SearchQueryParser.parse(query);
        if (criteria.size() > properties.getMaxCriteria()) {
            throw new InvalidSearchQueryException(
                    "Too many criteria, the maximum is " + properties.getMaxCriteria());
        }
        criteria.forEach(c -> checkValueLength(c.field(), String.valueOf(c.value())));
        return new SearchPredicateBuilder<>(entityType).with(criteria).build();
    }

    private PageQuery limit(PageQuery pageQuery) {
        return pageQuery.withMaxSize(limits.get().getMaxPageSize());
    }

    private void checkValueLength(String field, @Nullable String value) {
        int max = limits.get().getMaxValueLength();
        if (value != null && value.length() > max) {
            throw new InvalidSearchQueryException(
                    "The searched value is too long, the maximum is " + max + " characters",
                    field,
                    null);
        }
    }
}
