package com.sqidram.barkousframework.data;

import com.sqidram.barkousframework.kernel.paging.PageQuery;
import com.sqidram.barkousframework.kernel.paging.PagedResult;
import com.sqidram.barkousframework.kernel.search.QueryableAttribute;
import com.sqidram.barkousframework.kernel.search.QueryableFields;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Path;
import jakarta.persistence.criteria.Root;
import java.util.List;
import java.util.Locale;
import org.jspecify.annotations.Nullable;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * Creates the {@link EntitySearch} of an entity and runs the JPA queries it needs. It is a bean of
 * the data feature.
 */
public class EntitySearchSupport {

    @PersistenceContext private EntityManager entityManager;

    private BarkousSearchProperties searchProperties = new BarkousSearchProperties();

    /** The search limits, set by the data feature. */
    @Autowired(required = false)
    public void setSearchProperties(BarkousSearchProperties searchProperties) {
        this.searchProperties = searchProperties;
    }

    /** The read side search of an entity, with the configured limits. */
    public <E> EntitySearch<E> searchFor(BarkousRepository<E, ?> repository, Class<E> entityType) {
        return new EntitySearch<>(repository, entityType, this, () -> searchProperties);
    }

    /** The {@code @Queryable} attributes of an entity. */
    public List<QueryableAttribute> getQueryableAttributes(Class<?> entityType) {
        return QueryableFields.attributes(entityType);
    }

    /**
     * The distinct values of a field that start with a prefix (case is ignored), sorted
     * alphabetically.
     */
    public PagedResult<String> findDistinctValues(
            Class<?> entityType, String field, @Nullable String prefix, PageQuery pageQuery) {
        CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        String pattern = prefix == null ? null : prefix.toLowerCase(Locale.ROOT) + "%";

        CriteriaQuery<String> query = cb.createQuery(String.class);
        Root<?> root = query.from(entityType);
        Path<String> path = root.get(field);
        query.select(path).distinct(true);
        if (pattern != null) {
            query.where(cb.like(cb.lower(path), pattern));
        }
        query.orderBy(cb.asc(path));
        TypedQuery<String> typedQuery = entityManager.createQuery(query);
        typedQuery.setFirstResult(pageQuery.number() * pageQuery.size());
        typedQuery.setMaxResults(pageQuery.size());
        List<String> values = typedQuery.getResultList();

        CriteriaQuery<Long> countQuery = cb.createQuery(Long.class);
        Root<?> countRoot = countQuery.from(entityType);
        Path<String> countPath = countRoot.get(field);
        countQuery.select(cb.countDistinct(countPath));
        if (pattern != null) {
            countQuery.where(cb.like(cb.lower(countPath), pattern));
        }
        long total = entityManager.createQuery(countQuery).getSingleResult();
        return PagedResult.of(values, pageQuery, total);
    }
}
