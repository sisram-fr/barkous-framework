// Copyright (c) 2025-2026 sqidram. Licensed under the Apache License, Version 2.0 (see LICENSE).
package com.sqidram.barkousframework.data;

import com.sqidram.barkousframework.kernel.search.SearchLimits;
import com.sqidram.barkousframework.kernel.search.SearchSchema;
import com.sqidram.barkousframework.kernel.search.Searcher;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import java.util.function.Supplier;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

/**
 * Creates the {@link Searcher} of a read model stored with JPA. It is a bean of the data feature,
 * with the limits of {@code barkous.search.*}.
 *
 * <pre>{@code
 * StudentReadModelAdapter(StudentJpaRepository repository, JpaSearchFactory searches) {
 *     this.search = searches.searcher(StudentView.class, repository, StudentEntity.class);
 * }
 * }</pre>
 *
 * <p>Create the searcher in the constructor of the adapter: a {@code @Queryable} field that the
 * entity cannot answer stops the application at startup.
 */
public class JpaSearchFactory {

    @PersistenceContext private EntityManager entityManager;

    private BarkousSearchProperties searchProperties = new BarkousSearchProperties();

    /** The search limits, set by the data feature. */
    @Autowired(required = false)
    public void setSearchProperties(BarkousSearchProperties searchProperties) {
        this.searchProperties = searchProperties;
    }

    /**
     * The searcher of a read model whose values are stored in an entity.
     *
     * @param readModel class with the {@code @Queryable} fields shown to clients
     * @param repository Spring Data repository of the entity
     * @param entityType entity where the paths of the fields are read
     * @throws IllegalStateException when the entity cannot answer the read model
     */
    public <E> Searcher<E> searcher(
            Class<?> readModel, JpaSpecificationExecutor<E> repository, Class<E> entityType) {
        return searcher(
                SearchSchema.of(readModel), repository, entityType, searchProperties::toLimits);
    }

    /**
     * The searcher of an entity that is its own read model, as in a ready-made CRUD module.
     *
     * @throws IllegalStateException when a {@code @Queryable} field of the entity is wrong
     */
    public <E> Searcher<E> searcher(JpaSpecificationExecutor<E> repository, Class<E> entityType) {
        return searcher(entityType, repository, entityType);
    }

    /** The searcher of a schema, with limits of its own. */
    public <E> Searcher<E> searcher(
            SearchSchema schema,
            JpaSpecificationExecutor<E> repository,
            Class<E> entityType,
            Supplier<SearchLimits> limits) {
        return new Searcher<>(
                schema, new JpaSearchBackend<>(repository, entityType, entityManager), limits);
    }
}
