// Copyright (c) 2025-2026 sqidram. Licensed under the Apache License, Version 2.0 (see LICENSE).
package com.sqidram.barkousframework.data;

import com.sqidram.barkousframework.data.search.SearchSpecification;
import com.sqidram.barkousframework.kernel.paging.PageQuery;
import com.sqidram.barkousframework.kernel.paging.PagedResult;
import com.sqidram.barkousframework.kernel.search.SearchBackend;
import com.sqidram.barkousframework.kernel.search.SearchCapabilities;
import com.sqidram.barkousframework.kernel.search.SearchField;
import com.sqidram.barkousframework.kernel.search.SearchQuery;
import com.sqidram.barkousframework.kernel.search.SearchSchema;
import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Expression;
import jakarta.persistence.criteria.Root;
import jakarta.persistence.metamodel.Attribute;
import jakarta.persistence.metamodel.ManagedType;
import jakarta.persistence.metamodel.SingularAttribute;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import org.jmolecules.architecture.hexagonal.SecondaryAdapter;
import org.jspecify.annotations.Nullable;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

/**
 * Runs search queries on one JPA entity, with Spring Data specifications. It can run everything:
 * every operator, OR, NOT, sorting and autocomplete. Create it with {@link JpaSearchFactory}.
 *
 * <p>At startup, it checks that every path of the schema exists on the entity, through embedded
 * values and to-one relations, with the type of the search field.
 *
 * @param <E> JPA entity type
 */
@SecondaryAdapter
public class JpaSearchBackend<E> implements SearchBackend<E> {

    private static final Map<Class<?>, Class<?>> BOXED =
            Map.of(
                    int.class, Integer.class,
                    long.class, Long.class,
                    short.class, Short.class,
                    byte.class, Byte.class,
                    double.class, Double.class,
                    float.class, Float.class,
                    boolean.class, Boolean.class);

    private final JpaSpecificationExecutor<E> repository;
    private final Class<E> entityType;
    private final EntityManager entityManager;

    public JpaSearchBackend(
            JpaSpecificationExecutor<E> repository,
            Class<E> entityType,
            EntityManager entityManager) {
        this.repository = repository;
        this.entityType = entityType;
        this.entityManager = entityManager;
    }

    @Override
    public String name() {
        return "JPA";
    }

    @Override
    public SearchCapabilities capabilities() {
        return SearchCapabilities.all();
    }

    @Override
    public void verify(SearchSchema schema) {
        for (SearchField field : schema.fields()) {
            Class<?> stored = storedType(field, schema);
            if (!BOXED.getOrDefault(stored, stored).equals(field.type())) {
                throw new IllegalStateException(
                        schema.type().getSimpleName()
                                + "."
                                + field.name()
                                + " is a "
                                + field.type().getSimpleName()
                                + " but "
                                + entityType.getSimpleName()
                                + "."
                                + field.path()
                                + " is a "
                                + stored.getSimpleName());
            }
        }
    }

    @Override
    public PagedResult<E> search(SearchQuery query, PageQuery page) {
        return SpringDataPaging.toPagedResult(
                repository.findAll(
                        SearchSpecification.of(query.conditions()),
                        SpringDataPaging.toPageable(page, query.sort())),
                page);
    }

    @Override
    public List<E> list(SearchQuery query) {
        return repository.findAll(
                SearchSpecification.of(query.conditions()), SpringDataPaging.toSort(query.sort()));
    }

    @Override
    @SuppressWarnings("unchecked")
    public PagedResult<String> distinctValues(
            SearchField field, @Nullable String prefix, PageQuery page) {
        CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        String pattern = prefix == null ? null : prefix.toLowerCase(Locale.ROOT) + "%";

        CriteriaQuery<String> query = cb.createQuery(String.class);
        Root<E> root = query.from(entityType);
        Expression<String> path = (Expression<String>) SearchSpecification.path(root, field.path());
        query.select(path).distinct(true);
        if (pattern != null) {
            query.where(cb.like(cb.lower(path), pattern));
        }
        query.orderBy(cb.asc(path));
        TypedQuery<String> typedQuery = entityManager.createQuery(query);
        typedQuery.setFirstResult(page.number() * page.size());
        typedQuery.setMaxResults(page.size());
        List<String> values = typedQuery.getResultList();

        CriteriaQuery<Long> countQuery = cb.createQuery(Long.class);
        Root<E> countRoot = countQuery.from(entityType);
        Expression<String> countPath =
                (Expression<String>) SearchSpecification.path(countRoot, field.path());
        countQuery.select(cb.countDistinct(countPath));
        if (pattern != null) {
            countQuery.where(cb.like(cb.lower(countPath), pattern));
        }
        long total = entityManager.createQuery(countQuery).getSingleResult();
        return PagedResult.of(values, page, total);
    }

    private Class<?> storedType(SearchField field, SearchSchema schema) {
        ManagedType<?> current = entityManager.getMetamodel().managedType(entityType);
        String[] segments = field.path().split("\\.");
        Class<?> type = entityType;
        for (int i = 0; i < segments.length; i++) {
            Attribute<?, ?> attribute;
            try {
                attribute = current.getAttribute(segments[i]);
            } catch (IllegalArgumentException ex) {
                throw new IllegalStateException(
                        schema.type().getSimpleName()
                                + "."
                                + field.name()
                                + ": the path "
                                + field.path()
                                + " does not exist on "
                                + entityType.getSimpleName()
                                + " (no "
                                + segments[i]
                                + ")",
                        ex);
            }
            type = attribute.getJavaType();
            if (i < segments.length - 1) {
                if (!(attribute instanceof SingularAttribute<?, ?> single
                        && single.getType() instanceof ManagedType<?> next)) {
                    throw new IllegalStateException(
                            schema.type().getSimpleName()
                                    + "."
                                    + field.name()
                                    + ": "
                                    + segments[i]
                                    + " of the path "
                                    + field.path()
                                    + " is not an embedded value or a to-one relation");
                }
                current = next;
            }
        }
        return type;
    }
}
